package com.dbu.cgpa.student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public record StudentDatabaseConfig(String jdbcUrl, String username, String password) {
    public StudentDatabaseConfig {
        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:mysql://")
                || username == null || username.isBlank() || password == null) {
            throw new IllegalArgumentException("Invalid student database configuration.");
        }
    }

    public static StudentDatabaseConfig fromEnvironment() {
        String url = System.getenv("DBU_DB_URL");
        String username = System.getenv("DBU_DB_USER");
        String password = System.getenv("DBU_DB_PASSWORD");
        if (isBlank(url) || isBlank(username) || password == null) {
            throw new IllegalStateException(
                    "Set DBU_DB_URL, DBU_DB_USER, and DBU_DB_PASSWORD in the environment.");
        }
        try {
            return new StudentDatabaseConfig(url, username, password);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Student database configuration is invalid.", e);
        }
    }

    public Connection openConnection() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", username);
        properties.setProperty("password", password);
        return DriverManager.getConnection(jdbcUrl, properties);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
