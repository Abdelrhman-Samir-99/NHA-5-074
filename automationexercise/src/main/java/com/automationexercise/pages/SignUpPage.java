package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

public class SignUpPage extends BasePage {

    private static final String SIGNUP_PAGE_URL = "https://automationexercise.com/signup";
    private final WebDriverWait wait;

    // links

    //signup
    private final By signupLoginLinkCssAttr = By.cssSelector("[href='/login']");

    //continue button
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

    //css

    //signup name
    private final By signupNameInputCssAttr = By.cssSelector("[data-qa='signup-name']");
    private final By signupNameInputCssNameAttr = By.cssSelector("input[name='name']");

    //signup email
    private final By signupEmailInputCssAttr = By.cssSelector("[data-qa='signup-email']");
    private final By signupEmailInputCssNameAttr = By.cssSelector("input[name='email']");

    //signup button
    private final By signupButtonCssAttr = By.cssSelector("[data-qa='signup-button']");

    //create account button
    private final By createAccountButtonCssAttr = By.cssSelector("[data-qa='create-account']");

    //account created
    private final By accountCreatedHeaderCssAttr = By.cssSelector("[data-qa='account-created']");

    //xpath
    private final By newUserSignupHeader = By.xpath("//div[@class='signup-form']/h2[text()='New User Signup!']");
    private final By emailAlreadyExistError = By.xpath("//form[@action='/signup']/p[text()='Email Address already exist!']");
    private final By enterAccountInfoHeader = By.xpath("//div[@class='login-form']/h2/b[text()='Enter Account Information']");
    private final By loggedInAsUsernameText = By.xpath("//a[contains(., 'Logged in as')]");

    public SignUpPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isOnSignUpPage() {
        return wait.until(ExpectedConditions.urlContains("/signup"))
                && driver.getCurrentUrl().startsWith(SIGNUP_PAGE_URL);
    }

    private WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void openSignupLoginPage() {
        checkLinkBroken(signupLoginLinkCssAttr);
        waitForVisible(signupLoginLinkCssAttr).click();
    }

    public void startSignup(String name, String email) {
        WebElement nameField = waitForVisible(signupNameInputCssAttr);
        nameField.clear();
        nameField.sendKeys(name);

        WebElement emailField = waitForVisible(signupEmailInputCssAttr);
        emailField.clear();
        emailField.sendKeys(email);

        waitForVisible(signupButtonCssAttr).click();
    }

    public String getEmailAlreadyExistError() {
        return waitForVisible(emailAlreadyExistError).getText().trim();
    }

    public boolean isEnterAccountInfoHeaderVisible() {
        return waitForVisible(enterAccountInfoHeader).isDisplayed();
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
        passField.sendKeys(password);
    }

    public void fillAccountInformation(boolean isMr, String password, String day, String month, String year) {
        if (isMr) {
            waitForVisible(titleMrRadio).click();
        } else {
            waitForVisible(titleMrsRadio).click();
        }
        fillPasswordOnly(password);
        new org.openqa.selenium.support.ui.Select(waitForVisible(daysDropdown)).selectByVisibleText(day);
        new org.openqa.selenium.support.ui.Select(waitForVisible(monthsDropdown)).selectByVisibleText(month);
        new org.openqa.selenium.support.ui.Select(waitForVisible(yearsDropdown)).selectByVisibleText(year);
    }

    public void setNewsletterAndOffers(boolean newsletter, boolean offers) {
        WebElement newsBox = waitForVisible(newsletterCheckbox);
        if (newsBox.isSelected() != newsletter) {
            newsBox.click();
        }
        WebElement offersBox = waitForVisible(specialOffersCheckbox);
        if (offersBox.isSelected() != offers) {
            offersBox.click();
        }
    }

    public boolean areNewsletterAndOffersChecked(boolean expectedNewsletter, boolean expectedOffers) {
        return waitForVisible(newsletterCheckbox).isSelected() == expectedNewsletter
                && waitForVisible(specialOffersCheckbox).isSelected() == expectedOffers;
    }

    public void toggleNewsletterTwiceAndLeaveChecked() {
        WebElement newsBox = waitForVisible(newsletterCheckbox);
        newsBox.click();
        newsBox.click();
        if (!newsBox.isSelected()) {
            newsBox.click();
        }
    }

    public void fillAddressInformation(
            String firstName, String lastName, String company, String address1, String address2,
            String country, String state, String city, String zipcode, String mobileNumber
    ) {
        waitForVisible(firstNameInput).clear();
        waitForVisible(firstNameInput).sendKeys(firstName);

        waitForVisible(lastNameInput).clear();
        waitForVisible(lastNameInput).sendKeys(lastName);

        waitForVisible(companyInput).clear();
        waitForVisible(companyInput).sendKeys(company);

        waitForVisible(address1Input).clear();
        waitForVisible(address1Input).sendKeys(address1);

        waitForVisible(address2Input).clear();
        waitForVisible(address2Input).sendKeys(address2);

        new org.openqa.selenium.support.ui.Select(waitForVisible(countryDropdown)).selectByVisibleText(country);

        waitForVisible(stateInput).clear();
        waitForVisible(stateInput).sendKeys(state);

        waitForVisible(cityInput).clear();
        waitForVisible(cityInput).sendKeys(city);

        waitForVisible(zipcodeInput).clear();
        waitForVisible(zipcodeInput).sendKeys(zipcode);

        waitForVisible(mobileNumberInput).clear();
        waitForVisible(mobileNumberInput).sendKeys(mobileNumber);
    }

    public void clickCreateAccount() {
        waitForVisible(createAccountButtonCssAttr).click();
    }

    public boolean isAccountCreatedVisible() {
        return waitForVisible(accountCreatedHeaderCssAttr).isDisplayed();
    }

    public void clickContinue() {
        checkLinkBroken(continueButtonCssAttr);
        waitForVisible(continueButtonCssAttr).click();
    }

    public boolean isLoggedInAsVisible(String username) {
        try {
            return waitForVisible(loggedInAsUsernameText).getText().contains(username);
        } catch (Exception e) {
            return false;
        }
    }

    public void checkLinkBroken(By element) {
        String href = wait.until(ExpectedConditions.presenceOfElementLocated(element)).getDomAttribute("href");
        if (href != null && href.startsWith("/")) {
            href = "https://automationexercise.com" + href;
        }
        try {
            URL url = new URI(href).toURL();
            Response response = RestAssured.given().get(url);
            System.out.println("Link response: " + response.getStatusLine());
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify link for locator: " + element, e);
        }
    }
}