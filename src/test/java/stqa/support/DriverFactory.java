package stqa.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver createChrome(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,900");
        if (headless) {
            options.addArguments("--headless");
        }

        // Selenium Manager finds a driver for the installed Chrome.
        return new ChromeDriver(options);
    }
}
