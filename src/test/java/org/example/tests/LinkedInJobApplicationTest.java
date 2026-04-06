package org.example.tests;

import org.example.base.BaseTest;
import org.example.config.ConfigReader;
import org.example.pages.linkedin.LinkedInJobDetailsPage;
import org.example.pages.linkedin.LinkedInJobSearchPage;
import org.example.pages.linkedin.LinkedInLoginPage;
import org.testng.annotations.Test;

public class LinkedInJobApplicationTest extends BaseTest {

    @Test(priority = 1, description = "Apply to jobs on LinkedIn with Easy Apply")
    public void testLinkedInJobApplication() throws InterruptedException {
        logger.info("Starting LinkedIn job application test");

        // Login to LinkedIn
        LinkedInLoginPage loginPage = new LinkedInLoginPage(driver);
        LinkedInJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        // Verify login
        if (!loginPage.isLoginSuccessful()) {
            logger.error("LinkedIn login failed");
            return;
        }

        logger.info("LinkedIn login successful");

        // Search for jobs
        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();

        searchPage.searchJobs(keywords[0], locations[0]);
        searchPage.applyEasyApplyFilter();

        int maxApplications = ConfigReader.getMaxApplicationsPerDay();
        int applicationsSubmitted = 0;
        int jobCount = searchPage.getJobCount();

        logger.info("Found {} jobs to process", jobCount);

        // Apply to jobs
        for (int i = 0; i < jobCount && applicationsSubmitted < maxApplications; i++) {
            try {
                logger.info("Processing job #{}", i + 1);

                // Check if job has Easy Apply
                if (searchPage.hasEasyApplyButton(i)) {
                    LinkedInJobDetailsPage detailsPage = searchPage.openJobDetailsPage(i);

                    String jobTitle = detailsPage.getJobTitle();
                    String company = detailsPage.getCompanyName();
                    logger.info("Applying to: {} at {}", jobTitle, company);

                    // Apply to job
                    detailsPage.applyToJob();
                    applicationsSubmitted++;

                    logger.info("Application #{} submitted", applicationsSubmitted);

                    // Small delay between applications
                    Thread.sleep(3000);
                } else {
                    logger.info("Job #{} does not have Easy Apply, skipping", i + 1);
                }

            } catch (Exception e) {
                logger.error("Error processing job #{}: {}", i + 1, e.getMessage());
            }
        }

        logger.info("Total applications submitted: {}", applicationsSubmitted);
    }

    @Test(priority = 2, description = "Search and save jobs on LinkedIn")
    public void testSearchAndSaveJobs() throws InterruptedException {
        logger.info("Starting LinkedIn job search and save test");

        // Login
        LinkedInLoginPage loginPage = new LinkedInLoginPage(driver);
        LinkedInJobSearchPage searchPage = loginPage.loginWithConfigCredentials();

        // Search for jobs
        String[] keywords = ConfigReader.getJobKeywords();
        String[] locations = ConfigReader.getJobLocations();

        searchPage.searchJobs(keywords[0], locations[0]);

        int jobCount = searchPage.getJobCount();
        logger.info("Found {} jobs", jobCount);

        // Save jobs for later review
        for (int i = 0; i < Math.min(jobCount, 10); i++) {
            try {
                LinkedInJobDetailsPage detailsPage = searchPage.openJobDetailsPage(i);

                String jobTitle = detailsPage.getJobTitle();
                logger.info("Saving job: {}", jobTitle);

                detailsPage.saveJob();

                // Go back to search results
                driver.navigate().back();
                Thread.sleep(2000);

            } catch (Exception e) {
                logger.error("Error saving job #{}: {}", i + 1, e.getMessage());
            }
        }
    }
}
