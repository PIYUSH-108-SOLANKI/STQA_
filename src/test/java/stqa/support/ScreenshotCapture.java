package stqa.support;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotCapture {
    private ScreenshotCapture() {
    }

    public static String save(WebDriver driver, Path reportDirectory, String fileName) throws IOException {
        Path image = reportDirectory.resolve("screenshots").resolve(fileName);
        Files.createDirectories(image.getParent());
        Files.write(image, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        // Spark resolves this path from the HTML report's folder.
        return reportDirectory.relativize(image).toString().replace(File.separatorChar, '/');
    }
}
