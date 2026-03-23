package com.cognizant.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

/**
 * Loads db.properties once (from classpath) and exposes simple getters.
 */
public final class DbConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties not found on classpath (src/main/resources).");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }
    }

    private DbConfig() {}

    // Generic getter with null check for clearer errors
    public static String get(String key) {
        String val = PROPS.getProperty(key);
        return Objects.requireNonNull(val, "Missing property: " + key);
    }

    // Convenience getters
    public static String url()      { return get("db.url"); }
    public static String username() { return get("db.username"); }
    public static String password() { return get("db.password"); }
    public static String driver()   { return get("db.driver"); }
}
