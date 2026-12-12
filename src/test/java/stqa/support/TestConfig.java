package stqa.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public record TestConfig(String baseUrl, boolean headless) {
    public static TestConfig load() {
        Properties defaults = new Properties();
        try (InputStream stream = TestConfig.class.getResourceAsStream("/test.properties")) {
            if (stream == null) {
                throw new IllegalStateException("Missing test.properties on the test classpath");
            }
            defaults.load(stream);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read test.properties", exception);
        }

        // Maven -D options override the defaults for a single run.
        String baseUrl = System.getProperty("baseUrl", defaults.getProperty("baseUrl")).trim();
        String headless = System.getProperty("headless", defaults.getProperty("headless")).trim();
        if (!headless.equalsIgnoreCase("true") && !headless.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("headless must be true or false");
        }
        return new TestConfig(baseUrl, Boolean.parseBoolean(headless));
    }
}
