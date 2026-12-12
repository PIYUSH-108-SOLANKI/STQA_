package stqa.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CartPage extends BasePage {
    private static final By HEADING = By.cssSelector("h1 .base");
    private static final By ROWS = By.cssSelector("#shopping-cart-table tbody.cart.item");
    private static final By PRODUCT_NAME = By.cssSelector(".product-item-name a");
    private static final By QUANTITY = By.cssSelector("input[data-role='cart-item-qty']");
    private static final By UNIT_PRICE = By.cssSelector(".col.price .price");
    private static final By LINE_SUBTOTAL = By.cssSelector(".col.subtotal .price");
    private static final By UPDATE = By.cssSelector("button[data-cart-item-update]");
    private static final By REMOVE = By.cssSelector("a.action-delete");
    private static final By EMPTY_MESSAGE = By.cssSelector(".cart-empty p");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public String heading() {
        return visibleText(HEADING);
    }

    public List<String> productNames() {
        return driver.findElements(ROWS).stream().map(this::productName).toList();
    }

    public int quantity(String product) {
        return Integer.parseInt(rowFor(product).findElement(QUANTITY).getDomProperty("value"));
    }

    public String unitPrice(String product) {
        return rowFor(product).findElement(UNIT_PRICE).getText().strip();
    }

    public String lineSubtotal(String product) {
        return rowFor(product).findElement(LINE_SUBTOTAL).getText().strip();
    }

    public void updateQuantity(String product, int quantity) {
        log.info("event=cart_quantity_update quantity={}", quantity);
        String newQuantity = Integer.toString(quantity);
        WebElement input = rowFor(product).findElement(QUANTITY);
        input.clear();
        input.sendKeys(newQuantity);
        wait.until(ExpectedConditions.elementToBeClickable(UPDATE)).click();

        // The input value changes while typing. Magento's saved quantity changes after submission.
        wait.withMessage("Waiting for the cart to save quantity " + newQuantity + " for " + product)
                .until(ExpectedConditions.refreshed(browser -> browser.findElements(ROWS).stream()
                        .filter(row -> productName(row).equals(product))
                        .anyMatch(row -> newQuantity.equals(row.findElement(QUANTITY).getDomAttribute("data-item-qty")))));
    }

    public void removeProduct(String product) {
        log.info("event=cart_item_remove");
        WebElement row = rowFor(product);
        wait.until(ExpectedConditions.elementToBeClickable(row.findElement(REMOVE))).click();
        wait.until(ExpectedConditions.stalenessOf(row));
    }

    public String emptyMessage() {
        return visibleText(EMPTY_MESSAGE);
    }

    private WebElement rowFor(String product) {
        return driver.findElements(ROWS).stream()
                .filter(row -> productName(row).equals(product))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Product missing from the cart: " + product));
    }

    private String productName(WebElement row) {
        return row.findElement(PRODUCT_NAME).getText().strip();
    }
}
