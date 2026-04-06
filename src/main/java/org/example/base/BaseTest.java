package org.example.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BaseTest {
    protected WebDriver driver;
    protected static final Logger logger = LogManager.getLogger(BaseTest.class);

    @BeforeSuite
    public void setupSuite() {
        logger.info("========== Test Suite Started ==========");
        createDirectories();
    }

    @BeforeMethod
    public void setup() {
        logger.info("Initializing test setup");
        driver = DriverManager.getDriver();
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        logger.info("Test execution completed: {}", result.getName());

        if (result.getStatus() == ITestResult.FAILURE) {
            logger.error("Test Failed: {}", result.getName());
            if (ConfigReader.isScreenshotOnFailure()) {
                takeScreenshot(result.getName());
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            logger.info("Test Passed: {}", result.getName());
        } else if (result.getStatus() == ITestResult.SKIP) {
            logger.warn("Test Skipped: {}", result.getName());
        }

        DriverManager.quitDriver();
    }

    @AfterSuite
    public void tearDownSuite() {
        logger.info("========== Test Suite Completed ==========");
    }

    private void createDirectories() {
        try {
            Files.createDirectories(Paths.get(ConfigReader.getScreenshotPath()));
            Files.createDirectories(Paths.get("logs"));
            logger.info("Required directories created");
        } catch (IOException e) {
            logger.error("Failed to create directories: {}", e.getMessage());
        }
    }

    private void takeScreenshot(String testName) {
        try {
            String screenshotDir = ConfigReader.getScreenshotPath();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String screenshotPath = screenshotDir + testName + "_FAILED_" + timestamp + ".png";

            File srcFile = ((org.openqa.selenium.TakesScreenshot) driver)
                    .getScreenshotAs(org.openqa.selenium.OutputType.FILE);
            Files.copy(srcFile.toPath(), Paths.get(screenshotPath));

            logger.info("Screenshot saved for failed test: {}", screenshotPath);
        } catch (Exception e) {
            logger.error("Failed to take screenshot: {}", e.getMessage());
        }
    }
}
