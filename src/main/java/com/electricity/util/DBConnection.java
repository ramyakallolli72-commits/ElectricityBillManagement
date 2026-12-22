
package com.electricity.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/electricity_bill_db";

    private static final String USER = "root";

    private static final String PASSWORD =
        System.getenv("ELECTRICITY_DB_PASSWORD");

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            if (PASSWORD == null || PASSWORD.isEmpty()) {
                throw new SQLException(
                    "Database password environment variable is missing."
                );
            }

            return DriverManager.getConnection(
                URL, USER, PASSWORD
            );

        } catch (ClassNotFoundException | SQLException e) {

            System.err.println("Database connection failed.");
            throw new IllegalStateException(
                "Unable to connect to the database.", e
            );
        }
    }
}
