package stqa.tests;

import org.testng.annotations.Test;

import stqa.pages.HomePage;
import stqa.pages.ProductPage;
import stqa.support.BaseTest;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public final class ProductDetailsTest extends BaseTest {
    @Test(description = "SEL-03: Verify product details for an item selected from the home page")
    public void verifyProductDetails() {
        String selectedProduct = "Radiant Tee";
        HomePage homePage = new HomePage(driver);
        homePage.open(config.baseUrl());
        ProductPage productPage = homePage.openProduct(selectedProduct);

        assertEquals(productPage.productName(), selectedProduct, "Product heading should match the selected item");
        // Check displayed values without assuming a fixed catalog price, SKU, or description.
        assertFalse(productPage.price().isBlank(), "Product price should be displayed");
        assertFalse(productPage.sku().isBlank(), "Product SKU should be displayed");
        assertFalse(productPage.description().isBlank(), "Product description should be displayed");
    }
}
