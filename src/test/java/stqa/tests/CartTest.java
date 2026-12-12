package stqa.tests;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.List;
import java.util.Locale;

import org.testng.annotations.Test;

import stqa.pages.CartPage;
import stqa.pages.HomePage;
import stqa.pages.ProductPage;
import stqa.support.BaseTest;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class CartTest extends BaseTest {
    private static final String PRODUCT = "Radiant Tee";

    @Test(description = "SEL-04: Add one selected product to the guest cart")
    public void verifyAddProductToCart() {
        ProductPage product = addOneProduct();
        String confirmation = product.addToCartMessage();
        assertTrue(confirmation.contains("You added " + PRODUCT), "Unexpected add confirmation: " + confirmation);

        CartPage cart = product.openCartFromConfirmation();
        assertEquals(cart.heading(), "Shopping Cart", "The shopping cart should open");
        assertEquals(cart.productNames(), List.of(PRODUCT), "The guest cart should contain the selected product only");
        assertEquals(cart.quantity(PRODUCT), 1, "The selected product should have quantity one");
    }

    @Test(description = "SEL-05: Update the guest cart quantity and verify its line subtotal")
    public void verifyCartQuantityAndSubtotal() {
        CartPage cart = addOneProduct().openCartFromConfirmation();
        assertEquals(cart.quantity(PRODUCT), 1, "The initial quantity should be one");
        BigDecimal unitPrice = parseUsd(cart.unitPrice(PRODUCT));

        cart.updateQuantity(PRODUCT, 2);

        assertEquals(cart.quantity(PRODUCT), 2, "The updated quantity should be two");
        BigDecimal expectedSubtotal = unitPrice.multiply(BigDecimal.valueOf(2));
        BigDecimal actualSubtotal = parseUsd(cart.lineSubtotal(PRODUCT));
        assertEquals(actualSubtotal.compareTo(expectedSubtotal), 0,
                "Line subtotal should be " + expectedSubtotal + " but displayed " + actualSubtotal);
    }

    @Test(description = "SEL-06: Remove the only product from a guest cart")
    public void verifyGuestCartProductRemoval() {
        CartPage cart = addOneProduct().openCartFromConfirmation();
        assertEquals(cart.productNames(), List.of(PRODUCT), "The selected product should be present before removal");

        cart.removeProduct(PRODUCT);

        assertEquals(cart.emptyMessage(), "You have no items in your shopping cart.",
                "The store should show the empty cart message");
        assertTrue(cart.productNames().isEmpty(), "The removed product should no longer appear in the cart");
    }

    private ProductPage addOneProduct() {
        // Each test starts a new browser and creates its own cart precondition.
        HomePage home = new HomePage(driver);
        home.open(config.baseUrl());
        ProductPage product = home.openProduct(PRODUCT);
        product.selectMediumBlue();
        product.addToCart(1);
        return product;
    }

    private BigDecimal parseUsd(String displayedPrice) {
        DecimalFormat formatter = (DecimalFormat) NumberFormat.getCurrencyInstance(Locale.US);
        formatter.setParseBigDecimal(true);
        ParsePosition position = new ParsePosition(0);
        Number value = formatter.parse(displayedPrice, position);
        if (!(value instanceof BigDecimal amount) || position.getIndex() != displayedPrice.length()) {
            throw new IllegalArgumentException("Unexpected USD price format: " + displayedPrice);
        }
        return amount;
    }
}
