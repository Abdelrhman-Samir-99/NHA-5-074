package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ProductsPageTest extends BaseTest {

    private static final String BLUE_TOP = "Blue Top";
    private static final String PARTIAL_TOP = "Top";
    private static final String SEARCH_JEANS = "Jeans";
    private static final String SEARCH_TSHIRT = "Tshirt";
    private static final String SEARCH_DRESS = "Dress";

    @Test(priority = 1, groups = {"epic2", "products"})
    public void tcEP2_01_accessAllProductsPageFromHeader() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[TC-EP2-01 | epic2 | products] ALL PRODUCTS page was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductsCount() > 0,
                "[TC-EP2-01 | epic2 | products] Expected products on All Products page at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 2, groups = {"epic2", "products"})
    public void tcEP2_02_verifyProductCardElementsOnAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.hoverFirstProductCard();

        Assert.assertTrue(
                productsPage.areAllProductCardsComplete(),
                "[TC-EP2-02 | epic2 | products] One or more product cards are missing image, price in Rs., name, or action links at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 3, groups = {"epic2", "products"})
    public void tcEP2_07_openProductDetailsPageFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openFirstProductDetails();

        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[TC-EP2-07 | epic2 | products] Product details fields were not visible at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 4, groups = {"epic2", "products"})
    public void tcEP2_08_verifyProductInformationOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[TC-EP2-08 | epic2 | products] Expected category, price, availability, condition and brand on product details at URL: " + driver.getCurrentUrl()
        );
        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[TC-EP2-08 | epic2 | products] Expected product name '" + BLUE_TOP + "' at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getProductDetailPrice().contains("Rs. 500"),
                "[TC-EP2-08 | epic2 | products] Expected price 'Rs. 500' on product details at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 5, groups = {"epic2", "products"})
    public void tcEP2_09_verifyProductImageOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isProductDetailImageLoaded(),
                "[TC-EP2-09 | epic2 | products] Product detail image did not load properly at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 6, groups = {"epic2", "products"})
    public void tcEP2_12_searchProductByFullName() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-12 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[TC-EP2-12 | epic2 | products] Expected '" + BLUE_TOP + "' in search results at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 7, groups = {"epic2", "products"})
    public void tcEP2_13_searchProductByPartialKeyword() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(PARTIAL_TOP);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-13 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                names.size() >= 2,
                "[TC-EP2-13 | epic2 | products] Expected multiple products matching '" + PARTIAL_TOP + "' at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 8, groups = {"epic2", "products"})
    public void tcEP2_14_openProductDetailsFromSearchResults() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[TC-EP2-14 | epic2 | products] Expected '" + BLUE_TOP + "' details page at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[TC-EP2-14 | epic2 | products] Product details were not displayed from search result at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 9, groups = {"epic2", "products"})
    public void tcEP2_15_performConsecutiveSearchesWithDifferentKeywords() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);
        productsPage.searchProduct(SEARCH_JEANS);

        List<String> secondResults = productsPage.getDisplayedProductNames();
        Assert.assertFalse(
                secondResults.isEmpty(),
                "[TC-EP2-15 | epic2 | products] Expected results for '" + SEARCH_JEANS + "' at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                secondResults.contains(BLUE_TOP),
                "[TC-EP2-15 | epic2 | products] Previous keyword product '" + BLUE_TOP + "' still appeared at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 10, groups = {"epic2", "products"})
    public void tcEP2_18_verifyResultsMatchKeywordTshirt() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(SEARCH_TSHIRT);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-18 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                names.isEmpty(),
                "[TC-EP2-18 | epic2 | products] Expected Tshirt search results at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 11, groups = {"epic2", "products"})
    public void tcEP2_28_verifyCategorySidebarListsWomenMenAndKids() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        List<String> categories = productsPage.getMainCategoryNames();
        Assert.assertTrue(
                categories.contains("WOMEN") && categories.contains("MEN") && categories.contains("KIDS"),
                "[TC-EP2-28 | epic2 | products] Expected WOMEN, MEN, and KIDS in Category sidebar (" + categories + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 12, groups = {"epic2", "products"})
    public void tcEP2_29_expandWomenCategory() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.expandMainCategory("Women");

        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Women", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Women", "Tops")
                        && productsPage.isSubCategoryVisibleByName("Women", "Saree"),
                "[TC-EP2-29 | epic2 | products] Women sub-categories (Dress, Tops, Saree) were not visible after expanding at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 13, groups = {"epic2", "products"})
    public void tcEP2_32_expandCategoriesFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        productsPage.expandMainCategory("Women");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Women", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Women", "Tops")
                        && productsPage.isSubCategoryVisibleByName("Women", "Saree"),
                "[TC-EP2-32 | epic2 | products] Women sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );

        productsPage.expandMainCategory("Men");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Men", "Tshirts")
                        && productsPage.isSubCategoryVisibleByName("Men", "Jeans"),
                "[TC-EP2-32 | epic2 | products] Men sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );

        productsPage.expandMainCategory("Kids");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Kids", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Kids", "Tops & Shirts"),
                "[TC-EP2-32 | epic2 | products] Kids sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 14, groups = {"epic2", "products"})
    public void tcEP2_36_filterProductsByWomenTops() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Women", "/category_products/2", "WOMEN - TOPS PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("WOMEN - TOPS PRODUCTS"),
                "[TC-EP2-36 | epic2 | products] Expected WOMEN - TOPS PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[TC-EP2-36 | epic2 | products] Expected products under Women > Tops at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 15, groups = {"epic2", "products"})
    public void tcEP2_37_filterProductsByMenJeans() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Men", "/category_products/6", "MEN - JEANS PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("MEN - JEANS PRODUCTS"),
                "[TC-EP2-37 | epic2 | products] Expected MEN - JEANS PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[TC-EP2-37 | epic2 | products] Expected products under Men > Jeans at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 16, groups = {"epic2", "products"})
    public void tcEP2_43_verifyBreadcrumbOnSubCategoryPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Women", "/category_products/2", "WOMEN - TOPS PRODUCTS");

        Assert.assertFalse(
                productsPage.getBreadcrumbText().isEmpty(),
                "[TC-EP2-43 | epic2 | products] Breadcrumb text was empty on sub-category page at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickBreadcrumbProductsLink();
        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[TC-EP2-43 | epic2 | products] Clicking Products in breadcrumb did not return to All Products at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 17, groups = {"epic2", "products"})
    public void tcEP2_47_verifyBrandNamesInBrandsSidebar() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        List<String> brands = productsPage.getBrandTexts();
        String joinedUpper = String.join(" | ", brands).toUpperCase();
        String[] expectedBrands = {"POLO", "H&M", "MADAME", "MAST & HARBOUR", "BABYHUG", "ALLEN SOLLY JUNIOR", "KOOKIE KIDS", "BIBA"};
        for (String expected : expectedBrands) {
            Assert.assertTrue(
                    joinedUpper.contains(expected),
                    "[TC-EP2-47 | epic2 | products] Missing expected brand '" + expected + "' in sidebar (" + brands + ") at URL: " + driver.getCurrentUrl()
            );
        }
    }

    @Test(priority = 18, groups = {"epic2", "products"})
    public void tcEP2_51_filterProductsByBrandPolo() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("BRAND - POLO PRODUCTS"),
                "[TC-EP2-51 | epic2 | products] Expected BRAND - POLO PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[TC-EP2-51 | epic2 | products] Expected products under Brand Polo at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 19, groups = {"epic2", "products"})
    public void tcEP2_52_switchFromPoloToHmBrand() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");
        productsPage.selectBrandAndWaitForHeading("H&M", "BRAND - H&M PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("BRAND - H&M PRODUCTS"),
                "[TC-EP2-52 | epic2 | products] Expected BRAND - H&M PRODUCTS heading after switching brand at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[TC-EP2-52 | epic2 | products] Expected H&M products at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 20, groups = {"epic2", "products"})
    public void tcEP2_57_verifyBrandOnProductDetailsMatchesSelectedBrand() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");
        productsPage.openFirstProductDetails();

        Assert.assertTrue(
                productsPage.getProductDetailBrand().toUpperCase().contains("POLO"),
                "[TC-EP2-57 | epic2 | products] Product details brand did not match Polo at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 22, groups = {"epic2", "products"})
    public void tcEP2_70_addProductToCartFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.addFirstProductToCartFromList();

        Assert.assertTrue(
                productsPage.isCartModalVisible(),
                "[TC-EP2-70 | epic2 | products] Cart confirmation modal was not visible at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getCartModalMessage().contains("Your product has been added to cart."),
                "[TC-EP2-70 | epic2 | products] Unexpected cart modal message at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickContinueShopping();
    }

    @Test(priority = 23, groups = {"epic2", "products"})
    public void tcEP2_72_continueShoppingAfterAddingProductFromList() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.addFirstProductToCartFromList();
        productsPage.clickContinueShopping();

        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[TC-EP2-72 | epic2 | products] Expected to stay on All Products page after Continue Shopping at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 24, groups = {"epic2", "products"})
    public void tcEP2_81_addProductToCartFromProductDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.clickAddToCartOnDetailsPage();

        Assert.assertTrue(
                productsPage.isCartModalVisible(),
                "[TC-EP2-81 | epic2 | products] Cart modal did not open from product details at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getCartModalMessage().contains("Your product has been added to cart."),
                "[TC-EP2-81 | epic2 | products] Unexpected cart modal message at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickContinueShopping();
    }

    @Test(priority = 25, groups = {"epic2", "products"})
    public void tcEP2_83_continueShoppingAfterAddingFromDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.clickAddToCartOnDetailsPage();
        productsPage.clickContinueShopping();

        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[TC-EP2-83 | epic2 | products] Expected to stay on product details page after Continue Shopping at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 26, groups = {"epic2", "products"})
    public void tcEP2_85_verifyDefaultQuantityOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);

        Assert.assertEquals(
                productsPage.getDefaultProductQuantity(),
                "1",
                "[TC-EP2-85 | epic2 | products] Default quantity on product details page was not 1 at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 27, groups = {"epic2", "products"})
    public void tcEP2_91_submitProductReviewWithValidData() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.submitProductReview("Reviewer", "reviewer@example.com", "Great item.");

        Assert.assertEquals(
                productsPage.getReviewSuccessMessage(),
                "Thank you for your review.",
                "[TC-EP2-91 | epic2 | products] Review confirmation message did not match expected at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 28, groups = {"epic2", "products"})
    public void tcEP2_17_searchWithLeadingAndTrailingSpaces() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct("  " + BLUE_TOP + "  ");

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-17 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[TC-EP2-17 | epic2 | products] Expected '" + BLUE_TOP + "' when searching with leading/trailing spaces at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 29, groups = {"epic2", "products"})
    public void tcEP2_19_verifyResultsMatchKeywordDress() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(SEARCH_DRESS);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-19 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                names.isEmpty(),
                "[TC-EP2-19 | epic2 | products] Expected Dress search results at URL: " + driver.getCurrentUrl()
        );
        boolean allMatchDress = names.stream().allMatch(n -> n.toLowerCase().contains("dress"));
        Assert.assertTrue(
                allMatchDress,
                "[TC-EP2-19 | epic2 | products] Found product not matching 'Dress' (" + names + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 30, groups = {"epic2", "products"})
    public void tcEP2_21_searchWithEmptySearchBox() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.enterSearchKeyword("");
        productsPage.clickSearchButtonWithoutHeadingWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[TC-EP2-21 | epic2 | products] Expected prompt message asking user to enter a product name for empty search at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 31, groups = {"epic2", "products"})
    public void tcEP2_22_searchWithSpacesOnly() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.enterSearchKeyword("   ");
        productsPage.clickSearchButtonWithoutHeadingWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[TC-EP2-22 | epic2 | products] Expected 'Enter a valid input' prompt message for spaces-only search at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 32, groups = {"epic2", "products"})
    public void tcEP2_41_filterProductsByKidsDress() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Kids", "/category_products/4", "KIDS - DRESS PRODUCTS");

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertFalse(
                names.isEmpty(),
                "[TC-EP2-41 | epic2 | products] Expected products under Kids > Dress at URL: " + driver.getCurrentUrl()
        );
        boolean allDress = names.stream().allMatch(n -> n.toLowerCase().contains("dress"));
        Assert.assertTrue(
                allDress,
                "[TC-EP2-41 | epic2 | products] Found non-dress product under KIDS - DRESS PRODUCTS (" + names + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 33, groups = {"epic2", "products"})
    public void tcEP2_69_searchProductUsingEnterKey() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProductUsingEnterKey(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[TC-EP2-69 | epic2 | products] Pressing Enter did not display SEARCHED PRODUCTS at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[TC-EP2-69 | epic2 | products] Expected '" + BLUE_TOP + "' after pressing Enter at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 34, groups = {"epic2", "products"})
    public void tcEP2_86_addProductWithQuantityZero() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("0");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertFalse(
                productsPage.isCartModalVisible(),
                "[TC-EP2-86 | epic2 | products] Product should not be added to cart with quantity 0 at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 35, groups = {"epic2", "products"})
    public void tcEP2_87_addProductWithNegativeQuantity() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("-1");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertFalse(
                productsPage.isCartModalVisible(),
                "[TC-EP2-87 | epic2 | products] Product should not be added to cart with negative quantity at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 36, groups = {"epic2", "products"})
    public void tcEP2_88_addProductWithEmptyQuantity() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[TC-EP2-88 | epic2 | products] Expected prompt message asking user to enter a valid quantity (at least 1) at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 37, groups = {"epic2", "products"})
    public void tcEP2_107_submitReviewWithScriptTagsInNameField() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.submitProductReview("<script>alert('XSS')</script>", "reviewer@example.com", "Great item.");

        Assert.assertNotEquals(
                productsPage.getReviewSuccessMessage(),
                "Thank you for your review.",
                "[TC-EP2-107 | epic2 | products] Review with script tag in name should not show success confirmation at URL: " + driver.getCurrentUrl()
        );
    }
}
