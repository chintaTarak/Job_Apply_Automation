package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.base.DriverManager;
import org.example.config.ConfigReader;
import org.example.pages.linkedin.LinkedInJobSearchPage;
import org.example.pages.linkedin.LinkedInLoginPage;
import org.example.pages.naukri.NaukriJobSearchPage;
import org.example.pages.naukri.NaukriLoginPage;
import org.openqa.selenium.WebDriver;

/**
 * Main entry point for Job Application Automation
 *
 * This class demonstrates how to use the framework programmatically.
 * For automated test execution, use TestNG tests instead.
 */
public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("===== Job Application Automation Framework =====");
        logger.info("Version: 1.0");
        logger.info("Author: Job Seeker");
        logger.info("===============================================");

        System.out.println("\n╔════════════════════════════════════════════════╗");
        System.out.println("║  Job Application Automation Framework v1.0    ║");
        System.out.println("╚════════════════════════════════════════════════╝\n");

        System.out.println("Supported Platforms:");
        System.out.println("  1. LinkedIn (Easy Apply)");
        System.out.println("  2. Naukri.com\n");

        System.out.println("How to use:");
        System.out.println("  - Update config.properties with your credentials");
        System.out.println("  - Run tests using: mvn test");
        System.out.println("  - Or execute individual test classes from IDE\n");

        System.out.println("Configuration:");
        System.out.println("  Browser: " + ConfigReader.getBrowser());
        System.out.println("  Headless: " + ConfigReader.isHeadless());
        System.out.println("  Max Applications/Day: " + ConfigReader.getMaxApplicationsPerDay());
        System.out.println("  Job Keywords: " + String.join(", ", ConfigReader.getJobKeywords()));
        System.out.println("  Locations: " + String.join(", ", ConfigReader.getJobLocations()));

        System.out.println("\n" + "═".repeat(50));
        System.out.println("Run TestNG tests to start automation!");
        System.out.println("═".repeat(50) + "\n");

        // Uncomment below to run a quick demo
        // runLinkedInDemo();
        // runNaukriDemo();
    }

    /**
     * Demo method for LinkedIn automation
     * Uncomment the call in main() to run
     */
    private static void runLinkedInDemo() {
        logger.info("Running LinkedIn Demo");
        WebDriver driver = null;

        try {
            driver = DriverManager.getDriver();

            LinkedInLoginPage loginPage = new LinkedInLoginPage(driver);
            LinkedInJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

            if (loginPage.isLoginSuccessful()) {
                logger.info("LinkedIn login successful");
                searchPage.searchJobs("Java Developer", "Bangalore");
                logger.info("Found jobs: " + searchPage.getJobCount());
            }

        } catch (Exception e) {
            logger.error("Error in LinkedIn demo: " + e.getMessage());
        } finally {
            if (driver != null) {
                DriverManager.quitDriver();
            }
        }
    }

    /**
     * Demo method for Naukri automation
     * Uncomment the call in main() to run
     */
    private static void runNaukriDemo() {
        logger.info("Running Naukri Demo");
        WebDriver driver = null;

        try {
            driver = DriverManager.getDriver();

            NaukriLoginPage loginPage = new NaukriLoginPage(driver);
            NaukriJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

            if (loginPage.isLoginSuccessful()) {
                logger.info("Naukri login successful");
                searchPage.searchJobs("Java Developer", "Bangalore");
                logger.info("Found jobs: " + searchPage.getJobCount());
            }

        } catch (Exception e) {
            logger.error("Error in Naukri demo: " + e.getMessage());
        } finally {
            if (driver != null) {
                DriverManager.quitDriver();
            }
        }
    }
}
