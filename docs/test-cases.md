# Test Cases — Magento Luma STQA

Results below come from the saved 11 December 2026 runs. The Selenium and Cypress scenarios exercised the live storefront, and the JMeter plans exercised the local Python fixture.

## Live Magento functional tests

All Selenium cases ran independently in fresh headless Chrome sessions as guests through TestNG and Maven. Cypress used the live storefront in headless Chrome. See the [Selenium report](../evidence/selenium/extent-report.html) and [Cypress JUnit result](../evidence/cypress/junit.xml).

### SEL-01 — Product search

- **Objective:** Find a known catalog product using the storefront search.
- **Preconditions:** The storefront is reachable and Radiant Tee is in the catalog.
- **Steps:** Open the home page. Wait for the search widget, enter `Radiant Tee`, and click the enabled Search button. Read the results heading and the displayed product names.
- **Expected:** The results heading identifies the query and the results include Radiant Tee.
- **Actual and status:** The heading identified the query and the expected product appeared. **Passed.**

### SEL-02 — Category navigation

- **Objective:** Verify that the home-page promotion opens the Pants listing.
- **Preconditions:** The home page displays Shop Pants and the listing has products.
- **Steps:** Open the home page, click Shop Pants, and read the page heading and first visible product name.
- **Expected:** The heading is `Pants` and a visible product card has a nonblank name.
- **Actual and status:** The Pants listing opened and displayed a named product card. **Passed.**

### SEL-03 — Product details verification

- **Objective:** Verify the visible details for the product selected on the home page.
- **Preconditions:** The home page links to Radiant Tee.
- **Steps:** Open the home page, click the Radiant Tee name, and read the product-page heading, price, SKU, and description.
- **Expected:** The heading matches `Radiant Tee`. The displayed price, SKU, and description are nonblank.
- **Actual and status:** The name matched and all three detail fields contained visible text. **Passed.**

### SEL-04 — Add product to cart

- **Objective:** Verify that a valid variant and quantity reach the guest cart.
- **Preconditions:** The guest cart is fresh, and Medium Blue Radiant Tee is available.
- **Steps:** Open Radiant Tee from the home page, select Medium and Blue, set quantity to `1`, and click Add to Cart. Verify the confirmation and follow its shopping-cart link.
- **Expected:** The confirmation names Radiant Tee. The Shopping Cart page contains only that product with quantity `1`.
- **Actual and status:** The confirmation named the tee and the cart had one Radiant Tee line at quantity `1`. **Passed.**

### SEL-05 — Cart quantity and subtotal verification

- **Objective:** Verify that a cart quantity update persists and recalculates the line subtotal.
- **Preconditions:** The test starts with a fresh guest cart and can add Medium Blue Radiant Tee.
- **Steps:** Add one tee and open the cart through the confirmation. Verify the starting quantity and read the displayed unit price. Change the quantity to `2`, submit the update, and wait for the saved quantity. Read the line subtotal.
- **Expected:** The saved quantity is `2` and the displayed line subtotal equals twice the original unit price using `BigDecimal`.
- **Actual and status:** The quantity was saved as `2` and the subtotal matched the calculation. **Passed.**

### SEL-06 — Guest cart product removal

- **Objective:** Verify that removing the only item returns the cart to its empty state.
- **Preconditions:** The test starts with a fresh guest cart and can add Medium Blue Radiant Tee.
- **Steps:** Add one tee, open the cart through the confirmation, verify that the tee is its only product, and click Remove item.
- **Expected:** The empty-cart message is shown and the cart has no product rows.
- **Actual and status:** The message appeared and there were no remaining rows. **Passed.**

### CYP-01 — Product price sorting

- **Objective:** Verify ascending selling-price order on the visible Pants listing page.
- **Preconditions:** Shop Pants opens a listing with at least two visible product cards and a Price sort control.
- **Steps:** Open the home page and follow Shop Pants. Check the Pants heading and visible cards. Select Price, verify the sort request, and switch to ascending if needed. Read one visible selling price per card, validate the currency text and numeric value, and compare adjacent prices. Capture the sorted listing.
- **Expected:** Price is selected and ascending is active. All visible selling prices are numeric and in nondecreasing order, including ties. The original regular-price element is excluded.
- **Actual and status:** The first page showed 12 cards in ascending selling-price order. The screenshot and XML result were saved. **Passed.** [Sorted listing](../evidence/cypress/sorted-pants.png)

## Local JMeter plan validation

The common preconditions were JMeter 5.6.3 on Java 21 and the Python fixture listening at `http://127.0.0.1:8765`. Each plan ran separately in CLI mode with five virtual users, a five-second ramp-up, and two loops per user. The recorded timings apply only to the fixture.

### JM-01 — Homepage and category browsing

- **Objective:** Validate the two sequential browsing requests and their response assertions.
- **Preconditions:** The fixture serves the home page and Pants listing.
- **Steps:** GET `/`. GET `/promotions/pants-all.html`. Check each response's status and page markers.
- **Expected:** Both requests return HTTP 200. The home page contains `Home Page` and the Pants path. The listing contains `Pants` and `product-item-link`.
- **Actual and status:** All 20 samples passed with 0% errors. **Validated locally.** [Recorded statistics](../evidence/jmeter/jm-01/statistics.json)

### JM-02 — Product search performance

- **Objective:** Validate the search request, its encoded query, and response checks under the local workload.
- **Preconditions:** The fixture accepts the observed catalog search path with `q=Radiant Tee`.
- **Steps:** GET `/catalogsearch/result/` with `q=Radiant Tee`. Check the response status, search heading, and matching product link.
- **Expected:** HTTP 200 and response content containing `Search results for:`, `Radiant Tee`, and `radiant-tee.html`.
- **Actual and status:** All 10 samples passed with 0% errors. **Validated locally.** [Recorded statistics](../evidence/jmeter/jm-02/statistics.json)

### JM-03 — Product details performance

- **Objective:** Validate the product details request and identifier checks under the local workload.
- **Preconditions:** The fixture serves the Radiant Tee page with its expected SKU marker.
- **Steps:** GET `/radiant-tee.html`. Check the response status, product name, and SKU.
- **Expected:** HTTP 200 with `Radiant Tee` and `WS12` in the response body.
- **Actual and status:** All 10 samples passed with 0% errors. **Validated locally.** [Recorded statistics](../evidence/jmeter/jm-03/statistics.json)
