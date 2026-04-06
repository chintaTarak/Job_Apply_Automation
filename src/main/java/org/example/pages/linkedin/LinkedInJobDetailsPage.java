package org.example.pages.linkedin;

import org.example.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class LinkedInJobDetailsPage extends BasePage {

    // Locators
    private final By jobTitle = By.xpath("//h1[contains(@class, 'job-title')]");
    private final By companyName = By.xpath("//a[contains(@class, 'job-card-container__company-name')]");
    private final By jobLocation = By.xpath("//span[contains(@class, 'job-card-container__metadata-item')]");
    private final By easyApplyButton = By.xpath("//button[contains(@class, 'jobs-apply-button') and contains(., 'Easy Apply')]");
    private final By applyButton = By.xpath("//button[contains(., 'Apply')]");
    private final By saveJobButton = By.xpath("//button[contains(@aria-label, 'Save')]");

    // Application Modal Locators
    private final By applicationModal = By.xpath("//div[contains(@class, 'jobs-easy-apply-modal')]");
    private final By nextButton = By.xpath("//button[contains(@aria-label, 'Continue') or contains(@aria-label, 'Next')]");
    private final By reviewButton = By.xpath("//button[contains(@aria-label, 'Review')]");
    private final By submitButton = By.xpath("//button[contains(@aria-label, 'Submit application')]");
    private final By closeButton = By.xpath("//button[@aria-label='Dismiss']");
    private final By phoneInput = By.xpath("//input[contains(@id, 'phone')]");
    private final By resumeUpload = By.xpath("//input[@type='file']");
    private final By textInputs = By.xpath("//input[@type='text']");
    private final By textAreas = By.xpath("//textarea");
    private final By radioButtons = By.xpath("//input[@type='radio']");
    private final By checkboxes = By.xpath("//input[@type='checkbox']");
    private final By dropdowns = By.xpath("//select");

    public LinkedInJobDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String getJobTitle() {
        try {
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

    public String getJobLocation() {
        try {
            return getText(jobLocation);
        } catch (Exception e) {
            logger.error("Failed to get job location: {}", e.getMessage());
            return "";
        }
    }

    public boolean isEasyApplyAvailable() {
        return isElementDisplayed(easyApplyButton);
    }

    public void clickEasyApply() {
        logger.info("Clicking Easy Apply button");
        try {
            if (isEasyApplyAvailable()) {
                click(easyApplyButton);
                sleep(2000);
            } else {
                logger.warn("Easy Apply button not available");
            }
        } catch (Exception e) {
            logger.error("Failed to click Easy Apply: {}", e.getMessage());
        }
    }

    public void fillApplicationForm() {
        logger.info("Filling application form");
        try {
            // Wait for modal to appear
            waitForElementToBeVisible(applicationModal);
            sleep(1000);

            // Fill phone number if present
            if (isElementPresent(phoneInput)) {
                sendKeys(phoneInput, "9876543210"); // Use actual phone from config
            }

            // Handle text inputs
            List<WebElement> inputs = driver.findElements(textInputs);
            for (WebElement input : inputs) {
                if (input.getAttribute("value") == null || input.getAttribute("value").isEmpty()) {
                    String label = input.getAttribute("aria-label");
                    if (label != null && !label.isEmpty()) {
                        logger.debug("Filling input: {}", label);
                        // Add logic to fill based on label
                    }
                }
            }

            // Handle text areas
            List<WebElement> areas = driver.findElements(textAreas);
            for (WebElement area : areas) {
                if (area.getText().isEmpty()) {
                    area.sendKeys("I am interested in this position and believe my skills align well with the requirements.");
                }
            }

        } catch (Exception e) {
            logger.error("Failed to fill application form: {}", e.getMessage());
        }
    }

    public void clickNext() {
        logger.info("Clicking Next button");
        try {
            if (isElementDisplayed(nextButton)) {
                click(nextButton);
                sleep(2000);
            }
        } catch (Exception e) {
            logger.error("Failed to click Next: {}", e.getMessage());
        }
    }

    public void clickReview() {
        logger.info("Clicking Review button");
        try {
            if (isElementDisplayed(reviewButton)) {
                click(reviewButton);
                sleep(2000);
            }
        } catch (Exception e) {
            logger.error("Failed to click Review: {}", e.getMessage());
        }
    }

    public void clickSubmit() {
        logger.info("Clicking Submit button");
        try {
            if (isElementDisplayed(submitButton)) {
                click(submitButton);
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
            if (isElementDisplayed(closeButton)) {
                click(closeButton);
                sleep(1000);
            }
        } catch (Exception e) {
            logger.error("Failed to close modal: {}", e.getMessage());
        }
    }

    public void applyToJob() {
        logger.info("Starting job application process");
        clickEasyApply();

        int maxSteps = 5;
        int currentStep = 0;

        while (currentStep < maxSteps) {
            try {
                fillApplicationForm();
                sleep(1000);

                if (isElementDisplayed(submitButton)) {
                    clickSubmit();
                    break;
                } else if (isElementDisplayed(reviewButton)) {
                    clickReview();
                } else if (isElementDisplayed(nextButton)) {
                    clickNext();
                } else {
                    logger.warn("No action button found, exiting application");
                    break;
                }

                currentStep++;
            } catch (Exception e) {
                logger.error("Error during application step {}: {}", currentStep, e.getMessage());
                takeScreenshot("application_error");
                closeApplicationModal();
                break;
            }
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

    public boolean isApplicationModalOpen() {
        return isElementDisplayed(applicationModal);
    }
}
