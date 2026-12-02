package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Single entry point for configuration. Lookup order:
 * JVM system property, then environment variable ORANGEHRM_&lt;KEY&gt;, then Environment.properties.
 * Nothing in the test classes hard-codes URLs or credentials.
 */
public class DataUtils {

    private static final Properties properties = new Properties();

    static {
        try (InputStream in = DataUtils.class.getClassLoader().getResourceAsStream("Environment.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read Environment.properties", e);
        }
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv("ORANGEHRM_" + key.toUpperCase().replace('.', '_'));
        }
        if (value == null || value.isBlank()) {
            value = properties.getProperty(key);
        }
        if (value == null) {
            throw new IllegalStateException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
