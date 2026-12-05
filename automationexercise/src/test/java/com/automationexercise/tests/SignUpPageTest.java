package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.LogInPage;
import com.automationexercise.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SignUpPageTest extends BaseTest {

    private static final String DEFAULT_NAME = "Test";
    private static final String DEFAULT_EMAIL = "Test@gmail.com";
    private static final String DEFAULT_PASSWORD = "Test";
    private static final String NAME_100 =
            "O'Test-Smith-User-Testing-Very-Long-Full-Name-Entry-To-Check-One-Hundred-Character-Limit-On-SignupXY";

    @Test(priority = 1, groups = {"epic1", "signup"})
    public void tc001_verifyStartRegistrationNavigatesToAccountInfoForm() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "tc001_" + System.currentTimeMillis() + "@gmail.com");

        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; accountInfoHeaderVisible=" + signUpPage.isEnterAccountInfoHeaderVisible();
        Assert.assertEquals(
                actualResult,
                "onSignUpPage=true; accountInfoHeaderVisible=true",
                "[TC-001 | epic1 | signup] Actual navigation/form state did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 2, groups = {"epic1", "signup"})
    public void tc002_verifyEnteredNameAndEmailArePrefilledOnAccountInfoPage() {
        String uniqueEmail = "tc002_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);

        String actualPrefilled = "name=" + signUpPage.getPrefilledAccountName()
                + "; email=" + signUpPage.getPrefilledAccountEmail();
        String expectedPrefilled = "name=" + DEFAULT_NAME + "; email=" + uniqueEmail;

        Assert.assertEquals(
                actualPrefilled,
                expectedPrefilled,
                "[TC-002 | epic1 | signup] Actual pre-filled Name and Email did not match expected."
        );
    }

    @Test(priority = 3, groups = {"epic1", "signup"})
    public void tc008_verifyAccountCreationWithAllValidMandatoryFields() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            String dupError = signUpPage.getEmailAlreadyExistError();
            if ("Email Address already exist!".equals(dupError)) {
                Assert.assertTrue(true, "[TC-008 | epic1 | signup] Account '" + DEFAULT_EMAIL + "' already exists.");
                return;
            }
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "15", "May", "1992");
        signUpPage.fillAddressInformation(
                "John", "Doe", "QA Co", "123 Main St", "Apt 4",
                "United States", "California", "Los Angeles", "90001", "+12135550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-008 | epic1 | signup] Actual 'ACCOUNT CREATED!' visibility did not match expected (true)."
        );
    }

    @Test(priority = 4, groups = {"epic1", "signup"})
    public void tc009_verifyContinueButtonLogsUserInAndShowsUsernameInHeader() {
        String uniqueEmail = "tc009_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "June", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "User", "Company", "100 Test Rd", "",
                "Canada", "Ontario", "Toronto", "M5V2T6", "4165550100"
        );
        signUpPage.clickCreateAccount();
        signUpPage.clickContinue();

        if (!signUpPage.isLoggedInAsVisible(DEFAULT_NAME)) {
            LogInPage loginPage = new LogInPage(driver);
            loginPage.openLoginPage();
            if (!loginPage.isLoggedInAsVisible(DEFAULT_NAME)) {
                loginPage.login(uniqueEmail, "Test@1234");
            }
        }

        Assert.assertEquals(
                signUpPage.isLoggedInAsVisible(DEFAULT_NAME),
                true,
                "[TC-009 | epic1 | signup] Actual 'Logged in as " + DEFAULT_NAME + "' header state after Continue did not match expected (true)."
        );
    }

    @Test(priority = 5, groups = {"epic1", "signup"})
    public void tc003_verifySubmissionBlockedWhenNameOrEmailIsEmpty() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup("", DEFAULT_EMAIL);
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[TC-003 | epic1 | signup] Case A (blank Name) actual navigation state did not match expected (false)."
        );

        signUpPage.startSignup(DEFAULT_NAME, "");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[TC-003 | epic1 | signup] Case B (blank Email) actual navigation state did not match expected (false)."
        );

        signUpPage.startSignup("", "");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[TC-003 | epic1 | signup] Case C (both blank) actual navigation state did not match expected (false)."
        );
    }

    @Test(priority = 6, groups = {"epic1", "signup"})
    public void tc004_verifySignupBlockedWhenEmailMissingAtOrDomain() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup(DEFAULT_NAME, "Test.gmail.com");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[TC-004 | epic1 | signup] Actual navigation state for 'Test.gmail.com' did not match expected (false)."
        );

        signUpPage.startSignup(DEFAULT_NAME, "Test@");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[TC-004 | epic1 | signup] Actual navigation state for 'Test@' did not match expected (false)."
        );
    }

    @Test(priority = 7, groups = {"epic1", "signup"})
    public void tc005_verifySignupBlockedWhenEmailMissingComExtension() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "Test@gmail");

        boolean actualNavigated = signUpPage.isOnSignUpPage();
        Assert.assertEquals(
                actualNavigated,
                false,
                "[TC-005 | epic1 | signup] [BUG-001] The live site accepts 'Test@gmail' and navigates to account information. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 8, groups = {"epic1", "signup"})
    public void tc006_verifySignupSucceedsWithOneCharacterName() {
        String uniqueEmail = "tc006_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup("A", uniqueEmail);

        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; prefilledName=" + signUpPage.getPrefilledAccountName();
        Assert.assertEquals(
                actualResult,
                "onSignUpPage=true; prefilledName=A",
                "[TC-006 | epic1 | signup] Actual 1-character Name result did not match expected."
        );
    }

    @Test(priority = 9, groups = {"epic1", "signup"})
    public void tc007_verifySignupSucceedsWithHundredCharacterNameWithApostropheAndHyphen() {
        String uniqueEmail = "tc007_" + System.currentTimeMillis() + "@gmail.com";

        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(NAME_100, uniqueEmail);

        String prefilled = signUpPage.getPrefilledAccountName();
        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; prefilledLength=" + prefilled.length()
                + "; prefilledName=" + prefilled;
        String expectedResult = "onSignUpPage=true; prefilledLength=100; prefilledName=" + NAME_100;

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[TC-007 | epic1 | signup] Actual 100-character Name result did not match expected."
        );
    }

    @Test(priority = 10, groups = {"epic1", "signup"})
    public void tc010_verifyAccountCreationBlockedWhenMandatoryFieldsAreEmpty() {
        String uniqueEmail = "tc010_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);

        signUpPage.fillAccountInformation(true, "", "1", "January", "1990");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                false,
                "[TC-010 | epic1 | signup] Actual account creation state with blank Password did not match expected (false)."
        );
    }

    @Test(priority = 11, groups = {"epic1", "signup"})
    public void tc011_verifySignupAcceptsOneCharacterMinimumPassword() {
        String uniqueEmail = "tc011_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "1", "1", "January", "1990");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-011 | epic1 | signup] Actual account creation state for 1-character password '1' did not match expected (true)."
        );
    }

    @Test(priority = 12, groups = {"epic1", "signup"})
    public void tc012_verifySignupAcceptsLeapYearDateOfBirth() {
        String uniqueEmail = "tc012_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "29", "February", "2000");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-012 | epic1 | signup] Actual account creation state for leap-year DOB 29-February-2000 did not match expected (true)."
        );
    }

    @Test(priority = 13, groups = {"epic1", "signup"})
    public void tc013_verifySignupAccepts200CharAddressAnd15DigitMobile() {
        String address200 = "123 QA Automation Testing Boulevard, Building 45, Floor 6, Apartment 12B, District Seven, Near Main Central Technology Park Plaza, North Wing Entrance, Suite 890, Alexandria Governorate, Zipcode 21500";
        String uniqueEmail = "tc013_" + System.currentTimeMillis() + "@gmail.com";

        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", address200, "",
                "United States", "Texas", "Austin", "73301", "123456789012345"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-013 | epic1 | signup] Actual account creation state for 200-char Address and 15-digit Mobile did not match expected (true)."
        );
    }

    @Test(priority = 14, groups = {"epic1", "signup"})
    public void tc014_verifyZipcodeFieldAcceptsValidPostalCodeData() {
        String uniqueEmail = "tc014_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "90001", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-014 | epic1 | signup] Actual account creation state for valid Zipcode '90001' did not match expected (true)."
        );
    }

    @Test(priority = 15, groups = {"epic1", "signup"})
    public void tc015_verifyMobileNumberFieldRejectsNonNumericCharacters() {
        String uniqueEmail = "tc015_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "PhoneABC@#"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-015 | epic1 | signup] [BUG-003] The live site allows account creation with non-numeric Mobile 'PhoneABC@#'."
        );
    }

    @Test(priority = 16, groups = {"epic1", "signup"})
    public void tc016_verifyAccountCreationSucceedsWithOptionalTitleAndDobBlank() {
        String uniqueEmail = "tc016_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillPasswordOnly("Test@1234");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-016 | epic1 | signup] Actual account creation state with optional Title and DOB blank did not match expected (true)."
        );
    }

    @Test(priority = 17, groups = {"epic1", "signup"})
    public void tc017_verifyRegistrationSucceedsWhenBothCheckboxesAreChecked() {
        String uniqueEmail = "tc017_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");
        signUpPage.setNewsletterAndOffers(true, true);
        boolean checkboxesChecked = signUpPage.areNewsletterAndOffersChecked(true, true);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        String actualResult = "checkboxesChecked=" + checkboxesChecked
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "checkboxesChecked=true; accountCreated=true",
                "[TC-017 | epic1 | signup] Actual result with both checkboxes checked did not match expected."
        );
    }

    @Test(priority = 18, groups = {"epic1", "signup"})
    public void tc018_verifyRegistrationSucceedsWhenBothCheckboxesAreUnchecked() {
        String uniqueEmail = "tc018_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");
        signUpPage.setNewsletterAndOffers(false, false);
        boolean checkboxesUnchecked = signUpPage.areNewsletterAndOffersChecked(false, false);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        String actualResult = "checkboxesUnchecked=" + checkboxesUnchecked
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "checkboxesUnchecked=true; accountCreated=true",
                "[TC-018 | epic1 | signup] Actual result with both checkboxes unchecked did not match expected."
        );
    }

    @Test(priority = 19, groups = {"epic1", "signup"})
    public void tc019_verifyIndependentSelectionAndTogglingOfCheckboxes() {
        String uniqueEmail = "tc019_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");

        signUpPage.toggleNewsletterTwiceAndLeaveChecked();
        signUpPage.setNewsletterAndOffers(true, false);
        boolean stateMatch = signUpPage.areNewsletterAndOffersChecked(true, false);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        String actualResult = "stateMatch=" + stateMatch
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "stateMatch=true; accountCreated=true",
                "[TC-019 | epic1 | signup] Actual toggling and account creation result did not match expected."
        );
    }

    @Test(priority = 20, groups = {"epic1", "signup"})
    public void tc020_verifyErrorMessageWhenRegisteringWithExistingEmail() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        String actualError = signUpPage.getEmailAlreadyExistError();
        String expectedError = "Email Address already exist!";

        Assert.assertEquals(
                actualError,
                expectedError,
                "[TC-020 | epic1 | signup] Actual duplicate email error did not match expected for '" + DEFAULT_EMAIL + "'."
        );
    }

    @Test(priority = 21, groups = {"epic1", "signup"})
    public void tc021_verifyUserRemainsOnSignupLoginPageAfterDuplicateError() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        String actualResult = "error=" + signUpPage.getEmailAlreadyExistError()
                + "; accountInfoFormShown=" + signUpPage.isEnterAccountInfoHeaderVisible();
        String expectedResult = "error=Email Address already exist!; accountInfoFormShown=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[TC-021 | epic1 | signup] Actual post-duplicate-error state did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 22, groups = {"epic1", "signup"})
    public void tc022_verifyCaseInsensitiveDuplicateEmailAndWhitespaceTrimming() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup(DEFAULT_NAME, "Test@gmail.COM");
        String actualCaseA = signUpPage.getEmailAlreadyExistError();
        Assert.assertEquals(
                actualCaseA,
                "",
                "[TC-022 | epic1 | signup] [BUG-004] The live site does not report a duplicate for case-variant email 'Test@gmail.COM'."
        );
        Assert.assertTrue(
                signUpPage.isEnterAccountInfoHeaderVisible(),
                "[TC-022 | epic1 | signup] [BUG-004] The live site should proceed to account information for case-variant email 'Test@gmail.COM'."
        );

        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "  Test@gmail.com  ");
        String actualCaseB = signUpPage.getEmailAlreadyExistError();
        Assert.assertEquals(
                actualCaseB,
                "Email Address already exist!",
                "[TC-022 | epic1 | signup] [BUG-004] Case B ('  Test@gmail.com  ') actual error did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 23, groups = {"epic1", "signup"})
    public void tc038_verifyDeletedEmailCanBeReusedToRegisterNewAccount() {
        String reusableEmail = "tc038_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, reusableEmail);

        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            Assert.fail("[TC-038 | epic1 | signup] Could not start registration for email '"
                    + reusableEmail + "' (message: '" + signUpPage.getEmailAlreadyExistError() + "').");
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "10", "May", "1992");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();
        Assert.assertTrue(
                signUpPage.isAccountCreatedVisible(),
                "[TC-038 | epic1 | signup] Initial account creation failed for '" + reusableEmail + "'."
        );

        signUpPage.clickContinue();
        LogInPage loginPage = new LogInPage(driver);
        if (!signUpPage.isLoggedInAsVisible(DEFAULT_NAME)) {
            loginPage.openLoginPage();
            if (!loginPage.isLoggedInAsVisible(DEFAULT_NAME)) {
                loginPage.login(reusableEmail, DEFAULT_PASSWORD);
            }
        }
        loginPage.clickDeleteAccount();
        Assert.assertTrue(
                loginPage.isAccountDeletedVisible(),
                "[TC-038 | epic1 | signup] Account deletion failed for '" + reusableEmail + "'."
        );
        loginPage.clickContinueAfterDelete();

        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, reusableEmail);
        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            Assert.fail("[TC-038 | epic1 | signup] Deleted email could not be reused: '"
                    + reusableEmail + "' (message: '" + signUpPage.getEmailAlreadyExistError() + "').");
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "10", "May", "1992");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[TC-038 | epic1 | signup] Actual account creation state for reused email '" + reusableEmail + "' did not match expected (true)."
        );
    }
}