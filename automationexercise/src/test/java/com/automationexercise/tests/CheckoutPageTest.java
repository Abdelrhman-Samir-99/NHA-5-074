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

    private void payWithCard(String module, String name, String number, String cvc, String month, String year) {
        openPaymentAsLoggedInUser(module);
        checkout.enterCardDetails(name, number, cvc, month, year);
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

    // ===================== Payment (US 37 / US 38 / US 39) =====================

    @Test(priority = 17, groups = {"epic4", "payment"},
            description = "TC_EP4_016 Declined credit card is rejected with an error")
    public void tc016_declinedCardIsRejected() {
        payWithCard("payment", CARD_NAME, "4000000000000005", CARD_CVC, CARD_MONTH, CARD_YEAR);
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("016", "payment", "Declined card (4000...0005) must not confirm the order"));
    }

    @Test(priority = 18, groups = {"epic4", "payment"},
            description = "TC_EP4_017 Expired date and 2-digit CVC are rejected")
    public void tc017_expiredCardAndShortCvcAreRejected() {
        payWithCard("payment", CARD_NAME, CARD_NUMBER, "12", "01", "2022");
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("017", "payment", "Expired card (01/2022) and 2-digit CVC must be blocked"));
    }

    @Test(priority = 19, groups = {"epic4", "payment"},
            description = "TC_EP4_054 Payment page uses HTTPS and the paid total matches the order review")
    public void tc054_paymentPageIsHttpsAndTotalMatchesReview() {
        openCheckoutAsLoggedInUser("payment");
        int reviewTotal = checkout.getCheckoutTotalAmount();
        checkout.clickPlaceOrder();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(checkout.isPaymentPageVisible(), msg("054", "payment", "Should be on the Payment page"));
        soft.assertTrue(checkout.isHttps(), msg("054", "payment", "Payment page must use HTTPS"));
        checkout.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        checkout.clickPay();
        boolean placed = checkout.isOrderPlacedVisible();
        soft.assertTrue(placed, msg("054", "payment", "Order should be placed"));
        if (placed) {
            soft.assertEquals(checkout.getAmountFromPaymentDoneUrl(), reviewTotal,
                    msg("054", "payment", "Paid amount must equal the Order Review total"));
        }
        soft.assertAll();
    }

    @Test(priority = 20, groups = {"epic4", "payment"},
            description = "TC_EP4_055 Back from Payment page preserves items and order comment")
    public void tc055_backFromPaymentPreservesOrderDetails() {
        openCheckoutAsLoggedInUser("payment");
        String comment = "Please deliver after 5 PM";
        checkout.enterComment(comment);
        int itemsBefore = checkout.getCheckoutItemsCount();
        checkout.clickPlaceOrder();
        Assert.assertTrue(checkout.isPaymentPageVisible(), msg("055", "payment", "Should reach the Payment page"));
        checkout.openPreviousPage();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(checkout.isCheckoutPageVisible(), msg("055", "payment", "Should be back on the checkout page"));
        soft.assertEquals(checkout.getCheckoutItemsCount(), itemsBefore, msg("055", "payment", "Items should be preserved"));
        soft.assertEquals(checkout.getCommentValue(), comment, msg("055", "payment", "Order comment should be preserved"));
        soft.assertAll();
    }

    @DataProvider(name = "validCards")
    public Object[][] validCards() {
        return new Object[][]{
                {"Mastercard", "5555555555554444", "123"},
                {"American Express", "371449635398431", "1234"}
        };
    }

    @Test(priority = 21, groups = {"epic4", "payment"}, dataProvider = "validCards",
            description = "TC_EP4_056 Successful payment with Mastercard and American Express (4-digit CVC)")
    public void tc056_successfulPaymentWithMastercardAndAmex(String brand, String number, String cvc) {
        payWithCard("payment", CARD_NAME, number, cvc, CARD_MONTH, CARD_YEAR);
        Assert.assertTrue(checkout.isOrderPlacedVisible(),
                msg("056", "payment", brand + " payment should complete successfully"));
    }

    @Test(priority = 22, groups = {"epic4", "payment"},
            description = "TC_EP4_057 Card number failing the Luhn check is rejected")
    public void tc057_invalidLuhnCardIsRejected() {
        payWithCard("payment", CARD_NAME, "4111111111111112", CARD_CVC, CARD_MONTH, CARD_YEAR);
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("057", "payment", "Card failing the Luhn checksum must be rejected"));
    }

    @Test(priority = 23, groups = {"epic4", "payment"},
            description = "TC_EP4_059 Card number auto-formatting and card brand icon detection")
    public void tc059_cardNumberAutoFormatAndBrandIcon() {
        openPaymentAsLoggedInUser("payment");
        String[][] cards = {{"Visa", "4111111111111111"}, {"Mastercard", "5555555555554444"}, {"Amex", "371449635398431"}};
        SoftAssert soft = new SoftAssert();
        for (String[] card : cards) {
            checkout.enterCardNumber(card[1]);
            soft.assertTrue(checkout.getCardNumberValue().contains(" "),
                    msg("059", "payment", card[0] + " number should be auto-formatted with spaces"));
            soft.assertTrue(checkout.isCardBrandIconVisible(),
                    msg("059", "payment", card[0] + " brand icon should be displayed"));
        }
        soft.assertAll();
    }

    @Test(priority = 24, groups = {"epic4", "payment"},
            description = "TC_EP4_073 Alphabetic characters are rejected in card fields")
    public void tc073_alphabeticCardFieldsAreRejected() {
        payWithCard("payment", CARD_NAME, "abcd", "xyz", "aa", "bbbb");
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("073", "payment", "Non-numeric card number / CVC / expiry must be rejected"));
    }

    @Test(priority = 25, groups = {"epic4", "confirmation"},
            description = "TC_EP4_062 Confirmation page shows masked card, address and order details")
    public void tc062_confirmationShowsMaskedCardAndAddress() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(checkout.isOrderPlacedVisible(), msg("062", "confirmation", "Order should be placed"));
        String page = checkout.getPageText();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(page.contains("1111"), msg("062", "confirmation", "Masked card last 4 digits should be shown"));
        soft.assertTrue(page.contains("1 Test Street"), msg("062", "confirmation", "Shipping address should be shown"));
        soft.assertTrue(page.toLowerCase().contains("order id"), msg("062", "confirmation", "Order ID should be shown"));
        soft.assertAll();
    }

    @Test(priority = 26, groups = {"epic4", "confirmation"},
            description = "TC_EP4_064 Refresh / Back on the confirmation page does not resubmit payment")
    public void tc064_refreshAndBackDoNotResubmitPayment() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(checkout.isOrderPlacedVisible(), msg("064", "confirmation", "Order should be placed"));
        checkout.reloadPage();
        Assert.assertTrue(checkout.isOrderPlacedVisible(),
                msg("064", "confirmation", "Confirmation should reload cleanly after refresh"));
        checkout.openPreviousPage();
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("064", "confirmation", "Back must not show a re-submitted confirmation"));
        if (checkout.isPaymentPageVisible()) {
            Assert.assertTrue(checkout.isPaymentFormEmpty(),
                    msg("064", "confirmation", "Payment form must not be pre-filled / resubmitted"));
        }
    }

    @Test(priority = 27, groups = {"epic4", "confirmation"},
            description = "TC_EP4_074 Direct URL tampering on /payment_done/{amount} is blocked")
    public void tc074_directPaymentDoneUrlTamperingIsBlocked() {
        registerUserFromHome("confirmation");
        checkout.openPaymentDonePage(99999);
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("074", "confirmation", "Confirmation must not be shown for an order that was never placed"));
    }

    @Test(priority = 28, groups = {"epic4", "confirmation"},
            description = "TC_EP4_065 Another user cannot open a previous user's confirmation URL")
    public void tc065_otherUserCannotViewConfirmationUrl() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(checkout.isOrderPlacedVisible(), msg("065", "confirmation", "User A order should be placed"));
        String userAConfirmationUrl = driver.getCurrentUrl();
        checkout.clickDeleteAccount();
        Assert.assertTrue(checkout.isAccountDeletedVisible(), msg("065", "confirmation", "User A should be deleted"));
        checkout.clickContinue();
        registerUserFromHome("confirmation");
        checkout.openPageByUrl(userAConfirmationUrl);
        Assert.assertFalse(checkout.isOrderPlacedVisible(),
                msg("065", "confirmation", "User B must not access User A's confirmation page"));
    }
}
