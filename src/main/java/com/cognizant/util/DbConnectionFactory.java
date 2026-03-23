package com.cognizant.util;

import com.cognizant.config.DbConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConnectionFactory {

    // Load the MySQL driver class once when this class is initialized.
    // Modern JDBC can auto-load, but being explicit is clearer for learning.
    static {
        try {
            Class.forName(DbConfig.driver());
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("JDBC driver not found: " + DbConfig.driver());
        }
    }

    private DbConnectionFactory() {
        // prevent instantiation
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DbConfig.url(),
                DbConfig.username(),
                DbConfig.password()
        );
    }
}
