# Defect Report — Magento Luma Demo

| Project information | Details |
| --- | --- |
| Student | Piyush Solanki |
| Course | B.Tech CSE Semester V, Software Testing and Quality Assurance |
| Assignment | Problem Statement 15, Magento Luma Demo — E-commerce |
| Application | [Mage-OS public demo storefront](https://demo.mage-os.org/) |
| Exploratory session | 11 December 2026, guest session in the in-app browser on macOS |
| Confirmed application defects | **0 within the tested scope** |

## Testing scope and method

The review used the saved live Selenium and Cypress results, the local JMeter results, and five manual guest checks on the storefront. The manual checks covered search, product option validation, cart quantity validation, and the empty cart. Checkout, payments, orders, account features, security testing, and live-site performance were outside this scope.

For each exploratory check, the expected user-visible outcome was written against ordinary storefront behavior and compared with the page, message, and cart state. An application defect would require a reproducible mismatch and supporting evidence, such as the affected URL, exact message, or screenshot. A defect's severity describes its user impact. Its priority describes the urgency of fixing it.

## Exploratory observations

| Check | Steps and expected result | Actual observation |
| --- | --- | --- |
| EXP-01 · Nonexistent product | Search for `zzqvnonexistent5713`. Expect a no-results state and no product cards. | The search results heading showed the query. The page displayed “Your search returned no results.” and zero product cards. |
| EXP-02 · Empty search | Leave the home-page search blank and press Enter. Expect the empty query to be blocked. | The Search button was disabled. Enter kept the browser on the home page. |
| EXP-03 · Missing product options | Open Radiant Tee and click Add to Cart with size and color unselected. Expect both required options to be validated and the cart to stay empty. | Two “This is a required field.” messages appeared. The Shopping Cart page had zero product rows. |
| EXP-04 · Invalid and boundary quantities | Add one Medium Blue Radiant Tee. In Shopping Cart, try `-1`, then `0`, using Update Shopping Cart after each change. Expect the saved quantity and subtotal to stay unchanged. | The number input blocked `-1` with a minimum-value message. At `0` the storefront showed “Please enter a number greater than 0 in this field.” The saved quantity stayed at `1` and the line subtotal stayed at `$22.00` in both checks. |
| EXP-05 · Empty cart | Remove the disposable item from the Shopping Cart page. Expect an empty-cart message and zero rows. | The page showed “You have no items in your shopping cart.” and zero product rows. |

## Confirmed defect register

No confirmed application defects were identified. The register has zero entries. The fields below are available for future confirmed findings.

| Defect ID | Title | Module | Reproduction steps | Expected result | Actual result | Severity | Priority | Status | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |

## Automation issues, environment, and controlled checks

| Item | Classification and outcome | Evidence |
| --- | --- | --- |
| SEL-01 search submission timeout | Resolved automation timing issue. The page object now waits for Magento’s search widget and clicks the enabled Search button. The final regression passed all six cases. | [Initial screenshot](../evidence/selenium/search-timeout.png), [final TestNG results](../evidence/selenium/testng-results.xml) |
| Terminal DNS during environment setup | Environment limitation. The sandboxed terminal could not resolve the site or Maven Central. An approved normal-network run reached both over HTTPS. | Phase 2 connectivity observation |
| Reporting failure probe | A temporary assertion failed deliberately on a local HTML fixture to verify screenshot capture and reporting. The probe was removed from the test source. | [Separate report](../evidence/controlled-failure/extent-report.html), [failure screenshot](../evidence/controlled-failure/screenshots/deliberateReportingFailure.png) |
| JMeter assertion probes | Separate fixture responses with missing markers and HTTP 201 produced the expected assertion failures. | [JM-01 content](../evidence/jmeter/assertion-checks/jm-01-missing-content.jtl), [JM-02 content](../evidence/jmeter/assertion-checks/jm-02-missing-content.jtl), [JM-03 content](../evidence/jmeter/assertion-checks/jm-03-missing-content.jtl), [HTTP status](../evidence/jmeter/assertion-checks/jm-01-unexpected-201.jtl) |

## Jenkins execution observations

Build #2 timed out waiting for the Search button to become enabled in SEL-01. Builds #3, #4 and #5 passed that case with the same assertions. CYP-01 reported a view-transition rejection in headless Chrome in builds #1 and #3 and in bundled Electron in build #4. CYP-01 passed independently and in Build #5 after the test opted out of decorative cross-document animation on the two tested storefront routes. The earlier CI failures do not establish a user-facing defect in a normal guest session. [Build #4 Cypress XML](../evidence/jenkins/build-4-cypress.xml) · [Build #5 Cypress XML](../evidence/jenkins/build-5-cypress.xml)

## Limitations and conclusion

The exploratory session covered a small set of guest flows on a shared demo with a changing catalog. It did not establish coverage for other variants, account flows, or other browsers. JMeter’s 40 successful samples validate the plans against a local Python fixture. Actual Magento performance remains unmeasured. The reviewed evidence and the five manual checks identified **zero confirmed Magento application defects within the tested scope**.
