package org.example.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static Properties properties;
    private static final String CONFIG_FILE_PATH = "src/main/resources/config.properties";

    static {
        properties = new Properties();
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = new FileInputStream(CONFIG_FILE_PATH)) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties file: " + e.getMessage());
        }
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found in config.properties");
        }
        return value;
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getIntProperty(String key) {
        return Integer.parseInt(getProperty(key));
    }

    public static boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }

    // Browser Config
    public static String getBrowser() {
        return getProperty("browser");
    }

    public static boolean isHeadless() {
        return getBooleanProperty("headless");
    }

    public static boolean useExistingProfile() {
        return getBooleanProperty("use.existing.profile");
    }

    public static String getChromeProfilePath() {
        return getProperty("chrome.profile.path");
    }

    public static String getChromeProfileName() {
        return getProperty("chrome.profile.name", "Default");
    }

    public static int getImplicitWait() {
        return getIntProperty("implicit.wait");
    }

    public static int getExplicitWait() {
        return getIntProperty("explicit.wait");
    }

    public static int getPageLoadTimeout() {
        return getIntProperty("page.load.timeout");
    }

    // LinkedIn Config
    public static String getLinkedInUrl() {
        return getProperty("linkedin.url");
    }

    public static String getLinkedInEmail() {
        return getProperty("linkedin.email");
    }

    public static String getLinkedInPassword() {
        return getProperty("linkedin.password");
    }

    // Naukri Config
    public static String getNaukriUrl() {
        return getProperty("naukri.url");
    }

    public static String getNaukriEmail() {
        return getProperty("naukri.email");
    }

    public static String getNaukriPassword() {
        return getProperty("naukri.password");
    }

    // Job Search Preferences
    public static String[] getJobKeywords() {
        return getProperty("job.keywords").split(",");
    }

    public static String[] getJobLocations() {
        return getProperty("job.location").split(",");
    }

    public static String getJobExperience() {
        return getProperty("job.experience");
    }

    // Application Settings
    public static boolean isAutoApplyEasy() {
        return getBooleanProperty("auto.apply.easy");
    }

    public static int getMaxApplicationsPerDay() {
        return getIntProperty("max.applications.per.day");
    }

    public static boolean isScreenshotOnFailure() {
        return getBooleanProperty("screenshot.on.failure");
    }

    public static String getScreenshotPath() {
        return getProperty("screenshot.path");
    }
}
