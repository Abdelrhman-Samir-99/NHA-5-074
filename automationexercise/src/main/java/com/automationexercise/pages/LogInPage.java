package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

public class LogInPage extends BasePage {

    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // links
    private final By signupLoginLinkCssAttr = By.cssSelector("[href='/login']");
    private final By logoutLinkCssAttr = By.cssSelector("[href='/logout']");
    private final By deleteAccountLinkCssAttr = By.cssSelector("[href='/delete_account']");

    // css
    private final By loginEmailInputCssAttr = By.cssSelector("[data-qa='login-email']");
    private final By loginPasswordInputCssAttr = By.cssSelector("[data-qa='login-password']");
    private final By loginButtonCssAttr = By.cssSelector("[data-qa='login-button']");
    private final By continueButtonCssAttr = By.cssSelector("[data-qa='continue-button']");
    private final By accountDeletedHeaderCssAttr = By.cssSelector("[data-qa='account-deleted']");

    // xpath
    private final By invalidLoginErrorMessage = By.xpath("//form[@action='/login']/p[text()='Your email or password is incorrect!']");
    private final By loggedInAsUsernameText = By.xpath("//a[contains(., 'Logged in as')]");

    public LogInPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }

    public boolean isOnLoginPage() {
        try {
            return shortWait.until(ExpectedConditions.urlContains("/login"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    private WebElement waitForVisible(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        } catch (Exception ignored) {
        }
        return wait.until(ExpectedConditions.visibilityOf(el));
    }

    private void safeClick(By locator) {
        WebElement el = waitForVisible(locator);
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    public void openLoginPage() {
        checkLinkBroken(signupLoginLinkCssAttr);
        safeClick(signupLoginLinkCssAttr);
    }

    public void enterLoginEmail(String email) {
        WebElement input = waitForVisible(loginEmailInputCssAttr);
        input.clear();
        if (email != null && !email.isEmpty()) {
            input.sendKeys(email);
        }
    }

    public void enterLoginPassword(String password) {
        WebElement input = waitForVisible(loginPasswordInputCssAttr);
        input.clear();
        if (password != null && !password.isEmpty()) {
            input.sendKeys(password);
        }
    }

    public String getPasswordInputType() {
        return waitForVisible(loginPasswordInputCssAttr).getDomAttribute("type");
    }

    public void submitLoginWithEnter() {
        waitForVisible(loginPasswordInputCssAttr).sendKeys(Keys.ENTER);
    }

    public void login(String email, String password) {
        enterLoginEmail(email);
        enterLoginPassword(password);
        safeClick(loginButtonCssAttr);
    }

    public String getInvalidLoginErrorMessage() {
        return waitForVisible(invalidLoginErrorMessage).getText().trim();
    }

    public boolean isLoggedInAsVisible(String username) {
        try {
            return shortWait.until(ExpectedConditions.textToBePresentInElementLocated(loggedInAsUsernameText, username));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isLogoutAndDeleteVisible() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(logoutLinkCssAttr)).isDisplayed()
                    && shortWait.until(ExpectedConditions.visibilityOfElementLocated(deleteAccountLinkCssAttr)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isSignupLoginLinkVisible() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(signupLoginLinkCssAttr)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void logout() {
        checkLinkBroken(logoutLinkCssAttr);
        safeClick(logoutLinkCssAttr);
    }

    public void clickDeleteAccount() {
        checkLinkBroken(deleteAccountLinkCssAttr);
        safeClick(deleteAccountLinkCssAttr);
    }

    public boolean isAccountDeletedVisible() {
        return waitForVisible(accountDeletedHeaderCssAttr).isDisplayed();
    }

    public void clickContinueAfterDelete() {
        checkLinkBroken(continueButtonCssAttr);
        safeClick(continueButtonCssAttr);
    }

    public void checkLinkBroken(By element) {
        String href = wait.until(ExpectedConditions.presenceOfElementLocated(element)).getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Element has no href to verify: " + element);
        }
        if (href.startsWith("/")) {
            href = "https://www.automationexercise.com" + href;
        }
        Response response;
        try {
            URL url = new URI(href).toURL();
            response = RestAssured.given().get(url);
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify link for locator: " + element, e);
        }
        if (response.getStatusCode() >= 400) {
            throw new IllegalStateException(
                    "Broken link for locator " + element + ": HTTP " + response.getStatusCode()
            );
        }
    }
}