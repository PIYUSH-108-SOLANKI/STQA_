package stqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class HomePage extends BasePage {
    private static final By SEARCH = By.cssSelector("#search[role='combobox']");
    private static final By SEARCH_BUTTON = By.cssSelector("#search_mini_form button[type='submit']");
    private static final By SHOP_PANTS = By.cssSelector("a.home-pants");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        log.info("event=home_open");
        driver.get(baseUrl);
    }

    public ProductPage openProduct(String productName) {
        log.info("event=product_open");
        // The card image and product name link to the same page. Match the name link.
        By productLink = By.linkText(productName);
        wait.until(ExpectedConditions.elementToBeClickable(productLink)).click();
        return new ProductPage(driver);
    }

    public SearchResultsPage searchFor(String keyword) {
        log.info("event=search_submit");
        // Magento adds the combobox role when its search widget is ready to receive input.
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH)).sendKeys(keyword);
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BUTTON)).click();
        return new SearchResultsPage(driver);
    }

    public CategoryPage openPantsListing() {
        log.info("event=pants_listing_open");
        wait.until(ExpectedConditions.elementToBeClickable(SHOP_PANTS)).click();
        return new CategoryPage(driver);
    }
}
