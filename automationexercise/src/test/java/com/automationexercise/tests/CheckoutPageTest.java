package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.CheckoutPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class CheckoutPageTest extends BaseTest {

    private static final int PRODUCT_ID = 1;
    private static final String PASSWORD = "Passw0rd!123";
    private static final String CARD_NAME = "Test User";
    private static final String CARD_NUMBER = "4111111111111111";
    private static final String CARD_CVC = "123";
    private static final String CARD_MONTH = "12";
    private static final String CARD_YEAR = "2030";

    private CheckoutPage checkout;
    private String userName;
    private String userEmail;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        checkout = new CheckoutPage(driver);
    }

    private String msg(String tc, String module, String reason) {
        return "[TC-" + tc + " | epic4 | " + module + "] " + reason + " at URL: " + driver.getCurrentUrl();
    }

    private void newUserCredentials(String module) {
        String id = String.valueOf(System.currentTimeMillis());
        userName = "tc_" + module + "_" + id;
        userEmail = "tc_" + module + "_" + id + "@gmail.com";
    }

    private void registerUserFromHome(String module) {
        newUserCredentials(module);
        checkout.clickSignupLoginLink();
        checkout.registerAccount(userName, userEmail, PASSWORD);
        Assert.assertTrue(checkout.isAccountCreatedVisible(),
                msg("PRE", module, "Precondition failed: account was not created"));
        checkout.clickContinue();
    }

    private void guestCartWithProduct() {
        checkout.addProductAndOpenCart(PRODUCT_ID);
    }

    private void openCheckoutAsLoggedInUser(String module) {
        registerUserFromHome(module);
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
    }

    private void openPaymentAsLoggedInUser(String module) {
        openCheckoutAsLoggedInUser(module);
        checkout.clickPlaceOrder();
    }

    private void placeOrderSuccessfully(String module) {
        openCheckoutAsLoggedInUser(module);
        checkout.enterComment("Please deliver after 5 PM");
        checkout.clickPlaceOrder();
        checkout.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        checkout.clickPay();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedUser() {
        if (userEmail == null) {
            return;
        }
        try {
            checkout.openHomePage();
            if (!checkout.isLoggedInAsVisible()) {
                checkout.clickSignupLoginLink();
                checkout.login(userEmail, PASSWORD);
            }
            checkout.clickDeleteAccount();
        } catch (RuntimeException e) {
            System.err.println("Cleanup failed for " + userEmail + ": " + e.getMessage());
        } finally {
            userEmail = null;
        }
    }

    @Test(priority = 1, groups = {"epic4", "cart"},
            description = "TC_EP4_001 Guest is prompted to Login/Register on Proceed to Checkout")
    public void tc001_guestIsPromptedOnProceedToCheckout() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        Assert.assertTrue(checkout.isCheckoutModalVisible(), msg("001", "cart", "Checkout modal should appear for a guest"));
        Assert.assertTrue(checkout.isModalRegisterLoginLinkVisible(),
                msg("001", "cart", "'Register / Login' link should be shown in the modal"));
    }

    @Test(priority = 2, groups = {"epic4", "cart"},
            description = "TC_EP4_002 Guest navigates to the Signup/Login page from the modal")
    public void tc002_modalNavigatesToLoginPage() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        Assert.assertTrue(checkout.isLoginPageVisible(),
                msg("002", "cart", "Guest should be redirected to the Login/Signup page"));
    }

    @Test(priority = 3, groups = {"epic4", "cart"},
            description = "TC_EP4_069 'Continue On Cart' closes the modal and stays on the cart")
    public void tc069_continueOnCartClosesModalAndStaysOnCart() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalContinueOnCart();
        Assert.assertTrue(checkout.isCheckoutModalClosed(), msg("069", "cart", "Modal should be closed"));
        Assert.assertTrue(checkout.isOnCartPage(), msg("069", "cart", "User should remain on the cart page"));
        Assert.assertEquals(checkout.getCartItemsCount(), 1, msg("069", "cart", "Cart items should be unchanged"));
    }

    @Test(priority = 4, groups = {"epic4", "checkout"},
            description = "TC_EP4_021 Logged-in user bypasses the Login/Register modal")
    public void tc021_loggedInUserBypassesLoginModal() {
        openCheckoutAsLoggedInUser("checkout");
        Assert.assertTrue(checkout.isCheckoutPageVisible(),
                msg("021", "checkout", "Logged-in user should land directly on the checkout page"));
    }

    @Test(priority = 5, groups = {"epic4", "cart"},
            description = "TC_EP4_023 Empty cart: no checkout option, empty-cart message shown")
    public void tc023_emptyCartHasNoCheckoutOption() {
        checkout.openCartPage();
        Assert.assertTrue(checkout.isEmptyCartMessageVisible(), msg("023", "cart", "Empty cart message should be shown"));
        Assert.assertFalse(checkout.isProceedToCheckoutVisible(),
                msg("023", "cart", "Proceed To Checkout must not be available for an empty cart"));
    }

    @Test(priority = 6, groups = {"epic4", "auth"},
            description = "TC_EP4_004 First-time buyer registers during checkout and keeps the cart items")
    public void tc004_registerDuringCheckoutKeepsCartItems() {
        newUserCredentials("auth");
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.registerAccount(userName, userEmail, PASSWORD);
        Assert.assertTrue(checkout.isAccountCreatedVisible(), msg("004", "auth", "Account should be created"));
        checkout.clickContinue();
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("004", "auth", "User should be logged in after registration"));
        checkout.openCartPage();
        Assert.assertEquals(checkout.getCartItemsCount(), 1,
                msg("004", "auth", "Guest cart item should be retained after registration"));
    }

    @Test(priority = 7, groups = {"epic4", "auth"},
            description = "TC_EP4_006 Returning user logs in during checkout and keeps the guest cart")
    public void tc006_loginDuringCheckoutKeepsGuestCart() {
        registerUserFromHome("auth");
        checkout.clickLogout();
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.login(userEmail, PASSWORD);
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("006", "auth", "User should be logged in"));
        checkout.openCartPage();
        Assert.assertEquals(checkout.getCartItemsCount(), 1,
                msg("006", "auth", "Guest cart item should be kept after login"));
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][]{
                {"tc_auth_missing_user_1@gmail.com", "wrong-password"},
                {"tc_auth_missing_user_2@gmail.com", "12345678"}
        };
    }

    @Test(priority = 8, groups = {"epic4", "auth"}, dataProvider = "invalidLogins",
            description = "TC_EP4_007 Invalid login during checkout shows an error")
    public void tc007_invalidLoginDuringCheckoutShowsError(String email, String password) {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.login(email, password);
        Assert.assertEquals(checkout.getLoginErrorMessage(), "Your email or password is incorrect!",
                msg("007", "auth", "Invalid login should show an error"));
    }

    @Test(priority = 9, groups = {"epic4", "checkout"},
            description = "TC_EP4_014 Place Order redirects to the payment page")
    public void tc014_placeOrderRedirectsToPaymentPage() {
        openPaymentAsLoggedInUser("checkout");
        Assert.assertTrue(checkout.isPaymentPageVisible(), msg("014", "checkout", "Should be on the Payment page"));
    }

    @Test(priority = 10, groups = {"epic4", "cart"},
            description = "TC_EP4_071 Removing a product from the cart updates the cart")
    public void tc071_removingProductUpdatesCart() {
        guestCartWithProduct();
        Assert.assertEquals(checkout.getCartItemsCount(), 1, msg("071", "cart", "Cart should hold the added product"));
        checkout.clickRemoveFirstItem();
        Assert.assertTrue(checkout.isEmptyCartMessageVisible(),
                msg("071", "cart", "Cart should be empty after removing the only product"));
    }

    @Test(priority = 11, groups = {"epic4", "payment"},
            description = "TC_EP4_015 Successful payment with a valid card")
    public void tc015_successfulPaymentWithValidCard() {
        placeOrderSuccessfully("payment");
        Assert.assertTrue(checkout.isOrderPlacedVisible(), msg("015", "payment", "Order should be placed successfully"));
    }

    @Test(priority = 12, groups = {"epic4", "payment"},
            description = "TC_EP4_018 Order confirmation page details")
    public void tc018_orderConfirmationPageDetails() {
        placeOrderSuccessfully("payment");
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(checkout.isOrderPlacedVisible(), msg("018", "payment", "Should be on the payment_done page"));
        soft.assertEquals(checkout.getOrderPlacedTitle().toUpperCase(), "ORDER PLACED!",
                msg("018", "payment", "Order Placed title"));
        soft.assertTrue(checkout.getConfirmationMessage().contains("Congratulations"),
                msg("018", "payment", "Confirmation message should be displayed"));
        soft.assertTrue(checkout.isDownloadInvoiceVisible(),
                msg("018", "payment", "Download Invoice button should be displayed"));
        soft.assertAll();
    }

    @Test(priority = 13, groups = {"epic4", "confirmation"},
            description = "TC_EP4_020 Continue returns to the Homepage")
    public void tc020_continueReturnsToHomePage() {
        placeOrderSuccessfully("confirmation");
        checkout.clickContinue();
        Assert.assertTrue(checkout.isHomePageVisible(), msg("020", "confirmation", "Should be back on the home page"));
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("020", "confirmation", "Session should still be active"));
    }

    @Test(priority = 14, groups = {"epic4", "confirmation"},
            description = "TC_EP4_075 Delete account after the order ends the session cleanly")
    public void tc075_deleteAccountAfterOrderEndsSessionCleanly() {
        placeOrderSuccessfully("confirmation");
        checkout.clickContinue();
        checkout.clickDeleteAccount();
        Assert.assertTrue(checkout.isAccountDeletedVisible(),
                msg("075", "confirmation", "Account deleted message should be displayed"));
        userEmail = null;
    }

    @Test(priority = 15, groups = {"epic4", "checkout"},
            description = "TC_EP4_047 Placing an order with an empty comment succeeds")
    public void tc047_placeOrderWithEmptyCommentSucceeds() {
        openPaymentAsLoggedInUser("checkout");
        checkout.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        checkout.clickPay();
        Assert.assertTrue(checkout.isOrderPlacedVisible(),
                msg("047", "checkout", "Order should succeed when the comment is empty"));
    }

    @Test(priority = 16, groups = {"epic4", "payment"},
            description = "TC_EP4_072 Payment form blocks submission when mandatory fields are empty")
    public void tc072_paymentFormBlocksEmptySubmission() {
        openPaymentAsLoggedInUser("payment");
        checkout.clickPay();
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("072", "payment", "Order must not be placed with empty card fields"));
        Assert.assertTrue(checkout.isPaymentPageVisible(),
                msg("072", "payment", "User should stay on the Payment page"));
    }
}
