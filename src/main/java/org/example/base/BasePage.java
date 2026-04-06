package org.example.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected static final Logger logger = LogManager.getLogger(BasePage.class);

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // Wait Methods
    protected WebElement waitForElementToBeVisible(By locator) {
        logger.debug("Waiting for element to be visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForElementToBeClickable(By locator) {
        logger.debug("Waiting for element to be clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForElementToBeInvisible(By locator) {
        logger.debug("Waiting for element to be invisible: {}", locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected List<WebElement> waitForElementsToBeVisible(By locator) {
        logger.debug("Waiting for elements to be visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // Click Methods
    protected void click(By locator) {
        logger.info("Clicking on element: {}", locator);
        waitForElementToBeClickable(locator).click();
    }

    protected void clickWithJS(By locator) {
        logger.info("Clicking with JavaScript on element: {}", locator);
        WebElement element = waitForElementToBeVisible(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", element);
    }

    // Input Methods
    protected void sendKeys(By locator, String text) {
        logger.info("Entering text '{}' in element: {}", text, locator);
        WebElement element = waitForElementToBeVisible(locator);
        
        try {
            // Click to ensure focus
            element.click();
            
            // Clear the field using multiple methods for robustness
            element.clear();
            if (!element.getAttribute("value").isEmpty()) {
                element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
                element.sendKeys(Keys.chord(Keys.COMMAND, "a"), Keys.BACK_SPACE);
            }
            
            // Enter text
            element.sendKeys(text);
            
            // Verify if text was entered (some apps need a small delay or retry)
            if (element.getAttribute("value").isEmpty() && !text.isEmpty()) {
                logger.warn("Text was not entered, retrying with JavaScript...");
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].value = arguments[1];", element, text);
                js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", element);
                js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", element);
            }
        } catch (Exception e) {
            logger.error("Error entering text in {}: {}", locator, e.getMessage());
            // Fallback to simple sendKeys
            element.sendKeys(text);
        }
    }

    protected void sendKeysSlowly(By locator, String text, int delayMillis) {
        logger.info("Entering text slowly '{}' in element: {}", text, locator);
        WebElement element = waitForElementToBeVisible(locator);
        element.clear();
        for (char c : text.toCharArray()) {
            element.sendKeys(String.valueOf(c));
            sleep(delayMillis);
        }
    }

    // Get Methods
    protected String getText(By locator) {
        logger.debug("Getting text from element: {}", locator);
        return waitForElementToBeVisible(locator).getText();
    }

    protected String getAttribute(By locator, String attribute) {
        logger.debug("Getting attribute '{}' from element: {}", attribute, locator);
        return waitForElementToBeVisible(locator).getAttribute(attribute);
    }

    protected boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // Dropdown Methods
    protected void selectByVisibleText(By locator, String text) {
        logger.info("Selecting '{}' from dropdown: {}", text, locator);
        Select select = new Select(waitForElementToBeVisible(locator));
        select.selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        logger.info("Selecting value '{}' from dropdown: {}", value, locator);
        Select select = new Select(waitForElementToBeVisible(locator));
        select.selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        logger.info("Selecting index '{}' from dropdown: {}", index, locator);
        Select select = new Select(waitForElementToBeVisible(locator));
        select.selectByIndex(index);
    }

    // Scroll Methods
    protected void scrollToElement(By locator) {
        logger.debug("Scrolling to element: {}", locator);
        WebElement element = waitForElementToBeVisible(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void scrollToBottom() {
        logger.debug("Scrolling to bottom of page");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
    }

    // Wait/Sleep Methods
    protected void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Sleep interrupted: {}", e.getMessage());
        }
    }

    // Screenshot Methods
    protected void takeScreenshot(String fileName) {
        try {
            String screenshotDir = ConfigReader.getScreenshotPath();
            Files.createDirectories(Paths.get(screenshotDir));

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String screenshotPath = screenshotDir + fileName + "_" + timestamp + ".png";

            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File srcFile = screenshot.getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), Paths.get(screenshotPath));

            logger.info("Screenshot saved: {}", screenshotPath);
        } catch (IOException e) {
            logger.error("Failed to take screenshot: {}", e.getMessage());
        }
    }

    // Navigation Methods
    protected void navigateToUrl(String url) {
        logger.info("Navigating to URL: {}", url);
        driver.get(url);
    }

    protected void refreshPage() {
        logger.info("Refreshing page");
        driver.navigate().refresh();
    }

    // Window/Tab Methods
    protected void switchToNewWindow() {
        logger.debug("Switching to new window");
        String currentWindow = driver.getWindowHandle();
        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(currentWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
    }

    protected void closeCurrentTab() {
        logger.debug("Closing current tab");
        driver.close();
    }

    // Alert Methods
    protected void acceptAlert() {
        logger.info("Accepting alert");
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
    }

    protected void dismissAlert() {
        logger.info("Dismissing alert");
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().dismiss();
    }

    protected String getAlertText() {
        logger.debug("Getting alert text");
        wait.until(ExpectedConditions.alertIsPresent());
        return driver.switchTo().alert().getText();
    }
}
