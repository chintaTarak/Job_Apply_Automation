package org.example.pages.naukri;

import org.example.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class NaukriJobSearchPage extends BasePage {

    // Locators
    private final By searchKeywordInput = By.xpath("//input[@placeholder='Enter skills / designations / companies']");
    private final By searchLocationInput = By.xpath("//input[@placeholder='Enter location']");
    private final By searchButton = By.xpath("//button[contains(@class, 'qsbSubmit')]");
    private final By jobCards = By.xpath("//article[contains(@class, 'jobTuple')]");
    private final By jobTitle = By.xpath(".//a[contains(@class, 'title')]");
    private final By companyName = By.xpath(".//a[contains(@class, 'companyInfo')]");
    private final By jobExperience = By.xpath(".//span[contains(@class, 'experience')]");
    private final By jobSalary = By.xpath(".//span[contains(@class, 'salary')]");
    private final By jobLocation = By.xpath(".//span[contains(@class, 'location')]");
    private final By applyButton = By.xpath(".//button[contains(@class, 'apply-button')]");
    private final By nextPageButton = By.xpath("//a[contains(@class, 'pagination-next')]");
    private final By currentPage = By.xpath("//span[contains(@class, 'active')]//a");

    public NaukriJobSearchPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToJobSearch() {
        logger.info("Navigating to job search page");
        navigateToUrl("https://www.naukri.com/");
        sleep(2000);
    }

    public void searchJobs(String keyword, String location) {
        logger.info("Searching for jobs with keyword: {} and location: {}", keyword, location);
        navigateToJobSearch();
        sleep(2000);

        if (isElementDisplayed(searchKeywordInput)) {
            sendKeys(searchKeywordInput, keyword);
        }

        if (isElementDisplayed(searchLocationInput)) {
            sendKeys(searchLocationInput, location);
        }

        click(searchButton);
        sleep(4000); // Wait for results to load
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
                WebElement job = jobs.get(index);
                scrollToElement(By.xpath("//article[contains(@class, 'jobTuple')][" + (index + 1) + "]"));
                sleep(500);
                WebElement titleElement = job.findElement(jobTitle);
                titleElement.click();
                sleep(2000);
            }
        } catch (Exception e) {
            logger.error("Failed to click job at index {}: {}", index, e.getMessage());
        }
    }

    public String getJobTitleByIndex(int index) {
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            if (index < jobs.size()) {
                WebElement job = jobs.get(index);
                return job.findElement(jobTitle).getText();
            }
        } catch (Exception e) {
            logger.error("Failed to get job title at index {}: {}", index, e.getMessage());
        }
        return "";
    }

    public String getCompanyNameByIndex(int index) {
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            if (index < jobs.size()) {
                WebElement job = jobs.get(index);
                return job.findElement(companyName).getText();
            }
        } catch (Exception e) {
            logger.error("Failed to get company name at index {}: {}", index, e.getMessage());
        }
        return "";
    }

    public List<String> getJobTitles() {
        List<String> titles = new ArrayList<>();
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            for (WebElement job : jobs) {
                String title = job.findElement(jobTitle).getText();
                titles.add(title);
            }
            logger.info("Retrieved {} job titles", titles.size());
        } catch (Exception e) {
            logger.error("Failed to get job titles: {}", e.getMessage());
        }
        return titles;
    }

    public NaukriJobDetailsPage openJobDetails(int index) {
        clickJobByIndex(index);
        switchToNewWindow();
        return new NaukriJobDetailsPage(driver);
    }

    public void clickNextPage() {
        logger.info("Clicking next page button");
        try {
            if (isElementDisplayed(nextPageButton)) {
                scrollToElement(nextPageButton);
                click(nextPageButton);
                sleep(3000);
            }
        } catch (Exception e) {
            logger.warn("Could not navigate to next page: {}", e.getMessage());
        }
    }

    public boolean isNextPageAvailable() {
        return isElementDisplayed(nextPageButton);
    }

    public int getCurrentPageNumber() {
        try {
            if (isElementDisplayed(currentPage)) {
                return Integer.parseInt(getText(currentPage));
            }
        } catch (Exception e) {
            logger.debug("Could not get current page number");
        }
        return 1;
    }

    public void scrollToLoadMoreJobs() {
        logger.debug("Scrolling to load more jobs");
        for (int i = 0; i < 3; i++) {
            scrollToBottom();
            sleep(1000);
        }
    }

    public boolean hasApplyButton(int index) {
        try {
            List<WebElement> jobs = driver.findElements(jobCards);
            if (index < jobs.size()) {
                WebElement job = jobs.get(index);
                WebElement applyBtn = job.findElement(applyButton);
                return applyBtn.isDisplayed();
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }
}
