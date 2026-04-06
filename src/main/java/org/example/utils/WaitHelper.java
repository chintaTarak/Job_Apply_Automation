package org.example.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.config.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class WaitHelper {
    private static final Logger logger = LogManager.getLogger(WaitHelper.class);
    private WebDriver driver;
    private WebDriverWait wait;

    public WaitHelper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
    }

    public WebElement waitForElementPresent(By locator) {
        logger.debug("Waiting for element present: {}", locator);
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement waitForElementVisible(By locator) {
        logger.debug("Waiting for element visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForElementClickable(By locator) {
        logger.debug("Waiting for element clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForElementInvisible(By locator) {
        logger.debug("Waiting for element invisible: {}", locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public List<WebElement> waitForElementsVisible(By locator) {
        logger.debug("Waiting for elements visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public boolean waitForTextToBePresentInElement(By locator, String text) {
        logger.debug("Waiting for text '{}' in element: {}", text, locator);
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public boolean waitForUrlContains(String urlPart) {
        logger.debug("Waiting for URL to contain: {}", urlPart);
        return wait.until(ExpectedConditions.urlContains(urlPart));
    }

    public boolean waitForUrlToBe(String url) {
        logger.debug("Waiting for URL to be: {}", url);
        return wait.until(ExpectedConditions.urlToBe(url));
    }

    public Alert waitForAlertPresent() {
        logger.debug("Waiting for alert to be present");
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    public boolean waitForAttributeContains(By locator, String attribute, String value) {
        logger.debug("Waiting for attribute '{}' to contain '{}' in element: {}", attribute, value, locator);
        return wait.until(ExpectedConditions.attributeContains(locator, attribute, value));
    }

    public boolean waitForAttributeToBe(By locator, String attribute, String value) {
        logger.debug("Waiting for attribute '{}' to be '{}' in element: {}", attribute, value, locator);
        return wait.until(ExpectedConditions.attributeToBe(locator, attribute, value));
    }

    public WebElement waitForElementToBeSelected(By locator) {
        logger.debug("Waiting for element to be selected: {}", locator);
        wait.until(ExpectedConditions.elementToBeSelected(locator));
        return driver.findElement(locator);
    }

    public boolean waitForElementSelectionStateToBe(By locator, boolean selected) {
        logger.debug("Waiting for element selection state to be '{}': {}", selected, locator);
        return wait.until(ExpectedConditions.elementSelectionStateToBe(locator, selected));
    }

    public WebDriver waitForFrameAndSwitchToIt(By locator) {
        logger.debug("Waiting for frame and switching to it: {}", locator);
        return wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }

    public WebDriver waitForFrameAndSwitchToIt(int frameIndex) {
        logger.debug("Waiting for frame and switching to it by index: {}", frameIndex);
        return wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameIndex));
    }

    public boolean waitForNumberOfWindowsToBe(int numberOfWindows) {
        logger.debug("Waiting for number of windows to be: {}", numberOfWindows);
        return wait.until(ExpectedConditions.numberOfWindowsToBe(numberOfWindows));
    }

    // Fluent Wait
    public WebElement fluentWait(By locator, int timeoutSeconds, int pollingMillis) {
        logger.debug("Using fluent wait for element: {}", locator);
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(pollingMillis))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);

        return fluentWait.until(new Function<WebDriver, WebElement>() {
            public WebElement apply(WebDriver driver) {
                return driver.findElement(locator);
            }
        });
    }

    // Custom Wait
    public void waitForPageLoad() {
        logger.debug("Waiting for page to load");
        ExpectedCondition<Boolean> pageLoadCondition = driver ->
                ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete");
        wait.until(pageLoadCondition);
    }

    public void waitForAjaxToComplete() {
        logger.debug("Waiting for AJAX to complete");
        ExpectedCondition<Boolean> ajaxComplete = driver ->
                (Boolean) ((JavascriptExecutor) driver).executeScript("return jQuery.active == 0");
        wait.until(ajaxComplete);
    }

    public void hardWait(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Hard wait interrupted: {}", e.getMessage());
        }
    }
}
