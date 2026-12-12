package stqa.tests;

import org.testng.annotations.Test;

import stqa.pages.HomePage;
import stqa.pages.SearchResultsPage;
import stqa.support.BaseTest;

import static org.testng.Assert.assertTrue;

public final class SearchTest extends BaseTest {
    @Test(description = "SEL-01: Find a known product using storefront search")
    public void verifyProductSearch() {
        String keyword = "Radiant Tee";
        HomePage homePage = new HomePage(driver);
        homePage.open(config.baseUrl());
        SearchResultsPage results = homePage.searchFor(keyword);

        String heading = results.heading();
        assertTrue(heading.startsWith("Search results") && heading.contains(keyword),
                "The results heading should identify the query: " + heading);
        assertTrue(results.productNames().contains(keyword), "The expected product should appear in the results");
    }
}
