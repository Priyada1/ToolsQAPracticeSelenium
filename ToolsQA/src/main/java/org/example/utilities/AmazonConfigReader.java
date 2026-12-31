package org.example.utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class AmazonConfigReader {

    private static Properties properties;
    private static final String CONFIG_FILE_PATH = "config/amazon-config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(CONFIG_FILE_PATH)) {
            properties.load(fileInputStream);
        } catch (IOException e) {
            throw new RuntimeException("Could not load Amazon config file: " + CONFIG_FILE_PATH, e);
        }
    }

    private static String getRequiredProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("Missing required property '" + key + "' in " + CONFIG_FILE_PATH);
        }
        return value.trim();
    }

    public static String getAmazonBaseUrl() {
        return getRequiredProperty("amazonBaseUrl");
    }

    public static String getBrowser() {
        return getRequiredProperty("browser");
    }

    public static int getTimeout() {
        return Integer.parseInt(getRequiredProperty("timeout"));
    }

    public static int getImplicitWait() {
        return Integer.parseInt(getRequiredProperty("implicitWait"));
    }

    public static int getPageLoadTimeout() {
        return Integer.parseInt(getRequiredProperty("pageLoadTimeout"));
    }
}
