package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

public class LogInPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;
    private static final int LINK_CHECK_ATTEMPTS = 3;
    private static final int LINK_CHECK_TIMEOUT_MILLIS = 5000;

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
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isOnLoginPage() {
        try {
            return shortWait.until(ExpectedConditions.urlContains("/login"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    private WebElement waitForVisible(By locator) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
                } catch (Exception ignored) {
                }
                return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (StaleElementReferenceException e) {
                if (attempt == 1) {
                    throw e;
                }
            } catch (TimeoutException e) {
                if (attempt == 0 && isServiceUnavailablePage()) {
                    driver.navigate().refresh();
                    continue;
                }
                throw e;
            }
        }
        throw new TimeoutException("Timed out waiting for " + locator + " at URL " + driver.getCurrentUrl());
    }

    private boolean isServiceUnavailablePage() {
        String pageSource = driver.getPageSource().toLowerCase();
        return pageSource.contains("503 service unavailable")
                || pageSource.contains("service temporarily unavailable");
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
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + "/login");
            try {
                waitForVisible(loginEmailInputCssAttr);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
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
        return wait.until(currentDriver -> {
            try {
                WebElement error = currentDriver.findElement(invalidLoginErrorMessage);
                return error.isDisplayed() ? error.getText().trim() : null;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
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
        waitForVisible(loggedInAsUsernameText);
        waitForVisible(logoutLinkCssAttr);
        checkLinkBroken(logoutLinkCssAttr);
        safeClick(logoutLinkCssAttr);

        if (driver.getCurrentUrl().contains("#google_vignette")) {
            driver.navigate().to(SITE_ORIGIN + "/logout");
        } else {
            try {
                shortWait.until(ExpectedConditions.urlContains("/login"));
            } catch (TimeoutException e) {
                if (!driver.getCurrentUrl().contains("#google_vignette")) {
                    throw e;
                }
                driver.navigate().to(SITE_ORIGIN + "/logout");
            }
        }

        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(signupLoginLinkCssAttr));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loggedInAsUsernameText));
    }

    public void clickDeleteAccount() {
        waitForVisible(loggedInAsUsernameText);
        WebElement deleteLink = waitForVisible(deleteAccountLinkCssAttr);
        checkLinkBroken(deleteAccountLinkCssAttr);
        String href = deleteLink.getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Delete account link has no href");
        }
        driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
    }

    public boolean isAccountDeletedVisible() {
        try {
            return waitForVisible(accountDeletedHeaderCssAttr).isDisplayed();
        } catch (TimeoutException e) {
            String pageText;
            try {
                pageText = driver.findElement(By.tagName("body")).getText();
            } catch (Exception ignored) {
                pageText = "";
            }
            if (pageText.length() > 300) {
                pageText = pageText.substring(0, 300);
            }
            throw new TimeoutException(
                    "Timed out waiting for account deletion confirmation (URL: " + driver.getCurrentUrl()
                            + ", title: " + driver.getTitle() + ", page text: '" + pageText + "')",
                    e
            );
        }
    }

    public void clickContinueAfterDelete() {
        WebElement continueLink = waitForVisible(continueButtonCssAttr);
        String href = continueLink.getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Continue link has no href");
        }
        driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
    }

    public void checkLinkBroken(By element) {
        String href = waitForVisible(element).getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Element has no href to verify: " + element);
        }
        if (href.startsWith("/")) {
            href = "https://www.automationexercise.com" + href;
        }
        if (href.endsWith("/logout") || href.endsWith("/delete_account")) {
            return;
        }
        int statusCode;
        try {
            URL url = new URI(href).toURL();
            statusCode = getHttpStatus(url);
            if (statusCode == HttpURLConnection.HTTP_UNAVAILABLE) {
                statusCode = waitForLinkRecovery(url, element);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify link for locator: " + element, e);
        }
        if (statusCode == HttpURLConnection.HTTP_NOT_FOUND || statusCode == HttpURLConnection.HTTP_GONE) {
            throw new IllegalStateException(
                    "Broken link for locator " + element + ": HTTP " + statusCode
            );
        }
    }

    private int getHttpStatus(URL url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setConnectTimeout(LINK_CHECK_TIMEOUT_MILLIS);
            connection.setReadTimeout(LINK_CHECK_TIMEOUT_MILLIS);
            connection.setRequestMethod("GET");
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }

    private int waitForLinkRecovery(URL url, By element) throws IOException {
        int[] statusCode = {HttpURLConnection.HTTP_UNAVAILABLE};
        IOException[] lastFailure = {null};
        try {
            new WebDriverWait(driver, Duration.ofMillis(500L * LINK_CHECK_ATTEMPTS))
                    .pollingEvery(Duration.ofMillis(500))
                    .until(currentDriver -> {
                        try {
                            statusCode[0] = getHttpStatus(url);
                            lastFailure[0] = null;
                            return statusCode[0] != HttpURLConnection.HTTP_UNAVAILABLE;
                        } catch (IOException e) {
                            lastFailure[0] = e;
                            return false;
                        }
                    });
            return statusCode[0];
        } catch (TimeoutException e) {
            throw new IOException(
                    "Link remained unavailable after retries for locator " + element
                            + " (HTTP " + statusCode[0] + ")",
                    lastFailure[0] == null ? e : lastFailure[0]
            );
        }
    }
}