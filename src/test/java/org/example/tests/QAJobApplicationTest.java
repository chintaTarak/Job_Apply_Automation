package org.example.tests;

import org.example.base.BaseTest;
import org.example.config.ConfigReader;
import org.example.pages.linkedin.LinkedInJobDetailsPage;
import org.example.pages.linkedin.LinkedInJobSearchPage;
import org.example.pages.linkedin.LinkedInLoginPage;
import org.example.pages.naukri.NaukriJobDetailsPage;
import org.example.pages.naukri.NaukriJobSearchPage;
import org.example.pages.naukri.NaukriLoginPage;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.Set;

/**
 * Specialized test class for QA, Testing, Support, and Junior Engineering roles
 * Iterates through multiple job keywords to maximize coverage
 */
public class QAJobApplicationTest extends BaseTest {

    private Set<String> appliedJobs = new HashSet<>();

    @Test(priority = 1, description = "Apply to QA/Testing jobs on LinkedIn")
    public void testLinkedInQAJobApplication() throws InterruptedException {
        logger.info("=== Starting LinkedIn QA/Testing Job Application ===");

        // Login to LinkedIn
        LinkedInLoginPage loginPage = new LinkedInLoginPage(driver);
        LinkedInJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        if (!loginPage.isLoginSuccessful()) {
            logger.error("LinkedIn login failed. Please check credentials.");
            return;
        }

        logger.info("✓ LinkedIn login successful");

        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();
        int maxApplications = ConfigReader.getMaxApplicationsPerDay();
        int applicationsSubmitted = 0;

        logger.info("Target roles: {} keywords configured", keywords.length);
        logger.info("Target locations: {}", String.join(", ", locations));
        logger.info("Daily application limit: {}", maxApplications);

        // Iterate through each keyword
        for (String keyword : keywords) {
            if (applicationsSubmitted >= maxApplications) {
                logger.info("✓ Daily application limit reached: {}/{}", applicationsSubmitted, maxApplications);
                break;
            }

            keyword = keyword.trim();
            logger.info("\n--- Searching for: {} ---", keyword);

            // Search for each location
            for (String location : locations) {
                if (applicationsSubmitted >= maxApplications) {
                    break;
                }

                location = location.trim();
                logger.info("Location: {}", location);

                try {
                    // Search for jobs
                    searchPage.searchJobs(keyword, location);
                    searchPage.applyEasyApplyFilter();

                    int jobCount = searchPage.getJobCount();
                    logger.info("Found {} jobs for '{}' in '{}'", jobCount, keyword, location);

                    // Apply to jobs
                    for (int i = 0; i < jobCount && applicationsSubmitted < maxApplications; i++) {
                        try {
                            if (searchPage.hasEasyApplyButton(i)) {
                                LinkedInJobDetailsPage detailsPage = searchPage.openJobDetailsPage(i);

                                String jobTitle = detailsPage.getJobTitle();
                                String company = detailsPage.getCompanyName();
                                String jobKey = company + ":" + jobTitle;

                                // Avoid duplicate applications
                                if (appliedJobs.contains(jobKey)) {
                                    logger.info("⊘ Already applied to: {} at {}", jobTitle, company);
                                    continue;
                                }

                                logger.info("→ Applying to: {} at {}", jobTitle, company);

                                // Apply to job
                                detailsPage.applyToJob();
                                applicationsSubmitted++;
                                appliedJobs.add(jobKey);

                                logger.info("✓ Application #{} submitted successfully", applicationsSubmitted);

                                // Delay between applications
                                Thread.sleep(3000);

                            } else {
                                logger.debug("Job #{} does not have Easy Apply, skipping", i + 1);
                            }

                        } catch (Exception e) {
                            logger.error("✗ Error processing job #{}: {}", i + 1, e.getMessage());
                        }
                    }

                    // Check if we should continue to next page
                    if (searchPage.isNextPageAvailable() && applicationsSubmitted < maxApplications) {
                        logger.info("Moving to next page...");
                        searchPage.clickNextPage();
                        Thread.sleep(2000);
                    }

                } catch (Exception e) {
                    logger.error("✗ Error searching for '{}' in '{}': {}", keyword, location, e.getMessage());
                }

                // Small delay between location searches
                Thread.sleep(2000);
            }
        }

        logger.info("\n=== LinkedIn Application Summary ===");
        logger.info("Total applications submitted: {}/{}", applicationsSubmitted, maxApplications);
        logger.info("Unique companies applied to: {}", appliedJobs.size());
        logger.info("=====================================");
    }

    @Test(priority = 2, description = "Apply to QA/Testing jobs on Naukri")
    public void testNaukriQAJobApplication() throws InterruptedException {
        logger.info("=== Starting Naukri QA/Testing Job Application ===");

        // Login to Naukri
        NaukriLoginPage loginPage = new NaukriLoginPage(driver);
        NaukriJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        if (!loginPage.isLoginSuccessful()) {
            logger.error("Naukri login failed. Please check credentials.");
            return;
        }

        logger.info("✓ Naukri login successful");

        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();
        int maxApplications = ConfigReader.getMaxApplicationsPerDay();
        int applicationsSubmitted = 0;

        logger.info("Target roles: {} keywords configured", keywords.length);
        logger.info("Target locations: {}", String.join(", ", locations));
        logger.info("Daily application limit: {}", maxApplications);

        // Iterate through each keyword
        for (String keyword : keywords) {
            if (applicationsSubmitted >= maxApplications) {
                logger.info("✓ Daily application limit reached: {}/{}", applicationsSubmitted, maxApplications);
                break;
            }

            keyword = keyword.trim();
            logger.info("\n--- Searching for: {} ---", keyword);

            // Search for each location
            for (String location : locations) {
                if (applicationsSubmitted >= maxApplications) {
                    break;
                }

                location = location.trim();
                logger.info("Location: {}", location);

                try {
                    // Search for jobs
                    searchPage.searchJobs(keyword, location);

                    int jobCount = searchPage.getJobCount();
                    logger.info("Found {} jobs for '{}' in '{}'", jobCount, keyword, location);

                    String mainWindow = driver.getWindowHandle();

                    // Apply to jobs
                    for (int i = 0; i < jobCount && applicationsSubmitted < maxApplications; i++) {
                        try {
                            String jobTitle = searchPage.getJobTitleByIndex(i);
                            String company = searchPage.getCompanyNameByIndex(i);
                            String jobKey = company + ":" + jobTitle;

                            // Avoid duplicate applications
                            if (appliedJobs.contains(jobKey)) {
                                logger.info("⊘ Already applied to: {} at {}", jobTitle, company);
                                continue;
                            }

                            logger.info("→ Processing: {} at {}", jobTitle, company);

                            // Open job details
                            NaukriJobDetailsPage detailsPage = searchPage.openJobDetails(i);

                            // Switch to new window
                            Set<String> allWindows = driver.getWindowHandles();
                            for (String window : allWindows) {
                                if (!window.equals(mainWindow)) {
                                    driver.switchTo().window(window);
                                    break;
                                }
                            }

                            // Check if apply button is available
                            if (detailsPage.isApplyButtonAvailable()) {
                                detailsPage.printJobDetails();

                                // Apply to job
                                detailsPage.applyToJob(
                                        ConfigReader.getNaukriEmail(),
                                        "9876543210",  // Add phone to config if needed
                                        "3 LPA",
                                        "5 LPA",
                                        "Immediate"
                                );

                                applicationsSubmitted++;
                                appliedJobs.add(jobKey);
                                logger.info("✓ Application #{} submitted successfully", applicationsSubmitted);
                            } else {
                                logger.info("⊘ Apply button not available for this job");
                            }

                            // Close job details tab and switch back
                            driver.close();
                            driver.switchTo().window(mainWindow);

                            // Delay between applications
                            Thread.sleep(3000);

                        } catch (Exception e) {
                            logger.error("✗ Error processing job #{}: {}", i + 1, e.getMessage());

                            // Ensure we're back on main window
                            try {
                                driver.switchTo().window(mainWindow);
                            } catch (Exception ex) {
                                logger.error("Failed to switch back to main window");
                            }
                        }
                    }

                    // Check if we should continue to next page
                    if (searchPage.isNextPageAvailable() && applicationsSubmitted < maxApplications) {
                        logger.info("Moving to next page...");
                        searchPage.clickNextPage();
                        Thread.sleep(2000);
                    }

                } catch (Exception e) {
                    logger.error("✗ Error searching for '{}' in '{}': {}", keyword, location, e.getMessage());
                }

                // Small delay between location searches
                Thread.sleep(2000);
            }
        }

        logger.info("\n=== Naukri Application Summary ===");
        logger.info("Total applications submitted: {}/{}", applicationsSubmitted, maxApplications);
        logger.info("Unique companies applied to: {}", appliedJobs.size());
        logger.info("===================================");
    }

    @Test(priority = 3, description = "Search and save QA/Testing jobs for review")
    public void testSearchAndSaveQAJobs() throws InterruptedException {
        logger.info("=== Searching and Saving QA/Testing Jobs ===");

        // Login to LinkedIn
        LinkedInLoginPage loginPage = new LinkedInLoginPage(driver);
        LinkedInJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();
        int savedCount = 0;

        // Search for key QA roles
        String[] priorityKeywords = {
                "QA Engineer",
                "QA Analyst",
                "Software Tester",
                "Test Engineer",
                "Junior QA Engineer"
        };

        for (String keyword : priorityKeywords) {
            logger.info("Searching for: {}", keyword);

            try {
                searchPage.searchJobs(keyword, locations[0]);

                int jobCount = Math.min(searchPage.getJobCount(), 5); // Save top 5 from each search

                for (int i = 0; i < jobCount; i++) {
                    try {
                        LinkedInJobDetailsPage detailsPage = searchPage.openJobDetailsPage(i);
                        String jobTitle = detailsPage.getJobTitle();

                        logger.info("Saving: {}", jobTitle);
                        detailsPage.saveJob();
                        savedCount++;

                        driver.navigate().back();
                        Thread.sleep(2000);

                    } catch (Exception e) {
                        logger.error("Error saving job #{}: {}", i + 1, e.getMessage());
                    }
                }

            } catch (Exception e) {
                logger.error("Error searching for '{}': {}", keyword, e.getMessage());
            }
        }

        logger.info("Total jobs saved: {}", savedCount);
    }
}
