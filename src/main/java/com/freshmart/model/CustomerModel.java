package com.freshmart.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class CustomerModel {

    // Register a new customer.
    public Customer registerCustomer(
            String nic,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password,
            String confirmation)
            throws SQLException {

        PasswordValidator.validateConfirmation(
                password, confirmation);

        Customer customer = new Customer(
                IdGenerator.generateId(IdType.CUSTOMER),
                fullName,
                PasswordHasher.hashPassword(password),
                nic,
                contactNumber,
                deliveryAddress,
                email
        );

        String sql = """
                INSERT INTO customers
                (customer_id, nic, full_name,
                 contact_number, delivery_address,
                 email, password_hash)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customer.getUserId());
            statement.setString(2, customer.getNic());
            statement.setString(3, customer.getFullName());
            statement.setString(4, customer.getContactNumber());
            statement.setString(5, customer.getDeliveryAddress());
            statement.setString(6, customer.getEmail());
            statement.setString(7, customer.getPasswordHash());

            statement.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "NIC or email is already registered.", e);
            }

            throw e;
        }

        return customer;
    }

    // Authenticate a customer using email and password.
    public Customer login(String email, String password)
            throws SQLException {

        if (email == null || email.isBlank() ||
                password == null || password.isEmpty()) {
            return null;
        }

        String sql = """
                SELECT *
                FROM customers
                WHERE email = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet result = statement.executeQuery()) {

                if (result.next() &&
                        PasswordHasher.verifyPassword(
                                password,
                                result.getString("password_hash"))) {

                    return mapCustomer(result);
                }
            }
        }

        return null;
    }

    // Retrieve customer details using the customer ID.
    public Customer findById(String customerId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM customers
                WHERE customer_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }
        }

        return null;
    }

    // Update editable customer profile details.
    public Customer updateProfile(
            String customerId,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email)
            throws SQLException {

        Customer existingCustomer = findById(customerId);

        if (existingCustomer == null) {
            throw new IllegalArgumentException(
                    "Customer account was not found.");
        }

        Customer updatedCustomer = new Customer(
                existingCustomer.getUserId(),
                fullName,
                existingCustomer.getPasswordHash(),
                existingCustomer.getNic(),
                contactNumber,
                deliveryAddress,
                email
        );

        String sql = """
                UPDATE customers
                SET full_name = ?,
                    contact_number = ?,
                    delivery_address = ?,
                    email = ?
                WHERE customer_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1, updatedCustomer.getFullName());

            statement.setString(
                    2, updatedCustomer.getContactNumber());

            statement.setString(
                    3, updatedCustomer.getDeliveryAddress());

            statement.setString(
                    4, updatedCustomer.getEmail());

            statement.setString(
                    5, updatedCustomer.getUserId());

            statement.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Email is already registered.", e);
            }

            throw e;
        }

        Customer savedCustomer = findById(customerId);

        if (savedCustomer == null) {
            throw new IllegalArgumentException(
                    "Customer account was not found.");
        }

        return savedCustomer;
    }

    // Change the password after verifying the current password.
    public void changePassword(
            String customerId,
            String currentPassword,
            String newPassword,
            String confirmation)
            throws SQLException {

        Customer customer = findById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer account was not found.");
        }

        if (!PasswordHasher.verifyPassword(
                currentPassword,
                customer.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect.");
        }

        PasswordValidator.validateConfirmation(
                newPassword, confirmation);

        if (PasswordHasher.verifyPassword(
                newPassword,
                customer.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "New password must be different from the current password.");
        }

        String newPasswordHash =
                PasswordHasher.hashPassword(newPassword);

        String sql = """
                UPDATE customers
                SET password_hash = ?
                WHERE customer_id = ?
                AND password_hash = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newPasswordHash);
            statement.setString(2, customerId);

            statement.setString(
                    3, customer.getPasswordHash());

            int updatedRows = statement.executeUpdate();

            if (updatedRows != 1) {
                throw new IllegalStateException(
                        "Password could not be updated. Please try again.");
            }
        }
    }

    // Convert a database record into a Customer object.
    private Customer mapCustomer(ResultSet result)
            throws SQLException {

        return new Customer(
                result.getString("customer_id"),
                result.getString("full_name"),
                result.getString("password_hash"),
                result.getString("nic"),
                result.getString("contact_number"),
                result.getString("delivery_address"),
                result.getString("email")
        );
    }
}
