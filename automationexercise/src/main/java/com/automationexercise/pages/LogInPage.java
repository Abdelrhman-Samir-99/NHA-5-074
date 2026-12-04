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

public class LogInPage extends BasePage {

    private static final String LOGIN_PAGE_URL = "https://automationexercise.com/login";
    private final WebDriverWait wait;

    // links

    //signup
    private final By signupLoginLinkCssAttr = By.cssSelector("[href='/login']");

    //logout
    private final By logoutLinkCssAttr = By.cssSelector("[href='/logout']");

    //delete
    private final By deleteAccountLinkCssAttr = By.cssSelector("[href='/delete_account']");

    //css

    //login email
    private final By loginEmailInputCssAttr = By.cssSelector("[data-qa='login-email']");
    private final By loginEmailInputCssNameAttr = By.cssSelector("input[name='email']");

    //login password
    private final By loginPasswordInputCssAttr = By.cssSelector("[data-qa='login-password']");
    private final By loginPasswordInputCssNameAttr = By.cssSelector("input[name='password']");

    //login button
    private final By loginButtonCssAttr = By.cssSelector("[data-qa='login-button']");
    private final By loginButtonCssTagAttr = By.cssSelector("button[data-qa='login-button']");

    //continue button
    private final By continueButtonCssAttr = By.cssSelector("[data-qa='continue-button']");
    private final By continueButtonCssTagAttr = By.cssSelector("a[data-qa='continue-button']");

    //delete header
    private final By accountDeletedHeaderCssAttr = By.cssSelector("[data-qa='account-deleted']");
    private final By accountDeletedHeaderCssTagAttr = By.cssSelector("h2[data-qa='account-deleted']");

    //xpath
    private final By loginToYourAccountHeader = By.xpath("//div[@class='login-form']/h2[text()='Login to your account']");
    private final By invalidLoginErrorMessage = By.xpath("//form[@action='/login']/p[text()='Your email or password is incorrect!']");
    private final By loggedInAsUsernameText = By.xpath("//a[contains(., 'Logged in as')]");

    public LogInPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isOnLoginPage() {
        return wait.until(ExpectedConditions.urlContains("/login"))
                && driver.getCurrentUrl().startsWith(LOGIN_PAGE_URL);
    }

    private WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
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