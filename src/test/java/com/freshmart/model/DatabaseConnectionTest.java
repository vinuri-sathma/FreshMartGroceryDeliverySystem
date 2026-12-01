package com.freshmart.model;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void testDatabaseConnection() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            assertNotNull(connection);
            assertTrue(connection.isValid(5));
        }
    }

    @Test
    void testCorrectDatabase() throws SQLException {

        String sql = "SELECT DATABASE()";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            assertTrue(result.next());
            assertEquals("freshmart_db", result.getString(1));
        }
    }

    @Test
    void testCategoryRecords() throws SQLException {

        String sql = "SELECT COUNT(*) FROM categories";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            assertTrue(result.next());
            assertEquals(4, result.getInt(1));
        }
    }

    @Test
    void testDatabaseUser() throws SQLException {

        String sql = "SELECT CURRENT_USER()";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            assertTrue(result.next());

            assertEquals("freshmart_app@localhost",
                    result.getString(1));
        }
    }
}
