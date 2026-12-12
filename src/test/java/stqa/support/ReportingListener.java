package stqa.support;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Date;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IExecutionListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public final class ReportingListener implements IExecutionListener, IInvokedMethodListener, ITestListener {
    private static final Logger LOG = LogManager.getLogger(ReportingListener.class);
    private static final String SCREENSHOT_PATH = "screenshotPath";
    private final Path reportDirectory = Path.of(System.getProperty("stqa.reportDir", "target/reports"));
    private final ExtentReports report = new ExtentReports();

    @Override
    public void onExecutionStart() {
        ExtentSparkReporter spark = new ExtentSparkReporter(reportDirectory.resolve("extent-report.html").toFile());
        spark.config().setDocumentTitle("Magento Luma STQA Results");
        spark.config().setReportName("Magento Luma Selenium Regression");
        report.attachReporter(spark);
        report.setSystemInfo("Operating system", System.getProperty("os.name") + " "
                + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")");
        report.setSystemInfo("Java", System.getProperty("java.version"));
        try {
            TestConfig config = TestConfig.load();
            report.setSystemInfo("Browser", config.headless() ? "Chrome (headless)" : "Chrome (headed)");
            report.setSystemInfo("Target URL", config.baseUrl());
        } catch (RuntimeException exception) {
            // Let TestNG report browser setup failures through its normal callbacks.
            LOG.warn("event=report_environment_unavailable type={}", exception.getClass().getSimpleName());
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        // TestNG calls this for the test body before BaseTest's browser teardown.
        if (!method.isTestMethod() || result.getStatus() == ITestResult.SKIP
                || !(result.getInstance() instanceof BaseTest test) || test.driver == null) {
            return;
        }

        String fileName = result.getMethod().getMethodName() + ".png";
        try {
            result.setAttribute(SCREENSHOT_PATH, ScreenshotCapture.save(test.driver, reportDirectory, fileName));
            LOG.info("event=screenshot_saved method={} file={}", result.getName(), fileName);
        } catch (IOException | RuntimeException exception) {
            // Preserve the original test result even when Chrome cannot supply a screenshot.
            LOG.warn("event=screenshot_unavailable method={} type={}", result.getName(), exception.getClass().getSimpleName());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, Status.PASS);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        record(result, Status.FAIL);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, Status.SKIP);
    }

    @Override
    public void onExecutionFinish() {
        report.flush();
        LOG.info("event=report_written file={}", reportDirectory.resolve("extent-report.html"));
    }

    private void record(ITestResult result, Status status) {
        String description = result.getMethod().getDescription();
        String name = description == null || description.isBlank() ? result.getName() : description;
        ExtentTest entry = report.createTest(name);
        long duration = result.getEndMillis() - result.getStartMillis();
        entry.log(status, status + " | Duration " + duration + " ms" + reason(result.getThrowable()));

        if (result.getAttribute(SCREENSHOT_PATH) instanceof String path) {
            try {
                String caption = status == Status.FAIL ? "Browser at failure" : "Final browser state";
                entry.info(caption, MediaEntityBuilder.createScreenCaptureFromPath(path).build());
            } catch (RuntimeException exception) {
                LOG.warn("event=screenshot_attachment_unavailable method={} type={}", result.getName(),
                        exception.getClass().getSimpleName());
            }
        }
        // Extent updates its clock as logs are added. Use TestNG's test-body times in the final entry.
        entry.getModel().setStartTime(new Date(result.getStartMillis()));
        entry.getModel().setEndTime(new Date(result.getEndMillis()));
        LOG.info("event=test_result test=\"{}\" status={} duration_ms={}", name, status, duration);
    }

    private String reason(Throwable throwable) {
        if (throwable == null) {
            return "";
        }
        String message = throwable.getMessage();
        // The first nonblank line contains the reason without Selenium's session diagnostics.
        String summary = message == null ? "" : message.lines().map(String::strip)
                .filter(line -> !line.isBlank()).findFirst().orElse("");
        return " | " + throwable.getClass().getSimpleName() + (summary.isBlank() ? "" : ": " + summary);
    }
}
