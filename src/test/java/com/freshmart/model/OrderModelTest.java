
package com.freshmart.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class OrderModelTest {

    private final OrderModel orderModel = new OrderModel();
    private final ProductModel productModel = new ProductModel();
    private final CustomerModel customerModel = new CustomerModel();

    private final List<String> productIds = new ArrayList<>();
    private final List<String> customerIds = new ArrayList<>();

    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() throws SQLException {

        customer = createCustomer();

        product = createProduct(
                ProductCategory.VEGETABLES, 20);
    }

    private Customer createCustomer() throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L,
                        1000000000000L));

        Customer newCustomer = customerModel.registerCustomer(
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

    private Product createProduct(
            ProductCategory category,
            int stock) throws SQLException {

        Product newProduct = productModel.addProduct(
                "Test Product " + UUID.randomUUID(),
                category,
                new BigDecimal("500.00"),
                stock
        );

        productIds.add(newProduct.getProductId());

        return newProduct;
    }

    private OrderItem createItem(Product product, int quantity) {

        return new OrderItem(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getUnitPrice(),
                quantity
        );
    }

    private Order placeOrder(int quantity) throws SQLException {

        return orderModel.placeOrder(
                customer.getUserId(),
                List.of(createItem(product, quantity)),
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );
    }

    private int getStock() throws SQLException {

        return productModel.findById(
                product.getProductId()).getStockQuantity();
    }

    // Remove only records created by these tests.
    @AfterEach
    void cleanUp() throws SQLException {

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

                    deleteRecords(connection,
                            "DELETE FROM orders WHERE customer_id = ?",
                            customerId);
                }

                for (String productId : productIds) {

                    deleteRecords(connection,
                            "DELETE FROM products WHERE product_id = ?",
                            productId);
                }

                for (String customerId : customerIds) {

                    deleteRecords(connection,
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
    void shouldPlaceValidOrder() throws SQLException {

        Order order = placeOrder(4);

        assertNotNull(order);
        assertTrue(order.getOrderId().startsWith("ORD-"));
        assertEquals(OrderStatus.PENDING, order.getStatus());

        assertEquals(customer.getUserId(),
                order.getCustomerDetails().getCustomerId());

        assertEquals(1, order.getItems().size());
        assertEquals(4, order.getItems().getFirst().getQuantity());
    }

    @Test
    void shouldPersistOrderDetails() throws SQLException {

        Order order = placeOrder(4);

        Order saved = orderModel.findById(order.getOrderId());

        assertNotNull(saved);
        assertEquals(order.getOrderId(), saved.getOrderId());
        assertEquals(order.getDeliveryDate(), saved.getDeliveryDate());

        assertEquals(DeliveryTimeSlot.MORNING,
                saved.getDeliveryTimeSlot());

        assertEquals(product.getProductId(),
                saved.getItems().getFirst().getProductId());

        assertEquals(4, saved.getItems().getFirst().getQuantity());
    }

    @Test
    void shouldDeductStockAfterOrder() throws SQLException {

        placeOrder(4);

        assertEquals(16, getStock());
    }

    @Test
    void shouldCalculateCorrectBill() throws SQLException {

        BillSummary bill = placeOrder(4).getBillSummary();

        assertEquals(new BigDecimal("2000.00"),
                bill.getProductTotal());

        assertEquals(new BigDecimal("0.00"),
                bill.getDiscount());

        assertEquals(new BigDecimal("300.00"),
                bill.getDeliveryFee());

        assertEquals(new BigDecimal("100.00"),
                bill.getTax());

        assertEquals(new BigDecimal("2400.00"),
                bill.getFinalAmount());
    }

    @Test
    void shouldAllowMultipleCategories() throws SQLException {

        Product fruit = createProduct(
                ProductCategory.FRUITS, 20);

        Order order = orderModel.placeOrder(
                customer.getUserId(),
                List.of(
                        createItem(product, 4),
                        createItem(fruit, 5)
                ),
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.AFTERNOON
        );

        assertEquals(2, order.getItems().size());

        assertEquals(new BigDecimal("4500.00"),
                order.getBillSummary().getProductTotal());

        assertEquals(new BigDecimal("650.00"),
                order.getBillSummary().getDeliveryFee());

        assertEquals(new BigDecimal("5375.00"),
                order.getBillSummary().getFinalAmount());

        assertEquals(16, getStock());

        assertEquals(15, productModel.findById(
                fruit.getProductId()).getStockQuantity());
    }

    @Test
    void shouldRejectSameDayDelivery() throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(createItem(product, 4)),
                        LocalDate.now(),
                        DeliveryTimeSlot.MORNING
                ));

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectPastDeliveryDate() {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(createItem(product, 4)),
                        LocalDate.now().minusDays(1),
                        DeliveryTimeSlot.MORNING
                ));
    }

    @Test
    void shouldRejectMissingDeliverySlot() {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(createItem(product, 4)),
                        LocalDate.now().plusDays(1),
                        null
                ));
    }

    @Test
    void shouldRejectEmptyOrder() {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(),
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                ));
    }

    @Test
    void shouldRejectMissingCustomer() throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        "INVALID-CUSTOMER",
                        List.of(createItem(product, 4)),
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                ));

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectInsufficientStock() throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> placeOrder(21));

        assertEquals(20, getStock());

        assertTrue(orderModel.getOrdersByCustomer(
                customer.getUserId()).isEmpty());
    }

    @Test
    void shouldRejectLowStockProduct() throws SQLException {

        productModel.updateStock(product.getProductId(), 5);

        assertThrows(IllegalArgumentException.class,
                () -> placeOrder(4));

        assertEquals(5, getStock());
    }

    @Test
    void shouldRejectOutOfStockProduct() throws SQLException {

        productModel.updateStock(product.getProductId(), 0);

        assertThrows(IllegalArgumentException.class,
                () -> placeOrder(4));

        assertEquals(0, getStock());
    }

    @Test
    void shouldRejectRemovedProduct() throws SQLException {

        productModel.removeProduct(product.getProductId());

        assertThrows(IllegalArgumentException.class,
                () -> placeOrder(4));
    }

    @Test
    void shouldRejectOrderBelowMinimumValue() throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> placeOrder(3));

        assertEquals(20, getStock());

        assertTrue(orderModel.getOrdersByCustomer(
                customer.getUserId()).isEmpty());
    }

    @Test
    void shouldRejectChangedProductPrice() throws SQLException {

        productModel.updateProduct(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                new BigDecimal("600.00"),
                20
        );

        assertThrows(IllegalStateException.class,
                () -> placeOrder(4));

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectDuplicateOrderItems() {

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(
                                createItem(product, 4),
                                createItem(product, 4)
                        ),
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                ));
    }

    @Test
    void shouldLeaveStockUnchangedWhenOrderFails()
            throws SQLException {

        Product secondProduct = createProduct(
                ProductCategory.FRUITS, 5);

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.placeOrder(
                        customer.getUserId(),
                        List.of(
                                createItem(product, 4),
                                createItem(secondProduct, 5)
                        ),
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING
                ));

        assertEquals(20, getStock());

        assertEquals(5, productModel.findById(
                secondProduct.getProductId()).getStockQuantity());

        assertTrue(orderModel.getOrdersByCustomer(
                customer.getUserId()).isEmpty());
    }

    @Test
    void shouldRetrieveCustomerOrderHistory() throws SQLException {

        Order first = placeOrder(4);
        Order second = placeOrder(4);

        List<Order> orders = orderModel.getOrdersByCustomer(
                customer.getUserId());

        assertEquals(2, orders.size());

        assertTrue(orders.stream().anyMatch(order ->
                order.getOrderId().equals(first.getOrderId())));

        assertTrue(orders.stream().anyMatch(order ->
                order.getOrderId().equals(second.getOrderId())));
    }

    @Test
    void shouldExcludeOtherCustomerOrders() throws SQLException {

        placeOrder(4);

        Customer anotherCustomer = createCustomer();

        assertTrue(orderModel.getOrdersByCustomer(
                anotherCustomer.getUserId()).isEmpty());
    }

    @Test
    void shouldRetrieveAllOrders() throws SQLException {

        Order order = placeOrder(4);

        assertTrue(orderModel.getAllOrders().stream()
                .anyMatch(saved ->
                        saved.getOrderId().equals(order.getOrderId())));
    }

    @Test
    void shouldFilterOrdersByStatus() throws SQLException {

        Order order = placeOrder(4);

        orderModel.updateOrderStatus(
                order.getOrderId(), OrderStatus.CONFIRMED);

        assertTrue(orderModel.getOrdersByStatus(
                        OrderStatus.CONFIRMED).stream()
                .anyMatch(saved ->
                        saved.getOrderId().equals(order.getOrderId())));

        assertFalse(orderModel.getOrdersByStatus(
                        OrderStatus.PENDING).stream()
                .anyMatch(saved ->
                        saved.getOrderId().equals(order.getOrderId())));
    }

    @Test
    void shouldPersistStatusUpdate() throws SQLException {

        Order order = placeOrder(4);

        orderModel.updateOrderStatus(
                order.getOrderId(), OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED,
                orderModel.findById(order.getOrderId()).getStatus());
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws SQLException {

        Order order = placeOrder(4);

        assertThrows(IllegalStateException.class,
                () -> orderModel.updateOrderStatus(
                        order.getOrderId(), OrderStatus.DELIVERED));

        assertEquals(OrderStatus.PENDING,
                orderModel.findById(order.getOrderId()).getStatus());
    }

    @Test
    void shouldCancelOrderAndRestoreStock() throws SQLException {

        Order order = placeOrder(4);

        assertEquals(16, getStock());

        orderModel.cancelOrder(
                order.getOrderId(), customer.getUserId());

        assertEquals(20, getStock());

        assertEquals(OrderStatus.CANCELLED,
                orderModel.findById(order.getOrderId()).getStatus());
    }

    @Test
    void shouldRejectRepeatedCancellation() throws SQLException {

        Order order = placeOrder(4);

        orderModel.cancelOrder(
                order.getOrderId(), customer.getUserId());

        assertThrows(IllegalStateException.class,
                () -> orderModel.cancelOrder(
                        order.getOrderId(), customer.getUserId()));

        assertEquals(20, getStock());
    }

    @Test
    void shouldRejectCancellationByAnotherCustomer()
            throws SQLException {

        Order order = placeOrder(4);

        Customer anotherCustomer = createCustomer();

        assertThrows(IllegalArgumentException.class,
                () -> orderModel.cancelOrder(
                        order.getOrderId(),
                        anotherCustomer.getUserId()));

        assertEquals(16, getStock());

        assertEquals(OrderStatus.PENDING,
                orderModel.findById(order.getOrderId()).getStatus());
    }

    @Test
    void shouldRejectOutForDeliveryCancellation()
            throws SQLException {

        Order order = placeOrder(4);

        orderModel.updateOrderStatus(
                order.getOrderId(), OrderStatus.CONFIRMED);

        orderModel.updateOrderStatus(
                order.getOrderId(), OrderStatus.PREPARING);

        orderModel.updateOrderStatus(
                order.getOrderId(), OrderStatus.OUT_FOR_DELIVERY);

        assertThrows(IllegalStateException.class,
                () -> orderModel.cancelOrder(
                        order.getOrderId(), customer.getUserId()));

        assertEquals(16, getStock());

        assertEquals(OrderStatus.OUT_FOR_DELIVERY,
                orderModel.findById(order.getOrderId()).getStatus());
    }

    @Test
    void shouldPreserveOriginalProductDetails() throws SQLException {

        Order order = placeOrder(4);

        productModel.updateProduct(
                product.getProductId(),
                "Updated Product",
                ProductCategory.VEGETABLES,
                new BigDecimal("700.00"),
                16
        );

        Order saved = orderModel.findById(order.getOrderId());

        assertEquals(product.getProductName(),
                saved.getItems().getFirst().getProductName());

        assertEquals(new BigDecimal("500.00"),
                saved.getItems().getFirst().getUnitPrice());
    }

    @Test
    void shouldPreserveOriginalCustomerDetails() throws SQLException {

        Order order = placeOrder(4);

        customerModel.updateProfile(
                customer.getUserId(),
                customer.getFullName(),
                customer.getContactNumber(),
                "New Delivery Address",
                customer.getEmail()
        );

        Order saved = orderModel.findById(order.getOrderId());

        assertEquals("Colombo, Sri Lanka",
                saved.getCustomerDetails().getDeliveryAddress());
    }

    @Test
    void shouldUpdateStockStatusAfterOrder() throws SQLException {

        placeOrder(16);

        Product updated = productModel.findById(
                product.getProductId());

        assertEquals(4, updated.getStockQuantity());

        assertEquals(StockStatus.LOW_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldAllowOrderUsingAllAvailableStock()
            throws SQLException {

        placeOrder(20);

        Product updated = productModel.findById(
                product.getProductId());

        assertEquals(0, updated.getStockQuantity());

        assertEquals(StockStatus.OUT_OF_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldReturnNullForMissingOrder() throws SQLException {

        assertNull(orderModel.findById("INVALID-ORDER"));
    }

    @Test
    void shouldRollbackCancellationWhenStockRestorationFails()
            throws SQLException {

        Product secondProduct = createProduct(
                ProductCategory.VEGETABLES, 20);

        List<Product> sortedProducts = new ArrayList<>(
                List.of(product, secondProduct));

        sortedProducts.sort(
                Comparator.comparing(Product::getProductId));

        Product first = sortedProducts.get(0);
        Product second = sortedProducts.get(1);

        Order order = orderModel.placeOrder(
                customer.getUserId(),
                List.of(
                        createItem(first, 4),
                        createItem(second, 4)
                ),
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING
        );

        InvoiceModel invoiceModel = new InvoiceModel();

        Invoice originalInvoice =
                invoiceModel.findByOrderId(order.getOrderId());

        assertNotNull(originalInvoice);

        assertEquals(16, productModel.findById(
                first.getProductId()).getStockQuantity());

        assertEquals(16, productModel.findById(
                second.getProductId()).getStockQuantity());

        // Force the second stock restoration to exceed the INT limit.
        productModel.updateStock(
                second.getProductId(), Integer.MAX_VALUE);

        SQLException exception = assertThrows(
                SQLException.class,
                () -> orderModel.cancelOrder(
                        order.getOrderId(),
                        customer.getUserId()));

        assertEquals(1264, exception.getErrorCode());

        assertEquals(16, productModel.findById(
                first.getProductId()).getStockQuantity());

        assertEquals(Integer.MAX_VALUE,
                productModel.findById(
                        second.getProductId()).getStockQuantity());

        Order savedOrder =
                orderModel.findById(order.getOrderId());

        assertNotNull(savedOrder);

        assertEquals(OrderStatus.PENDING,
                savedOrder.getStatus());

        Invoice savedInvoice =
                invoiceModel.findByOrderId(order.getOrderId());

        assertNotNull(savedInvoice);

        assertEquals(originalInvoice.getInvoiceId(),
                savedInvoice.getInvoiceId());

        assertEquals(originalInvoice.getFinalAmount(),
                savedInvoice.getFinalAmount());
    }

    @Test
    void shouldPreventOversellingDuringConcurrentOrders()
            throws Exception {

        productModel.updateStock(
                product.getProductId(), 10);

        Customer secondCustomer = createCustomer();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> firstResult = executor.submit(
                    () -> attemptConcurrentOrder(
                            customer.getUserId(), ready, start));

            Future<Boolean> secondResult = executor.submit(
                    () -> attemptConcurrentOrder(
                            secondCustomer.getUserId(), ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            boolean firstSucceeded =
                    firstResult.get(60, TimeUnit.SECONDS);

            boolean secondSucceeded =
                    secondResult.get(60, TimeUnit.SECONDS);

            assertNotEquals(firstSucceeded, secondSucceeded);

            assertEquals(4, getStock());

            List<Order> firstOrders =
                    orderModel.getOrdersByCustomer(
                            customer.getUserId());

            List<Order> secondOrders =
                    orderModel.getOrdersByCustomer(
                            secondCustomer.getUserId());

            assertEquals(firstSucceeded ? 1 : 0,
                    firstOrders.size());

            assertEquals(secondSucceeded ? 1 : 0,
                    secondOrders.size());

            Order successfulOrder = firstSucceeded
                    ? firstOrders.getFirst()
                    : secondOrders.getFirst();

            assertEquals(6, successfulOrder.getItems()
                    .getFirst().getQuantity());

            Invoice invoice = new InvoiceModel()
                    .findByOrderId(successfulOrder.getOrderId());

            assertNotNull(invoice);

            assertEquals(StockStatus.LOW_STOCK,
                    productModel.findById(
                            product.getProductId()).getStockStatus());

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(executor.awaitTermination(
                    60, TimeUnit.SECONDS));
        }
    }

    private boolean attemptConcurrentOrder(
            String customerId,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {

        ready.countDown();

        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Concurrent order test did not start.");
        }

        try {

            new OrderModel().placeOrder(
                    customerId,
                    List.of(createItem(product, 6)),
                    LocalDate.now().plusDays(1),
                    DeliveryTimeSlot.MORNING
            );

            return true;

        } catch (IllegalArgumentException exception) {

            String message = exception.getMessage();

            if (message == null ||
                    (!message.contains(
                            "is not available for ordering.") &&
                            !message.contains("Insufficient stock"))) {

                throw exception;
            }

            return false;
        }
    }

    @Test
    void shouldPreventDuplicateConcurrentCancellation()
            throws Exception {

        Order order = placeOrder(4);

        assertEquals(16, getStock());

        Invoice originalInvoice = new InvoiceModel()
                .findByOrderId(order.getOrderId());

        assertNotNull(originalInvoice);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> firstResult = executor.submit(
                    () -> attemptConcurrentCancellation(
                            order.getOrderId(), ready, start));

            Future<Boolean> secondResult = executor.submit(
                    () -> attemptConcurrentCancellation(
                            order.getOrderId(), ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            boolean firstSucceeded =
                    firstResult.get(60, TimeUnit.SECONDS);

            boolean secondSucceeded =
                    secondResult.get(60, TimeUnit.SECONDS);

            assertNotEquals(firstSucceeded, secondSucceeded);

            assertEquals(20, getStock());

            assertEquals(OrderStatus.CANCELLED,
                    orderModel.findById(
                            order.getOrderId()).getStatus());

            Invoice invoice = new InvoiceModel()
                    .findByOrderId(order.getOrderId());

            assertNotNull(invoice);

            assertEquals(originalInvoice.getInvoiceId(),
                    invoice.getInvoiceId());

            assertEquals(originalInvoice.getFinalAmount(),
                    invoice.getFinalAmount());

            assertEquals(OrderStatus.CANCELLED,
                    invoice.getOrder().getStatus());

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(executor.awaitTermination(
                    60, TimeUnit.SECONDS));
        }
    }

    private boolean attemptConcurrentCancellation(
            String orderId,
            CountDownLatch ready,
            CountDownLatch start) throws Exception {

        ready.countDown();

        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Concurrent cancellation test did not start.");
        }

        try {

            new OrderModel().cancelOrder(
                    orderId, customer.getUserId());

            return true;

        } catch (IllegalStateException exception) {

            Order savedOrder =
                    orderModel.findById(orderId);

            if (savedOrder == null ||
                    savedOrder.getStatus() != OrderStatus.CANCELLED) {

                throw exception;
            }

            return false;
        }
    }
}
