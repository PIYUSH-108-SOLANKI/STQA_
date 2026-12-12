# Requirement Traceability Matrix — Magento Luma STQA

These requirements were derived from B.Tech CSE Semester V Problem Statement 15 and the implemented guest testing scope. They are academic project requirements.

## Scenario coverage

All ten planned scenarios have linked evidence. The seven functional scenarios ran on the live Magento demo in headless Chrome. The three JMeter plans used the local Python fixture at `127.0.0.1:8765`, producing 40 successful samples and 0% errors. Magento server performance remains unmeasured.

[Excel-ready CSV](traceability-matrix.csv) · [Selenium TestNG results](../evidence/selenium/testng-results.xml) · [Selenium Extent report](../evidence/selenium/extent-report.html) · [Cypress sorted listing](../evidence/cypress/sorted-pants.png)

| Requirement ID | Requirement description | Test scenario ID | Testing tool | Expected result | Actual result | Execution status | Execution environment | Evidence path |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| REQ-01 | Find a known catalog product | SEL-01 | Selenium / TestNG | Query heading and Radiant Tee result | Both appeared | Passed | Live Magento demo | [Results screenshot](../evidence/selenium/screenshots/verifyProductSearch.png) |
| REQ-02 | Open the Pants listing from Home | SEL-02 | Selenium / TestNG | Pants heading and a named card | Both displayed | Passed | Live Magento demo | [Listing screenshot](../evidence/selenium/screenshots/verifyPantsListing.png) |
| REQ-03 | Display selected product details | SEL-03 | Selenium / TestNG | Matching name and visible price, SKU, and description | Name matched and all fields were visible | Passed | Live Magento demo | [Product screenshot](../evidence/selenium/screenshots/verifyProductDetails.png) |
| REQ-04 | Add a valid item to a guest cart | SEL-04 | Selenium / TestNG | Success message and selected item at quantity 1 | Both verified | Passed | Live Magento demo | [Cart screenshot](../evidence/selenium/screenshots/verifyAddProductToCart.png) |
| REQ-05 | Update quantity and recalculate subtotal | SEL-05 | Selenium / TestNG | Saved quantity 2 and line subtotal equals twice unit price | Quantity and subtotal matched | Passed | Live Magento demo | [Updated cart screenshot](../evidence/selenium/screenshots/verifyCartQuantityAndSubtotal.png) |
| REQ-06 | Remove the final guest cart item | SEL-06 | Selenium / TestNG | Empty-cart message and zero item rows | Both verified | Passed | Live Magento demo | [Empty cart screenshot](../evidence/selenium/screenshots/verifyGuestCartProductRemoval.png) |
| REQ-07 | Sort the visible Pants listing by selling price | CYP-01 | Cypress | Price ascending with at least two numeric prices and ties allowed | 12 cards in ascending price order | Passed | Live Magento demo | [Cypress JUnit XML](../evidence/cypress/junit.xml) |
| REQ-08 | Validate the homepage and Pants browsing load plan | JM-01 | JMeter | HTTP 200 and expected markers on both pages | 20 successful samples, 0% errors | Validated locally | Local Python fixture | [JM-01 statistics](../evidence/jmeter/jm-01/statistics.json) |
| REQ-09 | Validate the product search load plan | JM-02 | JMeter | HTTP 200 with search heading and Radiant Tee result link | 10 successful samples, 0% errors | Validated locally | Local Python fixture | [JM-02 statistics](../evidence/jmeter/jm-02/statistics.json) |
| REQ-10 | Validate the product details load plan | JM-03 | JMeter | HTTP 200 with Radiant Tee name and SKU WS12 | 10 successful samples, 0% errors | Validated locally | Local Python fixture | [JM-03 statistics](../evidence/jmeter/jm-03/statistics.json) |

## Mandatory college deliverables

| # | Deliverable | Implementation and evidence | Status |
| --- | --- | --- | --- |
| 1 | Selenium POM and six automated scenarios | [Page objects](../src/test/java/stqa/pages/), [test classes](../src/test/java/stqa/tests/), [TestNG suite](../testng.xml) | Complete |
| 2 | One Cypress scenario | [CYP-01 spec](../cypress-tests/cypress/e2e/price-sorting.cy.js), [JUnit XML](../evidence/cypress/junit.xml) | Complete |
| 3 | Three JMeter load test scenarios | [JM-01 plan](../jmeter/jm-01-home-category.jmx), [JM-02 plan](../jmeter/jm-02-product-search.jmx), [JM-03 plan](../jmeter/jm-03-product-details.jmx) | Complete, locally validated |
| 4 | Extent Reports | [TestNG reporting listener](../src/test/java/stqa/support/ReportingListener.java), [Spark HTML report](../evidence/selenium/extent-report.html) | Complete |
| 5 | Screenshots and logging | [Screenshot utility](../src/test/java/stqa/support/ScreenshotCapture.java), [Log4j2 config](../src/test/resources/log4j2-test.xml), [Selenium screenshots](../evidence/selenium/screenshots/), [automation log](../evidence/selenium/automation.log) | Complete |
| 6 | Defect Report | [Defect Report](defect-report.md) | Complete |
| 7 | Requirement Traceability Matrix | This matrix and its [CSV](traceability-matrix.csv) | Complete |
| 8 | Jenkins pipeline | [Jenkinsfile](../Jenkinsfile), [Build #5 console](../evidence/jenkins/build-5.log), [Selected build evidence](../evidence/README.md) | Complete, verified end to end |

The scenario results above describe the standalone runs. Jenkins Build #5 also passed all seven functional cases and all 40 localhost JMeter samples. The [evidence index](../evidence/README.md) describes the saved CI evidence.
