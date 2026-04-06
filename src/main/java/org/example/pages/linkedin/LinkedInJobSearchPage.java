package org.example.pages.linkedin;

import org.example.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class LinkedInJobSearchPage extends BasePage {

    // Locators
    private final By jobsLink = By.xpath("//a[contains(@href, '/jobs')]");
    private final By searchKeywordInput = By.xpath("//input[contains(@id, 'jobs-search-box-keyword')]");
    private final By searchLocationInput = By.xpath("//input[contains(@id, 'jobs-search-box-location')]");
    private final By searchButton = By.xpath("//button[contains(@class, 'jobs-search-box__submit-button')]");
    private final By jobCards = By.xpath("//div[contains(@class, 'job-card-container')]");
    private final By easyApplyFilter = By.xpath("//button[contains(@aria-label, 'Easy Apply')]");
    private final By jobTitle = By.xpath("//h3[contains(@class, 'job-card-list__title')]");
    private final By companyName = By.xpath("//h4[contains(@class, 'job-card-container__company-name')]");
    private final By jobLocation = By.xpath("//li[contains(@class, 'job-card-container__metadata-item')]");
    private final By easyApplyButton = By.xpath("//button[contains(@class, 'jobs-apply-button')]");
    private final By nextJobsButton = By.xpath("//button[@aria-label='View next page']");

    public LinkedInJobSearchPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToJobs() {
        logger.info("Navigating to Jobs page");
        if (isElementDisplayed(jobsLink)) {
            click(jobsLink);
            sleep(2000);
        } else {
            navigateToUrl("https://www.linkedin.com/jobs/");
        }
    }

    public void searchJobs(String keyword, String location) {
        logger.info("Searching for jobs with keyword: {} and location: {}", keyword, location);
        navigateToJobs();
        sleep(2000);

        if (isElementDisplayed(searchKeywordInput)) {
            sendKeys(searchKeywordInput, keyword);
        }

        if (isElementDisplayed(searchLocationInput)) {
            sendKeys(searchLocationInput, location);
        }

        click(searchButton);
        sleep(3000); // Wait for results to load
    }

    public void applyEasyApplyFilter() {
        logger.info("Applying Easy Apply filter");
        try {
            if (isElementDisplayed(easyApplyFilter)) {
                click(easyApplyFilter);
                sleep(2000);
            }
        } catch (Exception e) {
            logger.warn("Could not apply Easy Apply filter: {}", e.getMessage());
        }
    }

    public int getJobCount() {
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            logger.info("Found {} jobs on current page", jobs.size());
            return jobs.size();
        } catch (Exception e) {
            logger.error("Failed to get job count: {}", e.getMessage());
            return 0;
        }
    }

    public void clickJobByIndex(int index) {
        logger.info("Clicking job at index: {}", index);
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            if (index < jobs.size()) {
                jobs.get(index).click();
                sleep(2000);
            }
        } catch (Exception e) {
            logger.error("Failed to click job at index {}: {}", index, e.getMessage());
        }
    }

    public LinkedInJobDetailsPage openJobDetailsPage(int index) {
        clickJobByIndex(index);
        return new LinkedInJobDetailsPage(driver);
    }

    public List<String> getJobTitles() {
        List<String> titles = new ArrayList<>();
        try {
            List<WebElement> titleElements = driver.findElements(jobTitle);
            for (WebElement element : titleElements) {
                titles.add(element.getText());
            }
            logger.info("Retrieved {} job titles", titles.size());
        } catch (Exception e) {
            logger.error("Failed to get job titles: {}", e.getMessage());
        }
        return titles;
    }

    public boolean hasEasyApplyButton(int index) {
        try {
            clickJobByIndex(index);
            sleep(1000);
            return isElementDisplayed(easyApplyButton);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickNextPage() {
        logger.info("Clicking next page button");
        try {
            if (isElementDisplayed(nextJobsButton)) {
                scrollToElement(nextJobsButton);
                click(nextJobsButton);
                sleep(3000);
            }
        } catch (Exception e) {
            logger.warn("Could not navigate to next page: {}", e.getMessage());
        }
    }

    public boolean isNextPageAvailable() {
        return isElementDisplayed(nextJobsButton);
    }

    public void scrollToLoadMoreJobs() {
        logger.debug("Scrolling to load more jobs");
        for (int i = 0; i < 3; i++) {
            scrollToBottom();
            sleep(1000);
        }
    }
}
