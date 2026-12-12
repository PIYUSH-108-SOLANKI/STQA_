package stqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class CategoryPage extends BasePage {
    private static final By HEADING = By.cssSelector("h1 .base");
    private static final By PRODUCT_CARD_LINK = By.cssSelector(".products a.product-item-link");

    public CategoryPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visibleText(HEADING);
    }

    public String firstProductName() {
        return visibleText(PRODUCT_CARD_LINK);
    }
}
