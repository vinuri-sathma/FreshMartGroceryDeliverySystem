package com.freshmart.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceModelTest {

    private final CustomerModel customerModel =
            new CustomerModel();

    private final ProductModel productModel =
            new ProductModel();

    private final OrderModel orderModel =
            new OrderModel();

    private final InvoiceModel invoiceModel =
            new InvoiceModel();

    private final List<String> customerIds =
            new ArrayList<>();

    private final List<String> productIds =
            new ArrayList<>();

    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() throws SQLException {

        customer = createCustomer();

        product = productModel.addProduct(
                "Test Carrots",
                ProductCategory.VEGETABLES,
                new BigDecimal("500.00"),
                100
        );

        productIds.add(product.getProductId());
    }

    private Customer createCustomer()
            throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L,
                        1000000000000L)
        );

        Customer newCustomer =
                customerModel.registerCustomer(
                        nic,
                        "Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        UUID.randomUUID() + "@example.com",
                        "TestPass123!",
                        "TestPass123!"
                );

        customerIds.add(newCustomer.getUserId());

        return newCustomer;
    }

    private Order placeOrder(Customer selectedCustomer)
            throws SQLException {

        OrderItem item = new OrderItem(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getUnitPrice(),
                4
        );

        return orderModel.placeOrder(
                selectedCustomer.getUserId(),
                List.of(item),
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );
    }

    @Test
    void shouldAutomaticallyGenerateInvoice()
            throws SQLException {

        Order order = placeOrder(customer);

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertNotNull(invoice);

        assertTrue(
                invoice.getInvoiceId().startsWith("INV-"));
    }

    @Test
    void shouldFindInvoiceById()
            throws SQLException {

        Order order = placeOrder(customer);

        Invoice original = invoiceModel.findByOrderId(
                order.getOrderId());

        Invoice retrieved = invoiceModel.findById(
                original.getInvoiceId());

        assertNotNull(retrieved);

        assertEquals(
                original.getInvoiceId(),
                retrieved.getInvoiceId());
    }

    @Test
    void shouldFindInvoiceByOrderId()
            throws SQLException {

        Order order = placeOrder(customer);

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertEquals(
                order.getOrderId(),
                invoice.getOrder().getOrderId());
    }

    @Test
    void shouldStoreCorrectIssuedDate()
            throws SQLException {

        Order order = placeOrder(customer);

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertEquals(
                order.getOrderDate(),
                invoice.getIssuedDate());
    }

    @Test
    void shouldStoreCorrectBillAmounts()
            throws SQLException {

        Order order = placeOrder(customer);

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertEquals(new BigDecimal("2000.00"),
                invoice.getProductTotal());

        assertEquals(new BigDecimal("0.00"),
                invoice.getDiscount());

        assertEquals(new BigDecimal("300.00"),
                invoice.getDeliveryFee());

        assertEquals(new BigDecimal("100.00"),
                invoice.getTax());

        assertEquals(new BigDecimal("2400.00"),
                invoice.getFinalAmount());
    }

    @Test
    void shouldGenerateUniqueInvoiceIds()
            throws SQLException {

        Order firstOrder = placeOrder(customer);
        Order secondOrder = placeOrder(customer);

        Invoice firstInvoice = invoiceModel.findByOrderId(
                firstOrder.getOrderId());

        Invoice secondInvoice = invoiceModel.findByOrderId(
                secondOrder.getOrderId());

        assertNotEquals(
                firstInvoice.getInvoiceId(),
                secondInvoice.getInvoiceId());
    }

    @Test
    void shouldRetrieveCustomerInvoiceHistory()
            throws SQLException {

        placeOrder(customer);
        placeOrder(customer);

        List<Invoice> invoices =
                invoiceModel.getInvoicesByCustomer(
                        customer.getUserId());

        assertEquals(2, invoices.size());
    }

    @Test
    void shouldExcludeOtherCustomerInvoices()
            throws SQLException {

        Customer otherCustomer = createCustomer();

        placeOrder(customer);
        placeOrder(otherCustomer);

        List<Invoice> invoices =
                invoiceModel.getInvoicesByCustomer(
                        customer.getUserId());

        assertEquals(1, invoices.size());

        assertEquals(
                customer.getUserId(),
                invoices.getFirst()
                        .getCustomerDetails()
                        .getCustomerId());
    }

    @Test
    void shouldRetrieveAllInvoices()
            throws SQLException {

        Order order = placeOrder(customer);

        assertTrue(
                invoiceModel.getAllInvoices()
                        .stream()
                        .anyMatch(invoice ->
                                invoice.getOrder()
                                        .getOrderId()
                                        .equals(order.getOrderId()))
        );
    }

    @Test
    void shouldReturnEmptyHistoryForNewCustomer()
            throws SQLException {

        assertTrue(
                invoiceModel.getInvoicesByCustomer(
                        customer.getUserId()).isEmpty()
        );
    }

    @Test
    void shouldReturnNullForUnknownInvoice()
            throws SQLException {

        assertNull(
                invoiceModel.findById("INV-UNKNOWN"));
    }

    @Test
    void shouldReturnNullForUnknownOrder()
            throws SQLException {

        assertNull(
                invoiceModel.findByOrderId("ORD-UNKNOWN"));
    }

    @Test
    void shouldReturnNullForBlankInvoiceId()
            throws SQLException {

        assertNull(invoiceModel.findById(" "));
    }

    @Test
    void shouldReturnNullForNullOrderId()
            throws SQLException {

        assertNull(invoiceModel.findByOrderId(null));
    }

    @Test
    void shouldRejectMissingCustomerId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceModel.getInvoicesByCustomer(null)
        );
    }

    @Test
    void shouldPreserveOriginalProductPrice()
            throws SQLException {

        Order order = placeOrder(customer);

        productModel.updateProduct(
                product.getProductId(),
                "Updated Carrots",
                ProductCategory.VEGETABLES,
                new BigDecimal("700.00"),
                96
        );

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        OrderItem item = invoice.getItems().getFirst();

        assertEquals("Test Carrots", item.getProductName());

        assertEquals(
                new BigDecimal("500.00"),
                item.getUnitPrice());

        assertEquals(
                new BigDecimal("2400.00"),
                invoice.getFinalAmount());
    }

    @Test
    void shouldPreserveOriginalCustomerDetails()
            throws SQLException {

        Order order = placeOrder(customer);

        customerModel.updateProfile(
                customer.getUserId(),
                "Updated Customer",
                "0711234567",
                "Kandy, Sri Lanka",
                customer.getEmail()
        );

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertEquals(
                "Test Customer",
                invoice.getCustomerDetails().getFullName());

        assertEquals(
                "Colombo, Sri Lanka",
                invoice.getCustomerDetails()
                        .getDeliveryAddress());
    }

    @Test
    void shouldPreserveInvoiceAfterCancellation()
            throws SQLException {

        Order order = placeOrder(customer);

        orderModel.cancelOrder(
                order.getOrderId(),
                customer.getUserId());

        Invoice invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertNotNull(invoice);

        assertEquals(
                OrderStatus.CANCELLED,
                invoice.getOrder().getStatus());

        assertEquals(
                new BigDecimal("2400.00"),
                invoice.getFinalAmount());
    }

    @Test
    void shouldNotGenerateInvoiceForInvalidOrder()
            throws SQLException {

        OrderItem invalidItem = new OrderItem(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getUnitPrice(),
                1
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(invalidItem),
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING)
        );

        assertTrue(
                invoiceModel.getInvoicesByCustomer(
                        customer.getUserId()).isEmpty());

        assertTrue(
                orderModel.getOrdersByCustomer(
                        customer.getUserId()).isEmpty());

        assertEquals(
                100,
                productModel.findById(product.getProductId())
                        .getStockQuantity());
    }

    @Test
    void shouldPreventDuplicateInvoiceForOrder()
            throws SQLException {

        Order order = placeOrder(customer);

        String duplicateId =
                IdGenerator.generateId(IdType.INVOICE);

        String sql = """
                INSERT INTO invoices (
                    invoice_id, order_id, issued_date
                )
                VALUES (?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, duplicateId);
            statement.setString(2, order.getOrderId());

            statement.setTimestamp(
                    3, Timestamp.valueOf(order.getOrderDate()));

            SQLException exception = assertThrows(
                    SQLException.class,
                    statement::executeUpdate
            );

            assertEquals(1062, exception.getErrorCode());
        }
    }

    // Remove only records created by these tests.
    @AfterEach
    void cleanUp() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                for (String customerId : customerIds) {

                    executeDelete(connection, """
                            DELETE FROM invoices
                            WHERE order_id IN (
                                SELECT order_id FROM orders
                                WHERE customer_id = ?
                            )
                            """, customerId);

                    executeDelete(connection, """
                            DELETE FROM order_items
                            WHERE order_id IN (
                                SELECT order_id FROM orders
                                WHERE customer_id = ?
                            )
                            """, customerId);

                    executeDelete(connection,
                            "DELETE FROM orders WHERE customer_id = ?",
                            customerId);
                }

                for (String productId : productIds) {

                    executeDelete(connection,
                            "DELETE FROM products WHERE product_id = ?",
                            productId);
                }

                for (String customerId : customerIds) {

                    executeDelete(connection,
                            "DELETE FROM customers WHERE customer_id = ?",
                            customerId);
                }

                connection.commit();

            } catch (SQLException exception) {

                connection.rollback();

                throw exception;
            }
        }
    }

    private void executeDelete(
            Connection connection,
            String sql,
            String id)
            throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, id);
            statement.executeUpdate();
        }
    }
}