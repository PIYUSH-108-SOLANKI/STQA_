# Magento E-commerce Automation Testing

An academic STQA project (Semester V, Problem Statement 15) covering search, catalog navigation, product details and guest cart workflows on the [Magento Luma demo](https://demo.mage-os.org/).

| Area | Stack |
| --- | --- |
| Browser automation | Java 21, Maven, Selenium 4.54.0, TestNG 7.11.0, headless Chrome |
| JavaScript end-to-end test | Node.js 24, Cypress 16.5.1 |
| HTTP test plans | Apache JMeter 5.6.3, Python loopback fixture |
| Reports and CI | Extent Reports 5.1.2, Log4j 2.26.1, JUnit XML, Jenkins LTS 2.555.3 |

## Architecture

```mermaid
flowchart LR
    CI[Jenkins testing pipeline] --> M[Maven and TestNG]
    M --> T[Test methods and assertions]
    T --> P[Selenium page objects]
    P --> L[Live Magento demo]
    M --> R[Extent report and logs]
    CI --> C[Cypress test]
    C --> L
    CI --> J[Optional JMeter plans]
    J --> F[Local Python fixture]
    CI --> A[Published test results and archived evidence]
```

Page objects hold locators and browser actions. TestNG tests hold the assertions and run in separate guest sessions. A listener captures screenshots before teardown. Jenkins orchestrates the test tools and archives their outputs in an isolated workspace.

## Scenarios and verified results

| ID | Coverage | Result |
| --- | --- | --- |
| SEL-01 | Search for Radiant Tee | Passed |
| SEL-02 | Navigate to Pants from the home page | Passed |
| SEL-03 | Verify product details | Passed |
| SEL-04 | Add a configurable product to the cart | Passed |
| SEL-05 | Update cart quantity and verify the line subtotal | Passed |
| SEL-06 | Remove the last guest cart item | Passed |
| CYP-01 | Sort displayed selling prices on the Pants listing | Passed |
| JM-01 | Check home and Pants responses | 20/20 local samples |
| JM-02 | Check product search responses | 10/10 local samples |
| JM-03 | Check product details responses | 10/10 local samples |

**Jenkins Build #5 finished SUCCESS** with 6 Selenium tests, 1 Cypress test and 40 successful localhost samples. Jenkins published seven functional results with zero failures. JMeter measurements apply only to the local Python fixture. [Build #5 console excerpt](evidence/jenkins/build-5.log) · [Evidence index](evidence/README.md)

### Screenshots

[Cart quantity and subtotal](evidence/selenium/screenshots/verifyCartQuantityAndSubtotal.png) · [Cypress sorted Pants listing](evidence/cypress/sorted-pants.png) · [Controlled failure capture](evidence/controlled-failure/screenshots/deliberateReportingFailure.png)

<img src="evidence/selenium/screenshots/verifyCartQuantityAndSubtotal.png" alt="Selenium evidence of cart quantity and subtotal verification" width="720">

## Run locally

Use Java 21, Maven, Node.js 24 with npm, Google Chrome, Python 3 and JMeter 5.6.3. Put the tools on PATH, or supply an absolute JMeter executable path with `JMETER_BIN`. Run from the repository root.

```sh
mvn -B -ntp test
(cd cypress-tests && npm ci && npm test)
```

For JMeter, start the loopback fixture in one terminal, then use the runner in another. Use a fresh run label for additional runs.

```sh
python3 jmeter/fixture.py
```

```sh
for plan in jm-01 jm-02 jm-03; do
  sh jmeter/run.sh "$plan" local-run || break
done
```

On a Jenkins agent, provide the same tools on PATH and enable Pipeline and JUnit support. Create a sandboxed Pipeline job with `Jenkinsfile` as its inline script. The first build registers parameters and stops at Preparation if the source path is blank. Then select **Build with Parameters** and set `STQA_SOURCE` to the absolute path of a clone visible on the agent. Enable `RUN_JMETER` to run the three plans against localhost. The archived Build #5 evidence is from the original local pipeline, before this copy’s path and tool discovery changes.

## Repository structure

```text
src/test/        Selenium page objects, tests and reporting configuration
cypress-tests/   Cypress spec, configuration and lockfile
jmeter/          JMX plans, Python fixture and runner
docs/            Defect Report, RTM and test cases
evidence/        Selected screenshots, reports and execution records
Jenkinsfile      Sequential testing and artifact publication
```

Selenium writes Extent, TestNG and Log4j2 output under `target/`. Cypress creates screenshots and JUnit XML under `cypress-tests/artifacts/`. JMeter writes each run’s dashboard, JTL and log under `jmeter/results/`. Open the [saved Extent report](evidence/selenium/extent-report.html) locally after cloning to use its interactive view.

[Defect Report](docs/defect-report.md) · [Traceability Matrix](docs/traceability-matrix.md) · [RTM CSV](docs/traceability-matrix.csv) · [Test cases](docs/test-cases.md)

## Limitations

Coverage is limited to selected guest workflows on a shared demo. CYP-01 checks selling-price order on the visible listing page and opts out of decorative page transitions only on its two tested storefront routes. Exception handling and sorting assertions remain active. The public Magento server was never load-tested. The exploratory scope yielded zero confirmed application defects.
