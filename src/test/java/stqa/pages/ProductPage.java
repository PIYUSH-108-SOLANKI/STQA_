package stqa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class ProductPage extends BasePage {
    private static final By NAME = By.cssSelector(".catalog-product-view h1 [data-ui-id='page-title-wrapper']");
    private static final By PRICE = By.cssSelector(".product-info-main [data-price-type='finalPrice'] .price");
    private static final By SKU = By.cssSelector(".product-info-main .product.attribute.sku .value");
    private static final By DESCRIPTION = By.cssSelector("#description .value");
    private static final By MEDIUM = By.cssSelector(".swatch-attribute.size [data-option-label='M']:not(.disabled)");
    private static final By BLUE = By.cssSelector(".swatch-attribute.color [data-option-label='Blue']:not(.disabled)");
    private static final By QUANTITY = By.id("qty");
    private static final By ADD_TO_CART = By.id("product-addtocart-button");
    private static final By CART_SUCCESS = By.cssSelector("[data-ui-id='message-success']");
    private static final By CART_SUCCESS_LINK = By.cssSelector("[data-ui-id='message-success'] a[href*='/checkout/cart/']");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public String productName() {
        // This heading is scoped to the product view, so it also confirms navigation.
        return visibleText(NAME);
    }

    public String price() {
        return visibleText(PRICE);
    }

    public String sku() {
        return visibleText(SKU);
    }

    public String description() {
        return visibleText(DESCRIPTION);
    }

    public void selectMediumBlue() {
        log.info("event=variant_select size=M color=Blue");
        wait.until(ExpectedConditions.elementToBeClickable(MEDIUM)).click();
        wait.until(ExpectedConditions.elementToBeClickable(BLUE)).click();
    }

    public void addToCart(int quantity) {
        log.info("event=add_to_cart quantity={}", quantity);
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(QUANTITY));
        input.clear();
        input.sendKeys(Integer.toString(quantity));
        wait.until(ExpectedConditions.elementToBeClickable(ADD_TO_CART)).click();
    }

    public String addToCartMessage() {
        return visibleText(CART_SUCCESS);
    }

    public CartPage openCartFromConfirmation() {
        log.info("event=cart_open");
        wait.until(ExpectedConditions.elementToBeClickable(CART_SUCCESS_LINK)).click();
        return new CartPage(driver);
    }
}
