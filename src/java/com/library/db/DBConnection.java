package com.library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Talks to the MySQL server that phpMyAdmin is looking at.
 * XAMPP default is user root and a blank password. Change the two lines
 * below if you set a password in phpMyAdmin.
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL driver jar is missing from WEB-INF/lib.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
