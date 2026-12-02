package com.freshmart.controller;

import com.freshmart.model.*;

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

class InvoiceControllerTest {

    private static final String PASSWORD =
            "TestPass123!";

    private final AuthenticationController authentication =
            new AuthenticationController();

    private final InvoiceController invoiceController =
            new InvoiceController(authentication);

    private final CustomerModel customerModel =
            new CustomerModel();

    private final AdminModel adminModel =
            new AdminModel();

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

    private final List<String> adminIds =
            new ArrayList<>();

    private Customer customer;
    private Product product;
    private Order order;
    private Invoice invoice;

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

        order = placeOrder(customer);

        invoice = invoiceModel.findByOrderId(
                order.getOrderId());

        assertNotNull(invoice);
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
                        PASSWORD,
                        PASSWORD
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

    private void loginCustomer(Customer selectedCustomer)
            throws SQLException {

        assertTrue(authentication.loginCustomer(
                selectedCustomer.getEmail(),
                PASSWORD));
    }

    private void loginAdmin()
            throws SQLException {

        String username = "test_" +
                UUID.randomUUID()
                        .toString()
                        .replace("-", "");

        Admin admin = adminModel.createAdmin(
                username,
                "Test Administrator",
                PASSWORD
        );

        adminIds.add(admin.getUserId());

        assertTrue(authentication.loginAdmin(
                username, PASSWORD));
    }

    @Test
    void shouldRejectMissingAuthenticationController() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new InvoiceController(null)
        );
    }

    @Test
    void shouldAllowCustomerToViewOwnInvoice()
            throws SQLException {

        loginCustomer(customer);

        Invoice retrieved =
                invoiceController.getInvoiceDetails(
                        invoice.getInvoiceId());

        assertEquals(
                invoice.getInvoiceId(),
                retrieved.getInvoiceId());
    }

    @Test
    void shouldAllowCustomerToViewInvoiceByOrderId()
            throws SQLException {

        loginCustomer(customer);

        Invoice retrieved =
                invoiceController.getInvoiceByOrderId(
                        order.getOrderId());

        assertEquals(
                invoice.getInvoiceId(),
                retrieved.getInvoiceId());
    }

    @Test
    void shouldAllowCustomerToViewInvoiceHistory()
            throws SQLException {

        loginCustomer(customer);

        List<Invoice> invoices =
                invoiceController.getCustomerInvoices();

        assertEquals(1, invoices.size());

        assertEquals(
                invoice.getInvoiceId(),
                invoices.getFirst().getInvoiceId());
    }

    @Test
    void shouldRejectAccessToAnotherCustomerInvoice()
            throws SQLException {

        Customer otherCustomer = createCustomer();

        loginCustomer(otherCustomer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceDetails(
                        invoice.getInvoiceId())
        );
    }

    @Test
    void shouldRejectAnotherCustomerOrderInvoice()
            throws SQLException {

        Customer otherCustomer = createCustomer();

        loginCustomer(otherCustomer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceByOrderId(
                        order.getOrderId())
        );
    }

    @Test
    void shouldOnlyReturnOwnInvoiceHistory()
            throws SQLException {

        Customer otherCustomer = createCustomer();

        placeOrder(otherCustomer);

        loginCustomer(customer);

        List<Invoice> invoices =
                invoiceController.getCustomerInvoices();

        assertEquals(1, invoices.size());

        assertEquals(
                customer.getUserId(),
                invoices.getFirst()
                        .getCustomerDetails()
                        .getCustomerId());
    }

    @Test
    void shouldRejectCustomerAccessToAllInvoices()
            throws SQLException {

        loginCustomer(customer);

        assertThrows(
                IllegalStateException.class,
                invoiceController::getAllInvoices
        );
    }

    @Test
    void shouldAllowAdminToViewInvoice()
            throws SQLException {

        loginAdmin();

        Invoice retrieved =
                invoiceController.getInvoiceDetails(
                        invoice.getInvoiceId());

        assertEquals(
                invoice.getInvoiceId(),
                retrieved.getInvoiceId());
    }

    @Test
    void shouldAllowAdminToViewInvoiceByOrderId()
            throws SQLException {

        loginAdmin();

        Invoice retrieved =
                invoiceController.getInvoiceByOrderId(
                        order.getOrderId());

        assertEquals(
                order.getOrderId(),
                retrieved.getOrder().getOrderId());
    }

    @Test
    void shouldAllowAdminToViewAllInvoices()
            throws SQLException {

        loginAdmin();

        assertTrue(
                invoiceController.getAllInvoices()
                        .stream()
                        .anyMatch(item ->
                                item.getInvoiceId().equals(
                                        invoice.getInvoiceId()))
        );
    }

    @Test
    void shouldRejectAdminCustomerHistoryAccess()
            throws SQLException {

        loginAdmin();

        assertThrows(
                IllegalStateException.class,
                invoiceController::getCustomerInvoices
        );
    }

    @Test
    void shouldRejectGuestInvoiceAccess() {

        assertThrows(
                IllegalStateException.class,
                () -> invoiceController.getInvoiceDetails(
                        invoice.getInvoiceId())
        );
    }

    @Test
    void shouldRejectGuestOrderInvoiceAccess() {

        assertThrows(
                IllegalStateException.class,
                () -> invoiceController.getInvoiceByOrderId(
                        order.getOrderId())
        );
    }

    @Test
    void shouldRejectGuestInvoiceHistory() {

        assertThrows(
                IllegalStateException.class,
                invoiceController::getCustomerInvoices
        );
    }

    @Test
    void shouldRejectGuestAccessToAllInvoices() {

        assertThrows(
                IllegalStateException.class,
                invoiceController::getAllInvoices
        );
    }

    @Test
    void shouldRejectBlankInvoiceId()
            throws SQLException {

        loginCustomer(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceDetails(" ")
        );
    }

    @Test
    void shouldRejectNullOrderId()
            throws SQLException {

        loginCustomer(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceByOrderId(null)
        );
    }

    @Test
    void shouldRejectUnknownInvoiceId()
            throws SQLException {

        loginCustomer(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceDetails(
                        "INV-UNKNOWN")
        );
    }

    @Test
    void shouldRejectUnknownOrderId()
            throws SQLException {

        loginCustomer(customer);

        assertThrows(
                IllegalArgumentException.class,
                () -> invoiceController.getInvoiceByOrderId(
                        "ORD-UNKNOWN")
        );
    }

    @Test
    void shouldRejectInvoiceAccessAfterLogout()
            throws SQLException {

        loginCustomer(customer);

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                () -> invoiceController.getInvoiceDetails(
                        invoice.getInvoiceId())
        );
    }

    @Test
    void shouldGenerateInvoiceThroughCheckout()
            throws SQLException {

        loginCustomer(customer);

        ShoppingCartController cartController =
                new ShoppingCartController(authentication);

        OrderController orderController =
                new OrderController(authentication);

        cartController.addProduct(
                product.getProductId(), 4);

        Order newOrder = orderController.placeOrder(
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );

        Invoice generated =
                invoiceController.getInvoiceByOrderId(
                        newOrder.getOrderId());

        assertNotNull(generated);

        assertEquals(
                new BigDecimal("2400.00"),
                generated.getFinalAmount());

        assertTrue(cartController.isEmpty());
    }

    // Remove only records created by these tests.
    @AfterEach
    void cleanUp() throws SQLException {

        authentication.logout();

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

                for (String adminId : adminIds) {

                    executeDelete(connection,
                            "DELETE FROM admins WHERE admin_id = ?",
                            adminId);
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