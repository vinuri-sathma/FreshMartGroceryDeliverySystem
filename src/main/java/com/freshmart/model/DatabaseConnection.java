package com.freshmart.model;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties properties =
            loadProperties();

    private DatabaseConnection() {
    }

    // Load database settings from the external file.
    private static Properties loadProperties() {

        Properties config = new Properties();

        try (InputStream input = Files.newInputStream(
                Path.of("database.properties"))) {

            config.load(input);

            return config;

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to load database configuration.", e);
        }
    }

    // Create a new database connection.
    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password")
        );
    }
}
