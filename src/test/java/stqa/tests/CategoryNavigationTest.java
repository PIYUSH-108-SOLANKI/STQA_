package stqa.tests;

import org.testng.annotations.Test;

import stqa.pages.CategoryPage;
import stqa.pages.HomePage;
import stqa.support.BaseTest;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public final class CategoryNavigationTest extends BaseTest {
    @Test(description = "SEL-02: Navigate to the Pants listing from the home page")
    public void verifyPantsListing() {
        HomePage homePage = new HomePage(driver);
        homePage.open(config.baseUrl());
        CategoryPage pants = homePage.openPantsListing();

        assertEquals(pants.heading(), "Pants", "The Pants listing should open");
        assertFalse(pants.firstProductName().isBlank(), "The listing should show at least one named product card");
    }
}
