package stqa.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class SearchResultsPage extends BasePage {
    private static final By HEADING = By.cssSelector(".catalogsearch-result-index h1 .base");
    private static final By PRODUCTS = By.cssSelector(".products a.product-item-link");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visibleText(HEADING);
    }

    public List<String> productNames() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(PRODUCTS)).stream()
                .map(WebElement::getText)
                .map(String::strip)
                .toList();
    }
}
