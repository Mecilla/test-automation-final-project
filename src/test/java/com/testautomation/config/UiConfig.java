package com.testautomation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class UiConfig {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input =
                UiConfig.class.getResourceAsStream("/ui.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                    "ui.properties not found");
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                "Cannot load UI configuration", e);
        }
    }

    private UiConfig() {
    }

    private static String get(String key) {
        return System.getProperty(
            key, PROPERTIES.getProperty(key));
    }

    public static String baseUrl() {
        return get("ui.baseUrl");
    }

    public static String browser() {
        return get("ui.browser");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("ui.headless"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("ui.timeoutSeconds"));
    }
}
