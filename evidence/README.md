# Selected execution evidence

These records come from the verified project runs. The console excerpt retains the relevant lines from Jenkins Build #5 and omits machine-specific output. Images are actual captures. The offline Extent assets were copied from the original evidence bundle.

| Area | Evidence |
| --- | --- |
| Selenium | [Extent report](selenium/extent-report.html) · [TestNG XML](selenium/testng-results.xml) · [automation log](selenium/automation.log) · [screenshots](selenium/screenshots/) |
| Cypress | [Standalone JUnit XML](cypress/junit.xml) · [sorted listing](cypress/sorted-pants.png) |
| Local JMeter | [JM-01](jmeter/jm-01/) · [JM-02](jmeter/jm-02/) · [JM-03](jmeter/jm-03/) · [intentional assertion failures](jmeter/assertion-checks/) |
| Jenkins | [Build #5 successful console excerpt](jenkins/build-5.log) · [Build #5 Cypress result](jenkins/build-5-cypress.xml) · [Build #4 Cypress failure](jenkins/build-4-cypress.xml) |
| Controlled reporting check | [Intentional-failure report](controlled-failure/extent-report.html) · [screenshot](controlled-failure/screenshots/deliberateReportingFailure.png) |

JMeter statistics and JTL records represent loopback fixture traffic only. Build #5 verified the original local CI configuration. The portfolio copy makes source and tool paths configurable and retains the same scenarios and assertions.
