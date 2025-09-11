package com.primrose.httpserver.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility class for loading configuration properties
 * from {@code application.properties}.
 *
 * <p>This class provides static methods to fetch
 * typed values (int, String, boolean) with optional defaults.</p>
 */
public class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            } else {
                System.err.println("application.properties not found, using defaults.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Fetch a property as a string.
     *
     * @param key property key
     * @param defaultValue default value if key not found
     * @return property value
     */
    public static String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Fetch a property as an integer.
     *
     * @param key property key
     * @param defaultValue default value if key not found or invalid
     * @return property value
     */
    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Fetch a property as a boolean.
     *
     * @param key property key
     * @param defaultValue default value if key not found
     * @return property value
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }
}
