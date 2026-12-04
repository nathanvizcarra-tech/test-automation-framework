package com.example.automation.core.helper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;
import java.util.Set;

/**
 * Run-wide default parameters.
 * <p>
 * Values are layered, later sources winning: {@code profiles/default.properties} on the classpath,
 * then environment variables, then JVM system properties ({@code -Dkey=value}).
 */
public final class ParameterHelper {

    private ParameterHelper() {
    }

    private static final class Defaults {
        private static final Properties VALUES = load();

        private static Properties load() {
            Properties merged = new Properties();
            String resource = Constants.DEFAULT_EXECUTION_PROFILE_PATH + Constants.DEFAULT_PARAMETERS_FILE;
            try (InputStream in = ParameterHelper.class.getClassLoader().getResourceAsStream(resource)) {
                if (in == null) {
                    LogHelper.getLogger().warn("{} not found on the classpath; using environment and -D values only", resource);
                } else {
                    merged.load(in);
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read " + resource, e);
            }
            System.getenv().forEach(merged::setProperty);
            merged.putAll(System.getProperties());
            return merged;
        }
    }

    public static String getParameterDefaultValue(String key) {
        return Defaults.VALUES.getProperty(key);
    }

    public static Set<String> getParameterNames() {
        return Defaults.VALUES.stringPropertyNames();
    }

    /** The merged properties. Shared and mutable: tests add profile values to it. */
    public static Properties getProperties() {
        return Defaults.VALUES;
    }
}
