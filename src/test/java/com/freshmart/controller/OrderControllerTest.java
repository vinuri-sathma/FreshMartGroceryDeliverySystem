package com.freshmart.controller;

import com.freshmart.model.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class OrderControllerTest {

    private static final String TEST_PASSWORD =
            "TestPass123!";

    private final AuthenticationController authentication =
            new AuthenticationController();

    private final ShoppingCartController cartController =
            new ShoppingCartController(authentication);

    private final OrderController orderController =
            new OrderController(authentication);

    private final ProductModel productModel =
            new ProductModel();

    private final OrderModel orderModel =
            new OrderModel();

    private final List<String> customerIds =
            new ArrayList<>();

    private final List<String> productIds =
            new ArrayList<>();

    private final List<String> adminIds =
            new ArrayList<>();

    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() throws SQLException {

        customer = createCustomer();

        product = productModel.addProduct(
                "Test Product " + UUID.randomUUID(),
                ProductCategory.VEGETABLES,
                new BigDecimal("500.00"),
                20
        );

        productIds.add(product.getProductId());

        loginCustomer(customer);
    }

    private Customer createCustomer() throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L,
                        1000000000000L));

        Customer newCustomer =
                authentication.registerCustomer(
                        nic,
                        "Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        UUID.randomUUID() + "@example.com",
                        TEST_PASSWORD,
                        TEST_PASSWORD
                );

        customerIds.add(newCustomer.getUserId());

        return newCustomer;
    }

    private void loginCustomer(Customer customer)
            throws SQLException {

        assertTrue(authentication.loginCustomer(
                customer.getEmail(),
                TEST_PASSWORD
        ));
    }

    private void loginAdmin() throws SQLException {

        String username = "test_" +
                UUID.randomUUID().toString()
                        .replace("-", "");

        Admin admin = new AdminModel().createAdmin(
                username,
                "Test Administrator",
                TEST_PASSWORD
        );

        adminIds.add(admin.getUserId());

        assertTrue(authentication.loginAdmin(
                username,
                TEST_PASSWORD
        ));
    }

    private void addToCart(int quantity)
            throws SQLException {

        cartController.addProduct(
                product.getProductId(),
                quantity
        );
    }

    private Order placeOrder() throws SQLException {

        addToCart(4);

        return orderController.placeOrder(
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );
    }

    private int getStock() throws SQLException {

        return productModel.findById(
                product.getProductId()
        ).getStockQuantity();
    }

    // Remove only temporary records created during testing.
    @AfterEach
    void cleanUp() throws SQLException {

        authentication.logout();

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                for (String customerId : customerIds) {

                    deleteRecords(connection, """
                            DELETE FROM invoices
                            WHERE order_id IN (
                                SELECT order_id FROM orders
                                WHERE customer_id = ?
                            )
                            """, customerId);

                    deleteRecords(connection, """
                            DELETE FROM order_items
                            WHERE order_id IN (
                                SELECT order_id FROM orders
                                WHERE customer_id = ?
                            )
                            """, customerId);

                    deleteRecords(
                            connection,
                            "DELETE FROM orders WHERE customer_id = ?",
                            customerId
                    );
                }

                for (String productId : productIds) {

                    deleteRecords(
                            connection,
                            "DELETE FROM products WHERE product_id = ?",
                            productId
                    );
                }

                for (String customerId : customerIds) {

                    deleteRecords(
                            connection,
                            "DELETE FROM customers WHERE customer_id = ?",
                            customerId
                    );
                }

                for (String adminId : adminIds) {

                    deleteRecords(
                            connection,
                            "DELETE FROM admins WHERE admin_id = ?",
                            adminId
                    );
                }

                connection.commit();

            } catch (SQLException exception) {

                connection.rollback();

                throw exception;
            }
        }
    }

    private void deleteRecords(
            Connection connection,
            String sql,
            String id) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, id);

            statement.executeUpdate();
        }
    }

    @Test
    void shouldPreviewCorrectBill() throws SQLException {

        addToCart(4);

        BillSummary bill = orderController.previewBill();

        assertEquals(
                new BigDecimal("2000.00"),
                bill.getProductTotal()
        );

        assertEquals(
                new BigDecimal("2400.00"),
                bill.getFinalAmount()
        );

        assertEquals(20, getStock());

        assertFalse(cartController.isEmpty());
    }

    @Test
    void shouldPlaceOrderSuccessfully() throws SQLException {

        Order order = placeOrder();

        assertNotNull(order);

        assertEquals(
                customer.getUserId(),
                order.getCustomerDetails().getCustomerId()
        );

        assertEquals(
                OrderStatus.PENDING,
                order.getStatus()
        );

        assertEquals(16, getStock());
    }

    @Test
    void shouldClearCartAfterSuccessfulOrder()
            throws SQLException {

        placeOrder();

        assertTrue(cartController.isEmpty());

        assertEquals(0, cartController.getItemCount());
    }

    @Test
    void shouldRejectEmptyCart() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(
                "Shopping cart is empty.",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectSameDayDelivery()
            throws SQLException {

        addToCart(4);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        LocalDate.now(),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertFalse(cartController.isEmpty());

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectMissingDeliveryDate()
            throws SQLException {

        addToCart(4);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        null,
                        DeliveryTimeSlot.MORNING
                )
        );
    }

    @Test
    void shouldRejectMissingDeliveryTimeSlot()
            throws SQLException {

        addToCart(4);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        null
                )
        );
    }

    @Test
    void shouldRejectOrderBelowMinimumValue()
            throws SQLException {

        addToCart(3);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(20, getStock());

        assertFalse(cartController.isEmpty());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldRejectCheckoutAfterStockReduction()
            throws SQLException {

        addToCart(10);

        productModel.updateStock(
                product.getProductId(), 6);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(6, getStock());

        assertFalse(cartController.isEmpty());
    }

    @Test
    void shouldRequireReviewAfterPriceChange()
            throws SQLException {

        addToCart(4);

        productModel.updateProduct(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                new BigDecimal("600.00"),
                20
        );

        assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(20, getStock());

        assertFalse(cartController.isEmpty());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldRetrieveCustomerOrderHistory()
            throws SQLException {

        Order order = placeOrder();

        List<Order> orders =
                orderController.getCustomerOrders();

        assertEquals(1, orders.size());

        assertEquals(
                order.getOrderId(),
                orders.getFirst().getOrderId()
        );
    }

    @Test
    void shouldRetrieveOwnOrderDetails()
            throws SQLException {

        Order order = placeOrder();

        Order saved = orderController.getOrderDetails(
                order.getOrderId()
        );

        assertEquals(
                order.getOrderId(),
                saved.getOrderId()
        );

        assertEquals(
                customer.getUserId(),
                saved.getCustomerDetails().getCustomerId()
        );
    }

    @Test
    void shouldRejectAnotherCustomersOrderDetails()
            throws SQLException {

        Order order = placeOrder();

        Customer anotherCustomer = createCustomer();

        loginCustomer(anotherCustomer);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.getOrderDetails(
                        order.getOrderId())
        );
    }

    @Test
    void shouldExcludeAnotherCustomersOrderHistory()
            throws SQLException {

        placeOrder();

        Customer anotherCustomer = createCustomer();

        loginCustomer(anotherCustomer);

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldCancelOwnOrder()
            throws SQLException {

        Order order = placeOrder();

        Order cancelled = orderController.cancelOrder(
                order.getOrderId()
        );

        assertEquals(
                OrderStatus.CANCELLED,
                cancelled.getStatus()
        );

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectAnotherCustomersCancellation()
            throws SQLException {

        Order order = placeOrder();

        Customer anotherCustomer = createCustomer();

        loginCustomer(anotherCustomer);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.cancelOrder(
                        order.getOrderId())
        );

        assertEquals(16, getStock());

        assertEquals(
                OrderStatus.PENDING,
                orderModel.findById(
                        order.getOrderId()).getStatus()
        );
    }

    @Test
    void shouldRejectRepeatedCancellation()
            throws SQLException {

        Order order = placeOrder();

        orderController.cancelOrder(
                order.getOrderId());

        assertThrows(
                IllegalStateException.class,
                () -> orderController.cancelOrder(
                        order.getOrderId())
        );

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectCustomerAccessToAllOrders() {

        assertThrows(
                IllegalStateException.class,
                orderController::getAllOrders
        );
    }

    @Test
    void shouldRejectCustomerAccessToStatusFilter() {

        assertThrows(
                IllegalStateException.class,
                () -> orderController.getOrdersByStatus(
                        OrderStatus.PENDING)
        );
    }

    @Test
    void shouldRejectCustomerStatusUpdate()
            throws SQLException {

        Order order = placeOrder();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.updateOrderStatus(
                        order.getOrderId(),
                        OrderStatus.CONFIRMED
                )
        );

        assertEquals(
                OrderStatus.PENDING,
                orderModel.findById(
                        order.getOrderId()).getStatus()
        );
    }

    @Test
    void shouldAllowAdminToViewAllOrders()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        assertTrue(
                orderController.getAllOrders().stream()
                        .anyMatch(saved ->
                                saved.getOrderId().equals(
                                        order.getOrderId()))
        );
    }

    @Test
    void shouldAllowAdminToViewOrderDetails()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        Order saved = orderController.getOrderDetails(
                order.getOrderId()
        );

        assertEquals(
                order.getOrderId(),
                saved.getOrderId()
        );
    }

    @Test
    void shouldAllowAdminToUpdateOrderStatus()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        Order updated =
                orderController.updateOrderStatus(
                        order.getOrderId(),
                        OrderStatus.CONFIRMED
                );

        assertEquals(
                OrderStatus.CONFIRMED,
                updated.getStatus()
        );

        assertEquals(
                OrderStatus.CONFIRMED,
                orderModel.findById(
                        order.getOrderId()).getStatus()
        );
    }

    @Test
    void shouldAllowAdminToFilterOrders()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        orderController.updateOrderStatus(
                order.getOrderId(),
                OrderStatus.CONFIRMED
        );

        assertTrue(
                orderController.getOrdersByStatus(
                                OrderStatus.CONFIRMED)
                        .stream()
                        .anyMatch(saved ->
                                saved.getOrderId().equals(
                                        order.getOrderId()))
        );
    }

    @Test
    void shouldRejectInvalidAdminStatusTransition()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.updateOrderStatus(
                        order.getOrderId(),
                        OrderStatus.DELIVERED
                )
        );

        assertEquals(
                OrderStatus.PENDING,
                orderModel.findById(
                        order.getOrderId()).getStatus()
        );
    }

    @Test
    void shouldRejectAdminCheckout()
            throws SQLException {

        loginAdmin();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );
    }

    @Test
    void shouldRejectAdminCustomerCancellation()
            throws SQLException {

        Order order = placeOrder();

        loginAdmin();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.cancelOrder(
                        order.getOrderId())
        );

        assertEquals(16, getStock());
    }

    @Test
    void shouldRejectUnauthenticatedCheckout() {

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );
    }

    @Test
    void shouldRejectUnauthenticatedOrderHistory() {

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                orderController::getCustomerOrders
        );
    }

    @Test
    void shouldRejectUnauthenticatedOrderDetails()
            throws SQLException {

        Order order = placeOrder();

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                () -> orderController.getOrderDetails(
                        order.getOrderId())
        );
    }

    @Test
    void shouldGenerateCheckoutPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        assertNotNull(preview);
        assertNotNull(preview.billSummary());
        assertFalse(preview.items().isEmpty());

        assertEquals(20, getStock());
        assertFalse(cartController.isEmpty());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldRejectEmptyCartPreview() {

        assertThrows(
                IllegalArgumentException.class,
                orderController::prepareCheckout
        );
    }

    @Test
    void shouldIncludeCorrectCustomerInPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        assertEquals(
                customer.getUserId(),
                preview.customerId()
        );
    }

    @Test
    void shouldIncludeCorrectOrderItemsInPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        assertEquals(1, preview.items().size());

        OrderItem item = preview.items().getFirst();

        assertEquals(
                product.getProductId(),
                item.getProductId()
        );

        assertEquals(
                product.getProductName(),
                item.getProductName()
        );

        assertEquals(
                ProductCategory.VEGETABLES,
                item.getCategory()
        );

        assertEquals(
                new BigDecimal("500.00"),
                item.getUnitPrice()
        );

        assertEquals(4, item.getQuantity());

        assertEquals(
                new BigDecimal("2000.00"),
                item.getSubtotal()
        );
    }

    @Test
    void shouldIncludeCorrectBillInPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        BillSummary bill = preview.billSummary();

        assertEquals(
                new BigDecimal("2000.00"),
                bill.getProductTotal()
        );

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(
                        bill.getDiscount())
        );

        assertEquals(
                new BigDecimal("300.00"),
                bill.getDeliveryFee()
        );

        assertEquals(
                new BigDecimal("100.00"),
                bill.getTax()
        );

        assertEquals(
                new BigDecimal("2400.00"),
                bill.getFinalAmount()
        );
    }

    @Test
    void shouldRejectPreviewAfterQuantityChange()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        cartController.updateQuantity(
                product.getProductId(), 6);

        assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        preview,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(6, cartController.getTotalQuantity());

        assertEquals(20, getStock());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldRejectPreviewAfterPriceChange()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        productModel.updateProduct(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                new BigDecimal("600.00"),
                20
        );

        assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        preview,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertFalse(cartController.isEmpty());

        assertEquals(20, getStock());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldRejectPreviewAfterAvailabilityChange()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        productModel.updateStock(
                product.getProductId(), 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        preview,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertFalse(cartController.isEmpty());

        assertEquals(0, getStock());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }


    @Test
    void shouldRejectAnotherCustomersPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        Customer anotherCustomer = createCustomer();

        loginCustomer(anotherCustomer);

        addToCart(4);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> orderController.placeOrder(
                        preview,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(
                "Checkout information is no longer valid.",
                exception.getMessage()
        );

        assertEquals(20, getStock());

        assertFalse(cartController.isEmpty());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }


    @Test
    void shouldRejectNullCheckoutPreview()
            throws SQLException {

        addToCart(4);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        null,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertEquals(20, getStock());

        assertFalse(cartController.isEmpty());
    }

    @Test
    void shouldPlaceOrderUsingValidPreview()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        LocalDate deliveryDate =
                LocalDate.now().plusDays(1);

        Order order = orderController.placeOrder(
                preview,
                deliveryDate,
                DeliveryTimeSlot.MORNING
        );

        assertNotNull(order);

        assertEquals(
                customer.getUserId(),
                order.getCustomerDetails().getCustomerId()
        );

        assertEquals(
                OrderStatus.PENDING,
                order.getStatus()
        );

        assertEquals(
                deliveryDate,
                order.getDeliveryDate()
        );

        assertEquals(
                DeliveryTimeSlot.MORNING,
                order.getDeliveryTimeSlot()
        );

        assertEquals(
                preview.billSummary().getFinalAmount(),
                order.getBillSummary().getFinalAmount()
        );

        assertEquals(16, getStock());

        Order savedOrder =
                orderModel.findById(order.getOrderId());

        assertNotNull(savedOrder);

        Invoice invoice = new InvoiceModel()
                .findByOrderId(order.getOrderId());

        assertNotNull(invoice);

        assertEquals(
                order.getOrderId(),
                invoice.getOrder().getOrderId()
        );
    }

    @Test
    void shouldPreserveCartAfterFailedPreviewCheckout()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        assertThrows(
                IllegalArgumentException.class,
                () -> orderController.placeOrder(
                        preview,
                        LocalDate.now(),
                        DeliveryTimeSlot.MORNING
                )
        );

        assertFalse(cartController.isEmpty());

        assertEquals(1, cartController.getItemCount());

        assertEquals(4, cartController.getTotalQuantity());

        assertEquals(20, getStock());

        assertTrue(
                orderController.getCustomerOrders().isEmpty()
        );
    }

    @Test
    void shouldClearCartAfterSuccessfulPreviewCheckout()
            throws SQLException {

        addToCart(4);

        OrderController.CheckoutPreview preview =
                orderController.prepareCheckout();

        orderController.placeOrder(
                preview,
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );

        assertTrue(cartController.isEmpty());

        assertEquals(0, cartController.getItemCount());

        assertEquals(0, cartController.getTotalQuantity());

        assertEquals(16, getStock());

        assertEquals(
                1,
                orderController.getCustomerOrders().size()
        );
    }
}
