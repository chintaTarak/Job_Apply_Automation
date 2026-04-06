package org.example.tests;

import org.example.base.BaseTest;
import org.example.config.ConfigReader;
import org.example.pages.naukri.NaukriJobDetailsPage;
import org.example.pages.naukri.NaukriJobSearchPage;
import org.example.pages.naukri.NaukriLoginPage;
import org.testng.annotations.Test;

import java.util.Set;

public class NaukriJobApplicationTest extends BaseTest {

    @Test(priority = 1, description = "Apply to jobs on Naukri")
    public void testNaukriJobApplication() throws InterruptedException {
        logger.info("Starting Naukri job application test");

        // Login to Naukri
        NaukriLoginPage loginPage = new NaukriLoginPage(driver);
        NaukriJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        // Verify login
        if (!loginPage.isLoginSuccessful()) {
            logger.error("Naukri login failed");
            return;
        }

        logger.info("Naukri login successful");

        // Search for jobs
        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();

        searchPage.searchJobs(keywords[0], locations[0]);

        int maxApplications = ConfigReader.getMaxApplicationsPerDay();
        int applicationsSubmitted = 0;
        int jobCount = searchPage.getJobCount();

        logger.info("Found {} jobs to process", jobCount);

        // Apply to jobs
        for (int i = 0; i < jobCount && applicationsSubmitted < maxApplications; i++) {
            try {
                logger.info("Processing job #{}", i + 1);

                String jobTitle = searchPage.getJobTitleByIndex(i);
                String company = searchPage.getCompanyNameByIndex(i);

                logger.info("Job: {} at {}", jobTitle, company);

                // Store current window handle
                String mainWindow = driver.getWindowHandle();

                // Open job in new tab
                NaukriJobDetailsPage detailsPage = searchPage.openJobDetails(i);

                // Get all window handles
                Set<String> allWindows = driver.getWindowHandles();

                // Switch to job details window
                for (String window : allWindows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        break;
                    }
                }

                // Check if job is available for application
                if (detailsPage.isApplyButtonAvailable()) {
                    detailsPage.printJobDetails();

                    // Apply to job (customize these values in config or use actual data)
                    detailsPage.applyToJob(
                            ConfigReader.getNaukriEmail(),
                            "9876543210", // Add to config
                            "5 LPA",      // Current CTC - add to config
                            "8 LPA",      // Expected CTC - add to config
                            "30 Days"     // Notice period - add to config
                    );

                    applicationsSubmitted++;
                    logger.info("Application #{} submitted", applicationsSubmitted);
                } else {
                    logger.info("Job not available for application, skipping");
                }

                // Close job details tab and switch back to main window
                driver.close();
                driver.switchTo().window(mainWindow);

                // Small delay between applications
                Thread.sleep(3000);

            } catch (Exception e) {
                logger.error("Error processing job #{}: {}", i + 1, e.getMessage());

                // Ensure we're back on the main window
                try {
                    String mainWindow = driver.getWindowHandles().iterator().next();
                    driver.switchTo().window(mainWindow);
                } catch (Exception ex) {
                    logger.error("Failed to switch back to main window: {}", ex.getMessage());
                }
            }
        }

        logger.info("Total applications submitted: {}", applicationsSubmitted);
    }

    @Test(priority = 2, description = "Search jobs on Naukri and collect information")
    public void testSearchJobs() throws InterruptedException {
        logger.info("Starting Naukri job search test");

        // Login
        NaukriLoginPage loginPage = new NaukriLoginPage(driver);
        NaukriJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        // Search for multiple keywords
        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();

        for (String keyword : keywords) {
            logger.info("Searching for: {}", keyword);
            searchPage.searchJobs(keyword, locations[0]);

            int jobCount = searchPage.getJobCount();
            logger.info("Found {} jobs for keyword: {}", jobCount, keyword);

            // Print job titles
            searchPage.getJobTitles().forEach(title ->
                    logger.info("  - {}", title)
            );

            // Navigate through pages if available
            if (searchPage.isNextPageAvailable()) {
                searchPage.clickNextPage();
                logger.info("Moved to page {}", searchPage.getCurrentPageNumber());
            }

            Thread.sleep(2000);
        }
    }

    @Test(priority = 3, description = "Save interesting jobs on Naukri")
    public void testSaveJobs() throws InterruptedException {
        logger.info("Starting Naukri save jobs test");

        // Login
        NaukriLoginPage loginPage = new NaukriLoginPage(driver);
        NaukriJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        // Search
        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();

        searchPage.searchJobs(keywords[0], locations[0]);

        int jobCount = searchPage.getJobCount();
        String mainWindow = driver.getWindowHandle();

        // Save first 5 jobs
        for (int i = 0; i < Math.min(jobCount, 5); i++) {
            try {
                NaukriJobDetailsPage detailsPage = searchPage.openJobDetails(i);

                // Switch to new window
                for (String window : driver.getWindowHandles()) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        break;
                    }
                }

                String jobTitle = detailsPage.getJobTitle();
                logger.info("Saving job: {}", jobTitle);

                detailsPage.saveJob();

                // Close and switch back
                driver.close();
                driver.switchTo().window(mainWindow);

                Thread.sleep(2000);

            } catch (Exception e) {
                logger.error("Error saving job #{}: {}", i + 1, e.getMessage());
            }
        }
    }
}
