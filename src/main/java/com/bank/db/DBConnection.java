package com.bank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections to the local MySQL "bank_management" database.
 *
 * NOTE: PASSWORD below is a placeholder. Set it to your local MySQL root
 * password before running the app, and never commit a real password here.
 */
public final class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/bank_management?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";

    // Utility class: no instances.
    private DBConnection() {}

    /**
     * Opens a new connection to the bank_management database.
     * Caller is responsible for closing it (service methods use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
