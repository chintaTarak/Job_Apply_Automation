package org.example.pages.naukri;

import org.example.base.BasePage;
import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class NaukriLoginPage extends BasePage {

    // Locators
    private final By emailInput = By.id("usernameField");
    private final By passwordInput = By.id("passwordField");
    private final By loginButton = By.xpath("//button[@type='submit' and contains(text(), 'Login')]");
    private final By errorMessage = By.xpath("//div[contains(@class, 'error')]");
    private final By profileDropdown = By.xpath("//div[@class='nI-gNb-drawer__icon']");
    private final By loginLink = By.xpath("//a[@title='Naukri Login']");

    public NaukriLoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToNaukri() {
        logger.info("Navigating to Naukri login page");
        navigateToUrl(ConfigReader.getNaukriUrl());
        sleep(2000);
    }

    public void clickLoginLink() {
        logger.info("Clicking login link");
        try {
            if (isElementDisplayed(loginLink)) {
                click(loginLink);
                sleep(2000);
            }
        } catch (Exception e) {
            logger.warn("Login link not found, may already be on login page");
        }
    }

    public void enterEmail(String email) {
        logger.info("Entering email: {}", email);
        sendKeys(emailInput, email);
    }

    public void enterPassword(String password) {
        logger.info("Entering password");
        sendKeys(passwordInput, password);
    }

    public void clickLogin() {
        logger.info("Clicking Login button");
        click(loginButton);
        sleep(4000); // Wait for login to process
    }

    public NaukriJobSearchPage login(String email, String password) {
        logger.info("Performing Naukri login check");
        navigateToNaukri();
        
        // Check if already logged in to avoid redundant login attempts
        if (isAlreadyLoggedIn()) {
            logger.info("✓ Already logged in to Naukri");
            return new NaukriJobSearchPage(driver);
        }

        logger.info("Not logged in. Proceeding with credentials...");
        enterEmail(email);
        enterPassword(password);
        clickLogin();

        // Wait for any redirects or popups
        sleep(5000);

        // Handle any popups or notifications
        handlePostLoginPopups();

        return new NaukriJobSearchPage(driver);
    }

    private boolean isAlreadyLoggedIn() {
        try {
            // Check for profile icons or absence of login fields
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/mnj/dashboard") || currentUrl.contains("/niche-jobs") || currentUrl.contains("/nI-gNb-drawer__icon")) {
                return true;
            }
            return isElementPresent(profileDropdown) || 
                   isElementPresent(By.xpath("//div[@class='nI-gNb-drawer__icon']")) ||
                   !isElementPresent(emailInput);
        } catch (Exception e) {
            return false;
        }
    }

    public NaukriJobSearchPage loginWithConfigCredentials() {
        logger.info("Logging in with credentials from config");
        return login(ConfigReader.getNaukriEmail(), ConfigReader.getNaukriPassword());
    }

    private void handlePostLoginPopups() {
        try {
            // Close any popups that might appear after login
            By closePopup = By.xpath("//div[contains(@class, 'crossIcon')]");
            if (isElementDisplayed(closePopup)) {
                click(closePopup);
                sleep(1000);
            }
        } catch (Exception e) {
            logger.debug("No popups to close");
        }
    }

    public boolean isLoginSuccessful() {
        try {
            return waitForElementToBeVisible(profileDropdown) != null;
        } catch (Exception e) {
            logger.error("Login verification failed: {}", e.getMessage());
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        return isElementDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        if (isErrorDisplayed()) {
            return getText(errorMessage);
        }
        return "";
    }
}
