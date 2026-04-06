package org.example.pages.naukri;

import org.example.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class NaukriJobDetailsPage extends BasePage {

    // Locators
    private final By jobTitle = By.xpath("//h1[contains(@class, 'jd-header-title')]");
    private final By companyName = By.xpath("//a[contains(@class, 'comp-name')]");
    private final By jobExperience = By.xpath("//span[contains(@class, 'exp')]");
    private final By jobSalary = By.xpath("//span[contains(@class, 'salary')]");
    private final By jobLocation = By.xpath("//span[contains(@class, 'loc')]");
    private final By jobDescription = By.xpath("//div[contains(@class, 'job-desc')]");
    private final By applyButton = By.xpath("//button[contains(@id, 'apply-button')]");
    private final By loginToApply = By.xpath("//div[contains(@class, 'login-to-apply')]");
    private final By saveJobButton = By.xpath("//span[contains(@class, 'save-job')]");

    // Application Modal
    private final By applicationModal = By.xpath("//div[contains(@class, 'apply-popup')]");
    private final By uploadResumeButton = By.xpath("//input[@type='file']");
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By mobileInput = By.xpath("//input[@type='tel']");
    private final By currentCTCInput = By.xpath("//input[contains(@placeholder, 'Current CTC')]");
    private final By expectedCTCInput = By.xpath("//input[contains(@placeholder, 'Expected CTC')]");
    private final By noticePeriodDropdown = By.xpath("//select[contains(@name, 'noticePeriod')]");
    private final By submitApplicationButton = By.xpath("//button[contains(@class, 'submit-application')]");
    private final By closeModalButton = By.xpath("//div[contains(@class, 'crossIcon')]");
    private final By applicationSuccessMessage = By.xpath("//div[contains(@class, 'success-message')]");

    public NaukriJobDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String getJobTitle() {
        try {
            waitForElementToBeVisible(jobTitle);
            return getText(jobTitle);
        } catch (Exception e) {
            logger.error("Failed to get job title: {}", e.getMessage());
            return "";
        }
    }

    public String getCompanyName() {
        try {
            return getText(companyName);
        } catch (Exception e) {
            logger.error("Failed to get company name: {}", e.getMessage());
            return "";
        }
    }

    public String getJobExperience() {
        try {
            return getText(jobExperience);
        } catch (Exception e) {
            logger.error("Failed to get job experience: {}", e.getMessage());
            return "";
        }
    }

    public String getJobSalary() {
        try {
            return getText(jobSalary);
        } catch (Exception e) {
            logger.debug("Salary information not available");
            return "Not Disclosed";
        }
    }

    public String getJobLocation() {
        try {
            return getText(jobLocation);
        } catch (Exception e) {
            logger.error("Failed to get job location: {}", e.getMessage());
            return "";
        }
    }

    public String getJobDescription() {
        try {
            scrollToElement(jobDescription);
            return getText(jobDescription);
        } catch (Exception e) {
            logger.error("Failed to get job description: {}", e.getMessage());
            return "";
        }
    }

    public boolean isApplyButtonAvailable() {
        try {
            return isElementDisplayed(applyButton);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickApply() {
        logger.info("Clicking Apply button");
        try {
            if (isApplyButtonAvailable()) {
                scrollToElement(applyButton);
                click(applyButton);
                sleep(2000);
            } else {
                logger.warn("Apply button not available");
            }
        } catch (Exception e) {
            logger.error("Failed to click Apply: {}", e.getMessage());
        }
    }

    public void fillApplicationForm(String email, String mobile, String currentCTC, String expectedCTC, String noticePeriod) {
        logger.info("Filling application form");
        try {
            // Wait for modal to appear
            if (isElementDisplayed(applicationModal)) {
                sleep(1000);

                // Fill email
                if (isElementDisplayed(emailInput)) {
                    sendKeys(emailInput, email);
                }

                // Fill mobile
                if (isElementDisplayed(mobileInput)) {
                    sendKeys(mobileInput, mobile);
                }

                // Fill current CTC
                if (isElementDisplayed(currentCTCInput)) {
                    sendKeys(currentCTCInput, currentCTC);
                }

                // Fill expected CTC
                if (isElementDisplayed(expectedCTCInput)) {
                    sendKeys(expectedCTCInput, expectedCTC);
                }

                // Select notice period
                if (isElementDisplayed(noticePeriodDropdown)) {
                    selectByVisibleText(noticePeriodDropdown, noticePeriod);
                }

                logger.info("Application form filled successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to fill application form: {}", e.getMessage());
        }
    }

    public void uploadResume(String resumePath) {
        logger.info("Uploading resume: {}", resumePath);
        try {
            if (isElementPresent(uploadResumeButton)) {
                driver.findElement(uploadResumeButton).sendKeys(resumePath);
                sleep(2000);
                logger.info("Resume uploaded successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to upload resume: {}", e.getMessage());
        }
    }

    public void submitApplication() {
        logger.info("Submitting application");
        try {
            if (isElementDisplayed(submitApplicationButton)) {
                click(submitApplicationButton);
                sleep(3000);
                logger.info("Application submitted successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to submit application: {}", e.getMessage());
        }
    }

    public void closeApplicationModal() {
        logger.info("Closing application modal");
        try {
            if (isElementDisplayed(closeModalButton)) {
                click(closeModalButton);
                sleep(1000);
            }
        } catch (Exception e) {
            logger.error("Failed to close modal: {}", e.getMessage());
        }
    }

    public void applyToJob(String email, String mobile, String currentCTC, String expectedCTC, String noticePeriod) {
        logger.info("Starting job application process");
        clickApply();
        sleep(2000);

        try {
            fillApplicationForm(email, mobile, currentCTC, expectedCTC, noticePeriod);
            sleep(1000);
            submitApplication();
            sleep(2000);

            // Verify submission
            if (isApplicationSuccessful()) {
                logger.info("Application completed successfully");
            } else {
                logger.warn("Application may not have been submitted");
                takeScreenshot("application_status");
            }
        } catch (Exception e) {
            logger.error("Error during application: {}", e.getMessage());
            takeScreenshot("application_error");
            closeApplicationModal();
        }
    }

    public void saveJob() {
        logger.info("Saving job");
        try {
            if (isElementDisplayed(saveJobButton)) {
                click(saveJobButton);
                sleep(1000);
            }
        } catch (Exception e) {
            logger.error("Failed to save job: {}", e.getMessage());
        }
    }

    public boolean isApplicationSuccessful() {
        try {
            return isElementDisplayed(applicationSuccessMessage);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isLoginRequired() {
        return isElementDisplayed(loginToApply);
    }

    public void printJobDetails() {
        logger.info("===== Job Details =====");
        logger.info("Title: {}", getJobTitle());
        logger.info("Company: {}", getCompanyName());
        logger.info("Experience: {}", getJobExperience());
        logger.info("Salary: {}", getJobSalary());
        logger.info("Location: {}", getJobLocation());
        logger.info("======================");
    }
}
