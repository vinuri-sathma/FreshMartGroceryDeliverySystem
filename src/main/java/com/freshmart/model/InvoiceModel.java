package com.freshmart.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceModel {

    private final OrderModel orderModel =
            new OrderModel();

    public Invoice findById(String invoiceId)
            throws SQLException {

        if (invoiceId == null || invoiceId.isBlank()) {
            return null;
        }

        String sql = """
                SELECT invoice_id, order_id, issued_date
                FROM invoices
                WHERE invoice_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, invoiceId.trim());

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                return mapInvoice(result);
            }
        }
    }

    public Invoice findByOrderId(String orderId)
            throws SQLException {

        if (orderId == null || orderId.isBlank()) {
            return null;
        }

        String sql = """
                SELECT invoice_id, order_id, issued_date
                FROM invoices
                WHERE order_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, orderId.trim());

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                return mapInvoice(result);
            }
        }
    }

    // Retrieve invoices belonging to a specific customer.
    public List<Invoice> getInvoicesByCustomer(
            String customerId)
            throws SQLException {

        if (customerId == null || customerId.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer ID is required.");
        }

        String sql = """
                SELECT i.invoice_id,
                       i.order_id,
                       i.issued_date
                FROM invoices i
                INNER JOIN orders o
                    ON i.order_id = o.order_id
                WHERE o.customer_id = ?
                ORDER BY i.issued_date DESC,
                         i.invoice_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            return readInvoices(statement);
        }
    }

    public List<Invoice> getAllInvoices()
            throws SQLException {

        String sql = """
                SELECT invoice_id, order_id, issued_date
                FROM invoices
                ORDER BY issued_date DESC,
                         invoice_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            return readInvoices(statement);
        }
    }

    private List<Invoice> readInvoices(
            PreparedStatement statement)
            throws SQLException {

        List<Invoice> invoices = new ArrayList<>();

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                invoices.add(mapInvoice(result));
            }
        }

        return List.copyOf(invoices);
    }

    // Reuse the original order details and saved bill.
    private Invoice mapInvoice(ResultSet result)
            throws SQLException {

        String invoiceId =
                result.getString("invoice_id");

        String orderId =
                result.getString("order_id");

        Order order = orderModel.findById(orderId);

        if (order == null) {

            throw new SQLException(
                    "Order details for the invoice were not found.");
        }

        return new Invoice(
                invoiceId,
                order,
                result.getTimestamp("issued_date")
                        .toLocalDateTime()
        );
    }
}