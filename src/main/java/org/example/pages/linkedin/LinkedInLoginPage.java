package org.example.pages.linkedin;

import org.example.base.BasePage;
import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LinkedInLoginPage extends BasePage {

    // Locators
    private final By emailInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By signInButton = By.xpath("//button[@type='submit']");
    private final By errorMessage = By.id("error-for-username");
    private final By feedPage = By.xpath("//a[@href='https://www.linkedin.com/feed/']");

    public LinkedInLoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToLinkedIn() {
        logger.info("Navigating to LinkedIn login page");
        navigateToUrl(ConfigReader.getLinkedInUrl());
        sleep(2000); // Wait for page to load
    }

    public void enterEmail(String email) {
        logger.info("Entering email: {}", email);
        sendKeys(emailInput, email);
    }

    public void enterPassword(String password) {
        logger.info("Entering password");
        sendKeys(passwordInput, password);
    }

    public void clickSignIn() {
        logger.info("Clicking Sign In button");
        click(signInButton);
        sleep(3000); // Wait for login to process
    }

    public LinkedInJobSearchPage login(String email, String password) {
        logger.info("Performing LinkedIn login check");
        navigateToLinkedIn();
        
        // Check if already logged in to avoid redundant login attempts
        if (isAlreadyLoggedIn()) {
            logger.info("✓ Already logged in to LinkedIn");
            return new LinkedInJobSearchPage(driver);
        }

        logger.info("Not logged in. Proceeding with credentials...");
        enterEmail(email);
        enterPassword(password);
        clickSignIn();

        // Handle any security checks or verification if needed
        sleep(5000); // Wait for any security prompts

        return new LinkedInJobSearchPage(driver);
    }

    private boolean isAlreadyLoggedIn() {
        try {
            // Check if we are already on a page that is only accessible when logged in
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/feed") || currentUrl.contains("/jobs") || currentUrl.contains("/messaging")) {
                return true;
            }
            // Check for presence of common elements after login
            return isElementPresent(feedPage) || 
                   isElementPresent(By.xpath("//div[contains(@class, 'global-nav__me-content')]")) ||
                   isElementPresent(By.xpath("//button[contains(@class, 'global-nav__primary-link')]"));
        } catch (Exception e) {
            return false;
        }
    }

    public LinkedInJobSearchPage loginWithConfigCredentials() {
        logger.info("Logging in with credentials from config");
        return login(ConfigReader.getLinkedInEmail(), ConfigReader.getLinkedInPassword());
    }

    public boolean isLoginSuccessful() {
        try {
            return waitForElementToBeVisible(feedPage) != null;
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
