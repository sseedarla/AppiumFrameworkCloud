package com.framework.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader - Reads configuration from properties file.
 *
 * HOW IT WORKS:
 * - Loads config.properties once (static block, runs when class first accessed)
 * - get("key") returns the value for that key
 * - Supports ${ENV_VAR} syntax: if a value contains ${VAR}, it checks
 *   system properties first, then environment variables
 * - System properties (-Dkey=value) override properties file values
 *
 * WHY THIS MATTERS:
 * - CI/CD pipelines pass values via -D flags or env vars
 * - Local developers use the properties file defaults
 * - No code changes needed between local and cloud execution
 */
public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try {
            FileInputStream fis = new FileInputStream("src/test/resources/config/config.properties");
            properties.load(fis);
            fis.close();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
        }
    }

    /**
     * Get a configuration value. Priority:
     * 1. System property (-Dkey=value from Maven/CLI)
     * 2. Properties file value (with env variable resolution)
     */
    public static String get(String key) {
        // System properties take highest priority (passed via Maven -D flags)
        String systemProp = System.getProperty(key);
        if (systemProp != null && !systemProp.isEmpty()) {
            return systemProp;
        }

        String value = properties.getProperty(key);
        if (value != null && value.contains("${")) {
            // Resolve environment variable references like ${BROWSERSTACK_USERNAME}
            value = resolveEnvVariables(value);
        }
        return value;
    }

    /**
     * Get with a default fallback value
     */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Get as integer
     */
    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Get as boolean
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value);
    }

    /**
     * Resolves ${ENV_VAR} patterns in a string.
     * Checks system properties first, then environment variables.
     */
    private static String resolveEnvVariables(String value) {
        while (value.contains("${")) {
            int start = value.indexOf("${");
            int end = value.indexOf("}", start);
            if (end == -1) break;

            String varName = value.substring(start + 2, end);
            String resolved = System.getProperty(varName);
            if (resolved == null) {
                resolved = System.getenv(varName);
            }
            if (resolved == null) {
                resolved = "";
            }
            value = value.substring(0, start) + resolved + value.substring(end + 1);
        }
        return value;
    }
}
