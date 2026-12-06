package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ProductsPage;
import com.automationexercise.pages.ViewCartPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for the Epic 3 cart scenarios from Epic3_Test_Cases_Updated.xlsx. */
public class ViewCartPageTest extends BaseTest {
    private ProductsPage products;
    private ViewCartPage cart;

    @BeforeMethod(alwaysRun = true)
    public void prepareCartScenario() {
        driver.manage().deleteAllCookies();
        driver.navigate().to(BASE_URL);
        products = new ProductsPage(driver);
        cart = new ViewCartPage(driver);
    }

    @Test(priority = 1, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_01")
    public void tc_ep3_01_addProductToCartFromProductsPageViaHover() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isCartModalVisible(), "[TC_EP3_01] The Added confirmation modal should be displayed.");
        Assert.assertEquals(products.getAddedModalTitle(), "Added!", "[TC_EP3_01] Modal title should be Added!.");
    }

    @Test(priority = 2, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_02")
    public void tc_ep3_02_modalShowsViewCartAndContinueShopping() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isViewCartOptionDisplayed(), "[TC_EP3_02] View Cart option should be visible.");
        Assert.assertTrue(products.isContinueShoppingOptionDisplayed(), "[TC_EP3_02] Continue Shopping option should be visible.");
    }

    @Test(priority = 3, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_03")
    public void tc_ep3_03_addToCartOverlayAppearsOnProductHover() {
        products.openProductsPage();
        products.hoverProduct("Blue Top");
        Assert.assertTrue(products.isAddToCartOverlayVisible("Blue Top"), "[TC_EP3_03] Add to cart overlay should appear for Blue Top after hover.");
    }

    @Test(priority = 4, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_05")
    public void tc_ep3_05_addedProductHasDefaultQuantityOne() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[TC_EP3_05] Blue Top should be present in the cart.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "1", "[TC_EP3_05] Product card add should add one unit by default.");
    }

    @Test(priority = 5, groups = {"epic3", "cart", "negative"}, description = "TC_EP3_06")
    public void tc_ep3_06_viewProductDoesNotAddItToCart() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        cart.openCartPage();
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[TC_EP3_06] Opening product details alone must not add it to the cart.");
    }

    @Test(priority = 6, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_11")
    public void tc_ep3_11_continueShoppingClosesModalAndKeepsProductsPage() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"), "[TC_EP3_11] User should remain on the Products page.");
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[TC_EP3_11] Continuing shopping must not remove the added product.");
    }

    @Test(priority = 7, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_12")
    public void tc_ep3_12_viewCartOpensCartWithAddedProduct() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        Assert.assertTrue(driver.getCurrentUrl().contains("/view_cart"), "[TC_EP3_12] View Cart should navigate to /view_cart.");
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[TC_EP3_12] Cart should list Blue Top.");
    }

    @Test(priority = 8, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_19")
    public void tc_ep3_19_productDetailsQuantityDefaultsToOne() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        Assert.assertEquals(products.getDefaultProductQuantity(), "1", "[TC_EP3_19] Quantity field should default to 1.");
    }

    @Test(priority = 9, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_20/21")
    public void tc_ep3_20_21_addFourUnitsFromProductDetails() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("4");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "4", "[TC_EP3_20/21] Cart should show quantity 4.");
    }

    @Test(priority = 10, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_35/37")
    public void tc_ep3_35_37_cartShowsColumnsAndCheckoutButton() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        List<String> headers = cart.getColumnHeaders();
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Item")), "[TC_EP3_35] Item column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Description")), "[TC_EP3_35] Description column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Price")), "[TC_EP3_35] Price column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Quantity")), "[TC_EP3_35] Quantity column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Total")), "[TC_EP3_35] Total column should be displayed.");
        Assert.assertTrue(cart.isCheckoutButtonDisplayed(), "[TC_EP3_37] Proceed To Checkout should be displayed for a non-empty cart.");
    }

    @Test(priority = 11, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_44")
    public void tc_ep3_44_lineTotalEqualsUnitPriceTimesQuantity() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("3");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "3", "[TC_EP3_44] Quantity should be 3.");
        Assert.assertEquals(cart.getProductLineTotal("Blue Top"), "Rs. 1500", "[TC_EP3_44] Blue Top line total should be Rs. 1500 when unit price is Rs. 500 and quantity is 3.");
    }

    @Test(priority = 12, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_52")
    public void tc_ep3_52_removeProductUsingXButton() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.removeProduct("Blue Top");
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[TC_EP3_52] Blue Top row should be removed after clicking X.");
        Assert.assertTrue(cart.isEmptyCartMessageDisplayed(), "[TC_EP3_52] Removing the only product should show the empty-cart message.");
    }

    @Test(priority = 13, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_61/62/63")
    public void tc_ep3_61_63_emptyCartMessageAndBuyProductsLink() {
        cart.openCartPage();
        Assert.assertTrue(cart.isEmptyCartMessageDisplayed(), "[TC_EP3_61] Empty cart message should be displayed.");
        Assert.assertTrue(cart.getEmptyCartMessage().contains("Cart is empty!"), "[TC_EP3_61] Empty cart message should start with Cart is empty!.");
        Assert.assertFalse(cart.isCartTableDisplayed(), "[TC_EP3_63] Cart table should not be displayed when the cart is empty.");
        Assert.assertFalse(cart.isCheckoutButtonDisplayed(), "[TC_EP3_63] Checkout button should not be displayed when the cart is empty.");
        cart.clickBuyProductsLink();
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"), "[TC_EP3_62] Click here should navigate to the Products page.");
    }

    @Test(priority = 14, groups = {"epic3", "cart", "positive"}, description = "TC_EP3_55")
    public void tc_ep3_55_reAddProductAfterRemovingIt() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.removeProduct("Blue Top");
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[TC_EP3_55] Blue Top should be available in cart after re-adding it.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "1", "[TC_EP3_55] Re-added Blue Top should have quantity 1.");
    }
}
