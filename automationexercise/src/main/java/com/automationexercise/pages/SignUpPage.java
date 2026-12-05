package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

public class SignUpPage extends BasePage
{
    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;
    private static final int LINK_CHECK_ATTEMPTS = 3;
    private static final int LINK_CHECK_TIMEOUT_MILLIS = 5000;

    public SignUpPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }
    // links
    private final By signupLoginLinkCssAttr = By.cssSelector("[href='/login']");
    private final By continueButtonCssAttr = By.cssSelector("[data-qa='continue-button']");

    // id
    private final By titleMrRadio = By.id("id_gender1");
    private final By titleMrsRadio = By.id("id_gender2");
    private final By accountNameInput = By.id("name");
    private final By accountEmailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By daysDropdown = By.id("days");
    private final By monthsDropdown = By.id("months");
    private final By yearsDropdown = By.id("years");
    private final By newsletterCheckbox = By.id("newsletter");
    private final By specialOffersCheckbox = By.id("optin");
    private final By firstNameInput = By.id("first_name");
    private final By lastNameInput = By.id("last_name");
    private final By companyInput = By.id("company");
    private final By address1Input = By.id("address1");
    private final By address2Input = By.id("address2");
    private final By countryDropdown = By.id("country");
    private final By stateInput = By.id("state");
    private final By cityInput = By.id("city");
    private final By zipcodeInput = By.id("zipcode");
    private final By mobileNumberInput = By.id("mobile_number");

    // css
    private final By signupNameInputCssAttr = By.cssSelector("[data-qa='signup-name']");
    private final By signupEmailInputCssAttr = By.cssSelector("[data-qa='signup-email']");
    private final By signupButtonCssAttr = By.cssSelector("[data-qa='signup-button']");
    private final By createAccountButtonCssAttr = By.cssSelector("[data-qa='create-account']");
    private final By accountCreatedHeaderCssAttr = By.cssSelector("[data-qa='account-created']");

    // xpath
    private final By emailAlreadyExistError = By.xpath("//form[@action='/signup']/p[normalize-space(.)='Email Address already exist!']");
    private final By enterAccountInfoHeader = By.xpath("//div[@class='login-form']/h2/b[text()='Enter Account Information']");
    private final By loggedInAsUsernameText = By.xpath("//a[contains(., 'Logged in as')]");

    public boolean isOnSignUpPage() {
        try {
            return shortWait.until(ExpectedConditions.urlContains("/signup"));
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
            } catch (TimeoutException ex) {
                if (attempt == 0 && isServiceUnavailablePage()) {
                    driver.navigate().refresh();
                    continue;
                }
                String dupError = getEmailAlreadyExistError();
                String url = driver.getCurrentUrl();
                if (!dupError.isEmpty()) {
                    throw new TimeoutException("Timed out waiting for " + locator + " (URL: " + url + ", Signup notice: '" + dupError + "')", ex);
                }
                throw new TimeoutException("Timed out waiting for " + locator + " (URL: " + url + ")", ex);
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

    public void checkLinkBroken(By element) {
        String href = waitForVisible(element).getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Element has no href to verify: " + element);
        }
        if (href.startsWith("/")) {
            href = "https://www.automationexercise.com" + href;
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

    public void openSignupLoginPage() {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + "/login");
            try {
                waitForVisible(signupNameInputCssAttr);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public void startSignup(String name, String email) {
        WebElement nameField = waitForVisible(signupNameInputCssAttr);
        nameField.clear();
        if (name != null && !name.isEmpty()) {
            nameField.sendKeys(name);
        }

        WebElement emailField = waitForVisible(signupEmailInputCssAttr);
        emailField.clear();
        if (email != null && !email.isEmpty()) {
            emailField.sendKeys(email);
        }

        safeClick(signupButtonCssAttr);
    }

    public String getEmailAlreadyExistError() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(emailAlreadyExistError)).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isEnterAccountInfoHeaderVisible() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(enterAccountInfoHeader)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getPrefilledAccountName() {
        return waitForVisible(accountNameInput).getDomProperty("value");
    }

    public String getPrefilledAccountEmail() {
        return waitForVisible(accountEmailInput).getDomProperty("value");
    }

    public void fillPasswordOnly(String password) {
        WebElement passField = waitForVisible(passwordInput);
        passField.clear();
        if (password != null && !password.isEmpty()) {
            passField.sendKeys(password);
        }
    }

    public void fillAccountInformation(boolean isMr, String password, String day, String month, String year) {
        if (isMr) {
            safeClick(titleMrRadio);
        } else {
            safeClick(titleMrsRadio);
        }
        fillPasswordOnly(password);
        if (day != null && !day.isEmpty()) {
            new Select(waitForVisible(daysDropdown)).selectByVisibleText(day);
        }
        if (month != null && !month.isEmpty()) {
            new Select(waitForVisible(monthsDropdown)).selectByVisibleText(month);
        }
        if (year != null && !year.isEmpty()) {
            new Select(waitForVisible(yearsDropdown)).selectByVisibleText(year);
        }
    }

    public void setNewsletterAndOffers(boolean newsletter, boolean offers) {
        WebElement newsBox = waitForVisible(newsletterCheckbox);
        if (newsBox.isSelected() != newsletter) {
            safeClick(newsletterCheckbox);
        }
        WebElement offersBox = waitForVisible(specialOffersCheckbox);
        if (offersBox.isSelected() != offers) {
            safeClick(specialOffersCheckbox);
        }
    }

    public boolean areNewsletterAndOffersChecked(boolean expectedNewsletter, boolean expectedOffers) {
        return waitForVisible(newsletterCheckbox).isSelected() == expectedNewsletter
                && waitForVisible(specialOffersCheckbox).isSelected() == expectedOffers;
    }

    public void toggleNewsletterTwiceAndLeaveChecked() {
        safeClick(newsletterCheckbox);
        safeClick(newsletterCheckbox);
        if (!waitForVisible(newsletterCheckbox).isSelected()) {
            safeClick(newsletterCheckbox);
        }
    }

    public void fillAddressInformation(
            String firstName, String lastName, String company, String address1, String address2,
            String country, String state, String city, String zipcode, String mobileNumber
    ) {
        WebElement firstNameEl = waitForVisible(firstNameInput);
        firstNameEl.clear();
        firstNameEl.sendKeys(firstName);

        WebElement lastNameEl = waitForVisible(lastNameInput);
        lastNameEl.clear();
        lastNameEl.sendKeys(lastName);

        WebElement companyEl = waitForVisible(companyInput);
        companyEl.clear();
        companyEl.sendKeys(company);

        WebElement address1El = waitForVisible(address1Input);
        address1El.clear();
        address1El.sendKeys(address1);

        WebElement address2El = waitForVisible(address2Input);
        address2El.clear();
        address2El.sendKeys(address2);

        new Select(waitForVisible(countryDropdown)).selectByVisibleText(country);

        WebElement stateEl = waitForVisible(stateInput);
        stateEl.clear();
        stateEl.sendKeys(state);

        WebElement cityEl = waitForVisible(cityInput);
        cityEl.clear();
        cityEl.sendKeys(city);

        WebElement zipcodeEl = waitForVisible(zipcodeInput);
        zipcodeEl.clear();
        zipcodeEl.sendKeys(zipcode);

        WebElement mobileEl = waitForVisible(mobileNumberInput);
        mobileEl.clear();
        mobileEl.sendKeys(mobileNumber);
    }

    public void clickCreateAccount() {
        safeClick(createAccountButtonCssAttr);
    }

    public boolean isAccountCreatedVisible() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(accountCreatedHeaderCssAttr))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickContinue() {
        WebElement continueLink = waitForVisible(continueButtonCssAttr);
        String href = continueLink.getDomAttribute("href");
        if (href == null || href.isBlank()) {
            throw new IllegalStateException("Continue link has no href");
        }
        driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
    }

    public boolean isLoggedInAsVisible(String username) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.textToBePresentInElementLocated(loggedInAsUsernameText, username));
        } catch (TimeoutException e) {
            return false;
        }
    }
}