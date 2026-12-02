package com.freshmart.model;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderModel {

    private final BillingCalculator billingCalculator =
            new BillingCalculator();

    // Place an order and deduct stock in one transaction.
    public Order placeOrder(
            String customerId,
            List<OrderItem> requestedItems,
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot)
            throws SQLException {

        LocalDateTime orderDate =
                LocalDateTime.now().withNano(0);

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer ID is required.");
        }

        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product.");
        }

        if (deliveryDate == null ||
                !deliveryDate.isAfter(orderDate.toLocalDate())) {

            throw new IllegalArgumentException(
                    "Delivery date must be tomorrow or later.");
        }

        if (deliveryTimeSlot == null) {
            throw new IllegalArgumentException(
                    "Delivery time slot is required.");
        }

        List<OrderItem> sortedItems =
                new ArrayList<>(requestedItems);

        Set<String> productIds = new HashSet<>();

        for (OrderItem item : sortedItems) {

            if (item == null ||
                    !productIds.add(item.getProductId())) {

                throw new IllegalArgumentException(
                        "Invalid or duplicate order item.");
            }
        }

        // Lock products in a consistent order.
        sortedItems.sort(
                Comparator.comparing(OrderItem::getProductId));

        String orderId =
                IdGenerator.generateId(IdType.ORDER);

        String invoiceId =
                IdGenerator.generateId(IdType.INVOICE);

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                CustomerDetails customerDetails =
                        loadCustomerDetails(
                                connection, customerId);

                List<OrderItem> validatedItems =
                        new ArrayList<>();

                for (OrderItem requestedItem : sortedItems) {

                    Product product = lockProduct(
                            connection,
                            requestedItem.getProductId());

                    if (product.getStockStatus()
                            != StockStatus.IN_STOCK) {

                        throw new IllegalArgumentException(
                                product.getProductName() +
                                        " is not available for ordering.");
                    }

                    if (requestedItem.getQuantity() >
                            product.getStockQuantity()) {

                        throw new IllegalArgumentException(
                                "Insufficient stock for " +
                                        product.getProductName());
                    }

                    if (product.getUnitPrice().compareTo(
                            requestedItem.getUnitPrice()) != 0 ||
                            product.getCategory() !=
                                    requestedItem.getCategory() ||
                            !product.getProductName().equals(
                                    requestedItem.getProductName())) {

                        throw new IllegalStateException(
                                "Product information has changed. " +
                                        "Please review your cart.");
                    }

                    validatedItems.add(new OrderItem(
                            product.getProductId(),
                            product.getProductName(),
                            product.getCategory(),
                            product.getUnitPrice(),
                            requestedItem.getQuantity()
                    ));
                }

                BillSummary billSummary =
                        billingCalculator.calculate(
                                validatedItems);

                Order order = new Order(
                        orderId,
                        customerDetails,
                        validatedItems,
                        orderDate,
                        deliveryDate,
                        deliveryTimeSlot,
                        billSummary,
                        OrderStatus.PENDING
                );

                insertOrder(connection, order);

                insertOrderItems(connection, order);

                deductStock(connection, validatedItems);

                // Generate the invoice within the order transaction.
                Invoice invoice = new Invoice(
                        invoiceId,
                        order,
                        order.getOrderDate()
                );

                insertInvoice(connection, invoice);

                connection.commit();

                return order;

            } catch (SQLException | RuntimeException exception) {

                rollback(connection, exception);

                throw exception;
            }
        }
    }

    private void insertInvoice(
            Connection connection,
            Invoice invoice)
            throws SQLException {

        String sql = """
            INSERT INTO invoices (
                invoice_id,
                order_id,
                issued_date
            )
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1, invoice.getInvoiceId());

            statement.setString(
                    2, invoice.getOrder().getOrderId());

            statement.setTimestamp(
                    3, Timestamp.valueOf(
                            invoice.getIssuedDate()));

            int affectedRows = statement.executeUpdate();

            if (affectedRows != 1) {

                throw new SQLException(
                        "Failed to generate invoice.");
            }
        }
    }

    private CustomerDetails loadCustomerDetails(
            Connection connection,
            String customerId)
            throws SQLException {

        String sql = """
                SELECT customer_id, nic, full_name,
                       contact_number, delivery_address, email
                FROM customers
                WHERE customer_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {

                    throw new IllegalArgumentException(
                            "Customer account was not found.");
                }

                return new CustomerDetails(
                        result.getString("customer_id"),
                        result.getString("nic"),
                        result.getString("full_name"),
                        result.getString("contact_number"),
                        result.getString("delivery_address"),
                        result.getString("email")
                );
            }
        }
    }

    // Lock the product until the transaction is completed.
    private Product lockProduct(
            Connection connection,
            String productId)
            throws SQLException {

        String sql = """
                SELECT product_id, product_name, category_id,
                       unit_price, stock_quantity
                FROM products
                WHERE product_id = ?
                  AND is_active = TRUE
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, productId);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {

                    throw new IllegalArgumentException(
                            "Product is no longer available: " +
                                    productId);
                }

                return new Product(
                        result.getString("product_id"),
                        result.getString("product_name"),
                        ProductCategory.valueOf(
                                result.getString("category_id")),
                        result.getBigDecimal("unit_price"),
                        result.getInt("stock_quantity")
                );
            }
        }
    }

    private void insertOrder(
            Connection connection,
            Order order)
            throws SQLException {

        String sql = """
                INSERT INTO orders (
                    order_id,
                    customer_id,
                    customer_nic,
                    customer_name,
                    customer_contact,
                    customer_address,
                    customer_email,
                    order_date,
                    delivery_date,
                    delivery_time_slot,
                    order_status,
                    product_total,
                    discount,
                    delivery_fee,
                    tax,
                    final_amount
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        CustomerDetails customer =
                order.getCustomerDetails();

        BillSummary bill = order.getBillSummary();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, order.getOrderId());
            statement.setString(2, customer.getCustomerId());
            statement.setString(3, customer.getNic());
            statement.setString(4, customer.getFullName());
            statement.setString(5, customer.getContactNumber());
            statement.setString(6, customer.getDeliveryAddress());
            statement.setString(7, customer.getEmail());

            statement.setTimestamp(
                    8, Timestamp.valueOf(order.getOrderDate()));

            statement.setDate(
                    9, Date.valueOf(order.getDeliveryDate()));

            statement.setString(
                    10, order.getDeliveryTimeSlot().name());

            statement.setString(
                    11, order.getStatus().name());

            statement.setBigDecimal(
                    12, bill.getProductTotal());

            statement.setBigDecimal(
                    13, bill.getDiscount());

            statement.setBigDecimal(
                    14, bill.getDeliveryFee());

            statement.setBigDecimal(
                    15, bill.getTax());

            statement.setBigDecimal(
                    16, bill.getFinalAmount());

            statement.executeUpdate();
        }
    }

    private void insertOrderItems(
            Connection connection,
            Order order)
            throws SQLException {

        String sql = """
                INSERT INTO order_items (
                    order_id,
                    product_id,
                    product_name,
                    category_id,
                    unit_price,
                    quantity
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (OrderItem item : order.getItems()) {

                statement.setString(1, order.getOrderId());
                statement.setString(2, item.getProductId());
                statement.setString(3, item.getProductName());

                statement.setString(
                        4, item.getCategory().name());

                statement.setBigDecimal(
                        5, item.getUnitPrice());

                statement.setInt(6, item.getQuantity());

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private void deductStock(
            Connection connection,
            List<OrderItem> items)
            throws SQLException {

        String sql = """
                UPDATE products
                SET stock_quantity = stock_quantity - ?
                WHERE product_id = ?
                  AND is_active = TRUE
                  AND stock_quantity > 5
                  AND stock_quantity >= ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (OrderItem item : items) {

                statement.setInt(1, item.getQuantity());
                statement.setString(2, item.getProductId());
                statement.setInt(3, item.getQuantity());

                if (statement.executeUpdate() != 1) {

                    throw new IllegalStateException(
                            "Unable to deduct product stock.");
                }
            }
        }
    }

    public Order findById(String orderId)
            throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return findOrder(
                    connection, orderId, false);
        }
    }

    private Order findOrder(
            Connection connection,
            String orderId,
            boolean lock)
            throws SQLException {

        String sql = """
                SELECT *
                FROM orders
                WHERE order_id = ?
                """;

        if (lock) {
            sql += " FOR UPDATE";
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                return mapOrder(connection, result);
            }
        }
    }

    // Retrieve all orders belonging to a customer.
    public List<Order> getOrdersByCustomer(
            String customerId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM orders
                WHERE customer_id = ?
                ORDER BY order_date DESC, order_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerId);

            return readOrders(connection, statement);
        }
    }

    public List<Order> getAllOrders()
            throws SQLException {

        String sql = """
                SELECT *
                FROM orders
                ORDER BY order_date DESC, order_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            return readOrders(connection, statement);
        }
    }

    public List<Order> getOrdersByStatus(
            OrderStatus status)
            throws SQLException {

        if (status == null) {
            return getAllOrders();
        }

        String sql = """
                SELECT *
                FROM orders
                WHERE order_status = ?
                ORDER BY order_date DESC, order_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status.name());

            return readOrders(connection, statement);
        }
    }

    private List<Order> readOrders(
            Connection connection,
            PreparedStatement statement)
            throws SQLException {

        List<Order> orders = new ArrayList<>();

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                orders.add(mapOrder(connection, result));
            }
        }

        return orders;
    }

    private Order mapOrder(
            Connection connection,
            ResultSet result)
            throws SQLException {

        String orderId = result.getString("order_id");

        CustomerDetails customer = new CustomerDetails(
                result.getString("customer_id"),
                result.getString("customer_nic"),
                result.getString("customer_name"),
                result.getString("customer_contact"),
                result.getString("customer_address"),
                result.getString("customer_email")
        );

        BillSummary bill = new BillSummary(
                result.getBigDecimal("product_total"),
                result.getBigDecimal("discount"),
                result.getBigDecimal("delivery_fee"),
                result.getBigDecimal("tax"),
                result.getBigDecimal("final_amount")
        );

        return new Order(
                orderId,
                customer,
                loadOrderItems(connection, orderId),
                result.getTimestamp("order_date")
                        .toLocalDateTime(),
                result.getDate("delivery_date")
                        .toLocalDate(),
                DeliveryTimeSlot.valueOf(
                        result.getString("delivery_time_slot")),
                bill,
                OrderStatus.valueOf(
                        result.getString("order_status"))
        );
    }

    private List<OrderItem> loadOrderItems(
            Connection connection,
            String orderId)
            throws SQLException {

        String sql = """
                SELECT product_id, product_name,
                       category_id, unit_price, quantity
                FROM order_items
                WHERE order_id = ?
                ORDER BY product_id
                """;

        List<OrderItem> items = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    items.add(new OrderItem(
                            result.getString("product_id"),
                            result.getString("product_name"),
                            ProductCategory.valueOf(
                                    result.getString("category_id")),
                            result.getBigDecimal("unit_price"),
                            result.getInt("quantity")
                    ));
                }
            }
        }

        return items;
    }

    // Update an order using its current database status.
    public Order updateOrderStatus(
            String orderId,
            OrderStatus newStatus)
            throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                Order order = findOrder(
                        connection, orderId, true);

                if (order == null) {

                    throw new IllegalArgumentException(
                            "Order was not found.");
                }

                order.updateStatus(newStatus);

                saveOrderStatus(connection, order);

                connection.commit();

                return order;

            } catch (SQLException | RuntimeException exception) {

                rollback(connection, exception);

                throw exception;
            }
        }
    }

    // Cancel an eligible order and restore its stock.
    public Order cancelOrder(
            String orderId,
            String customerId)
            throws SQLException {

        if (customerId == null || customerId.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer ID is required.");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                Order order = findOrder(
                        connection, orderId, true);

                if (order == null ||
                        !order.getCustomerDetails()
                                .getCustomerId()
                                .equals(customerId)) {

                    throw new IllegalArgumentException(
                            "Order was not found.");
                }

                order.cancel();

                restoreStock(connection, order.getItems());

                saveOrderStatus(connection, order);

                connection.commit();

                return order;

            } catch (SQLException | RuntimeException exception) {

                rollback(connection, exception);

                throw exception;
            }
        }
    }

    private void restoreStock(
            Connection connection,
            List<OrderItem> items)
            throws SQLException {

        String sql = """
                UPDATE products
                SET stock_quantity = stock_quantity + ?
                WHERE product_id = ?
                """;

        List<OrderItem> sortedItems =
                new ArrayList<>(items);

        sortedItems.sort(
                Comparator.comparing(OrderItem::getProductId));

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (OrderItem item : sortedItems) {

                statement.setInt(1, item.getQuantity());
                statement.setString(2, item.getProductId());

                if (statement.executeUpdate() != 1) {

                    throw new IllegalStateException(
                            "Unable to restore product stock.");
                }
            }
        }
    }

    private void saveOrderStatus(
            Connection connection,
            Order order)
            throws SQLException {

        String sql = """
                UPDATE orders
                SET order_status = ?
                WHERE order_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1, order.getStatus().name());

            statement.setString(
                    2, order.getOrderId());

            if (statement.executeUpdate() != 1) {

                throw new IllegalStateException(
                        "Unable to update order status.");
            }
        }
    }

    private void rollback(
            Connection connection,
            Exception exception) {

        try {

            connection.rollback();

        } catch (SQLException rollbackException) {

            exception.addSuppressed(rollbackException);
        }
    }
}
