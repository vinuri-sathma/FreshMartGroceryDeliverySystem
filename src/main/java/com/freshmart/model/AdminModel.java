package com.freshmart.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class AdminModel {

    // Create the initial administrator account.
    public Admin createAdmin(String username,
                             String fullName,
                             String password)
            throws SQLException {

        username = normalizeUsername(username);

        PasswordValidator.validate(password);

        String passwordHash =
                PasswordHasher.hashPassword(password);

        Admin admin = new Admin(
                IdGenerator.generateId(IdType.ADMIN),
                fullName,
                passwordHash,
                username
        );

        String sql = """
                INSERT INTO admins
                (admin_id, username, full_name, password_hash)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, admin.getUserId());
            statement.setString(2, admin.getUsername());
            statement.setString(3, admin.getFullName());
            statement.setString(4, admin.getPasswordHash());

            statement.executeUpdate();
        }

        return admin;
    }

    // Authenticate an administrator.
    public Admin login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank() ||
                password == null || password.isEmpty()) {
            return null;
        }

        String sql = """
                SELECT admin_id, username,
                       full_name, password_hash
                FROM admins
                WHERE username = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1, username.trim().toLowerCase(Locale.ROOT));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next() &&
                        PasswordHasher.verifyPassword(
                                password,
                                result.getString("password_hash"))) {

                    return new Admin(
                            result.getString("admin_id"),
                            result.getString("full_name"),
                            result.getString("password_hash"),
                            result.getString("username")
                    );
                }
            }
        }

        return null;
    }

    public boolean hasAdmin() throws SQLException {

        String sql = "SELECT 1 FROM admins LIMIT 1";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            return result.next();
        }
    }

    private String normalizeUsername(String username) {

        if (username == null) {
            throw new IllegalArgumentException(
                    "Username is required.");
        }

        String value =
                username.trim().toLowerCase(Locale.ROOT);

        if (!value.matches("[a-z0-9_]{3,50}")) {
            throw new IllegalArgumentException(
                    "Enter a valid username.");
        }

        return value;
    }
}
