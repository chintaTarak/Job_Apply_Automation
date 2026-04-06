package org.example.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;

public class DriverManager {
    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static String currentTempUserDataDir = null;

    public static WebDriver getDriver() {
        if (driver.get() == null) {
            driver.set(createDriver());
        }
        return driver.get();
    }

    private static WebDriver createDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        WebDriver webDriver = null;
        int maxRetries = 3;

        for (int i = 0; i < maxRetries; i++) {
            try {
                logger.info("Initializing {} driver (Attempt {})", browser, (i + 1));

                switch (browser) {
                    case "chrome":
                        WebDriverManager.chromedriver().setup();
                        ChromeOptions chromeOptions = new ChromeOptions();

                        if (ConfigReader.useExistingProfile()) {
                            String profilePath = ConfigReader.getChromeProfilePath();
                            String profileName = ConfigReader.getChromeProfileName();
                            
                            logger.info("Configured Profile Path: {}", profilePath);
                            logger.info("Configured Profile Name: {}", profileName);

                            // Always use a copy for robustness if we're not in a CI environment
                            // or if we detect a lock. For now, let's always try a copy if it fails once.
                            String targetUserDataDir = profilePath;
                            if (i > 0 || isProfileLocked(profilePath, profileName)) {
                                logger.info("Using a temporary profile copy for robustness...");
                                targetUserDataDir = createTempProfileCopy(profilePath, profileName);
                                currentTempUserDataDir = targetUserDataDir;
                            }

                            chromeOptions.addArguments("--user-data-dir=" + targetUserDataDir);
                            chromeOptions.addArguments("--profile-directory=" + profileName);
                            chromeOptions.addArguments("--remote-debugging-port=" + (9222 + i));
                            chromeOptions.addArguments("--remote-allow-origins=*");
                        }

                        if (ConfigReader.isHeadless()) {
                            chromeOptions.addArguments("--headless=new");
                        }
                        chromeOptions.addArguments("--start-maximized");
                        chromeOptions.addArguments("--disable-notifications");
                        chromeOptions.addArguments("--disable-popup-blocking");
                        chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                        chromeOptions.addArguments("--no-sandbox");
                        chromeOptions.addArguments("--disable-dev-shm-usage");
                        chromeOptions.setExperimentalOption("excludeSwitches", new String[]{"enable-automation", "enable-logging"});
                        chromeOptions.setExperimentalOption("useAutomationExtension", false);
                        
                        webDriver = new ChromeDriver(chromeOptions);
                        break;

                    case "firefox":
                        WebDriverManager.firefoxdriver().setup();
                        FirefoxOptions firefoxOptions = new FirefoxOptions();
                        if (ConfigReader.isHeadless()) {
                            firefoxOptions.addArguments("--headless");
                        }
                        webDriver = new FirefoxDriver(firefoxOptions);
                        break;

                    case "edge":
                        WebDriverManager.edgedriver().setup();
                        EdgeOptions edgeOptions = new EdgeOptions();
                        if (ConfigReader.isHeadless()) {
                            edgeOptions.addArguments("--headless=new");
                        }
                        webDriver = new EdgeDriver(edgeOptions);
                        break;

                    default:
                        throw new IllegalArgumentException("Browser '" + browser + "' is not supported");
                }

                break;

            } catch (Exception e) {
                logger.error("Failed to initialize {} driver on attempt {}: {}", browser, (i + 1), e.getMessage());
                if (i < maxRetries - 1) {
                    logger.info("Retrying in 3 seconds...");
                    try { Thread.sleep(3000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                } else {
                    throw e;
                }
            }
        }

        if (webDriver != null) {
            webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));
            webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()));
            
            // Only maximize if not in headless mode, as it can cause issues in some Chrome versions
            if (!ConfigReader.isHeadless()) {
                try {
                    webDriver.manage().window().maximize();
                } catch (Exception e) {
                    logger.warn("Could not maximize window: {}", e.getMessage());
                }
            }
            logger.info("Driver initialized successfully");
        }
        
        return webDriver;
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            logger.info("Quitting driver");
            try {
                driver.get().quit();
            } catch (Exception e) {
                logger.error("Error quitting driver: {}", e.getMessage());
            }
            driver.remove();
        }
    }

    private static boolean isProfileLocked(String profilePath, String profileName) {
        String lockFileName = System.getProperty("os.name").toLowerCase().contains("mac") ? "SingletonLock" : "lock";
        File lockFile = new File(profilePath, lockFileName);
        
        // On Mac, SingletonLock is a symlink. We check both existence and if it's a symlink.
        boolean exists = lockFile.exists();
        boolean isSymlink = false;
        try {
            isSymlink = Files.isSymbolicLink(lockFile.toPath());
        } catch (Exception ignored) {}
        
        boolean locked = exists || isSymlink;
        if (locked) {
            logger.warn("Profile lock detected (exists: {}, isSymlink: {}) at: {}", exists, isSymlink, lockFile.getAbsolutePath());
        }
        return locked;
    }

    private static String createTempProfileCopy(String profilePath, String profileName) {
        try {
            Path tempDir = Files.createTempDirectory("chrome_profile_copy_");
            File sourceProfile = new File(profilePath, profileName);
            File targetProfile = new File(tempDir.toFile(), profileName);
            
            logger.info("Copying profile from {} to {}...", sourceProfile.getAbsolutePath(), targetProfile.getAbsolutePath());
            
            if (!targetProfile.mkdirs()) {
                logger.warn("Could not create target profile directory, it might already exist.");
            }

            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("mac") || os.contains("linux")) {
                // Using cp -R to copy the profile directory into the temp user-data-dir
                String[] cmd = {"cp", "-R", sourceProfile.getAbsolutePath(), tempDir.toString()};
                Process p = Runtime.getRuntime().exec(cmd);
                int exitCode = p.waitFor();
                if (exitCode != 0) {
                    logger.error("cp command failed with exit code {}", exitCode);
                }
            } else {
                logger.warn("Profile copying is not fully implemented for this OS. Falling back to original path.");
                return profilePath;
            }

            // Remove lock file from copy
            String lockFileName = os.contains("mac") ? "SingletonLock" : "lock";
            File lockInCopy = new File(targetProfile, lockFileName);
            if (lockInCopy.exists()) {
                lockInCopy.delete();
                logger.info("Removed lock file from profile copy.");
            }

            // Also check for SingletonLock in the root of the copied user-data-dir
            File rootLockInCopy = new File(tempDir.toFile(), lockFileName);
            if (rootLockInCopy.exists()) {
                rootLockInCopy.delete();
                logger.info("Removed root lock file from user-data-dir copy.");
            }

            // Add shutdown hook to clean up
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    Files.walk(tempDir)
                         .sorted(Comparator.reverseOrder())
                         .map(Path::toFile)
                         .forEach(File::delete);
                } catch (IOException ignored) {}
            }));

            return tempDir.toString();
        } catch (Exception e) {
            logger.error("Error during profile copy: {}", e.getMessage(), e);
            return profilePath;
        }
    }
}
