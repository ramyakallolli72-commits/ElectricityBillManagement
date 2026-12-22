
package com.electricity.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST =
        System.getenv("TIDB_HOST");

    private static final String PORT =
        System.getenv("TIDB_PORT");

    private static final String USER =
        System.getenv("TIDB_USER");

    private static final String PASSWORD =
        System.getenv("TIDB_PASSWORD");

    private static final String DATABASE =
        System.getenv("TIDB_DATABASE");

    public static Connection getConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            if (HOST == null || PORT == null ||
                USER == null || PASSWORD == null ||
                DATABASE == null) {
                throw new SQLException(
                    "TiDB environment variables are missing."
                );
            }

            String url = "jdbc:mysql://" + HOST + ":" + PORT
                + "/" + DATABASE
                + "?sslMode=VERIFY_IDENTITY"
                + "&tlsVersions=TLSv1.2,TLSv1.3";

            return DriverManager.getConnection(
                url, USER, PASSWORD
            );

        } catch (ClassNotFoundException | SQLException e) {

            System.err.println("Database connection failed.");

            throw new IllegalStateException(
                "Unable to connect to TiDB Cloud.", e
            );
        }
    }
}
