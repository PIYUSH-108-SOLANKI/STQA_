package stqa.support;

import java.lang.reflect.Method;
import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {
    private static final Logger LOG = LogManager.getLogger(BaseTest.class);
    protected WebDriver driver;
    protected TestConfig config;

    @BeforeMethod
    public void startBrowser(Method method) {
        LOG.info("event=test_start method={}", method.getName());
        config = TestConfig.load();
        LOG.info("event=browser_initializing browser=Chrome headless={}", config.headless());
        driver = DriverFactory.createChrome(config.headless());
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        LOG.info("event=browser_ready browser=Chrome");
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            // quit() closes every window in this test's browser session.
            try {
                driver.quit();
                LOG.info("event=browser_closed browser=Chrome");
            } finally {
                driver = null;
            }
        }
    }
}
