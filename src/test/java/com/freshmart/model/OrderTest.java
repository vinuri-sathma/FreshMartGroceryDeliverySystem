package com.freshmart.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private final LocalDateTime orderDate =
            LocalDateTime.now().withNano(0);

    private final CustomerDetails customerDetails =
            new CustomerDetails(
                    "CUS-0001",
                    "200012345678",
                    "Test Customer",
                    "0771234567",
                    "Colombo, Sri Lanka",
                    "customer@example.com"
            );

    private final List<OrderItem> items = List.of(
            new OrderItem(
                    "PRD-0001",
                    "Carrots",
                    ProductCategory.VEGETABLES,
                    new BigDecimal("500.00"),
                    4
            )
    );

    private final BillSummary billSummary =
            new BillingCalculator().calculate(items);

    private Order createOrder(OrderStatus status) {

        return new Order(
                "ORD-0001",
                customerDetails,
                items,
                orderDate,
                orderDate.toLocalDate().plusDays(1),
                DeliveryTimeSlot.MORNING,
                billSummary,
                status
        );
    }

    @Test
    void shouldCreateValidOrder() {

        Order order = createOrder(OrderStatus.PENDING);

        assertEquals("ORD-0001", order.getOrderId());
        assertEquals(customerDetails, order.getCustomerDetails());
        assertEquals(items, order.getItems());
        assertEquals(orderDate, order.getOrderDate());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(billSummary, order.getBillSummary());
        assertEquals(DeliveryTimeSlot.MORNING,
                order.getDeliveryTimeSlot());
        assertEquals(orderDate.toLocalDate().plusDays(1),
                order.getDeliveryDate());
    }

    @Test
    void shouldRejectEmptyOrderId() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "",
                        customerDetails,
                        items,
                        orderDate,
                        orderDate.toLocalDate().plusDays(1),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingCustomerDetails() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        null,
                        items,
                        orderDate,
                        orderDate.toLocalDate().plusDays(1),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectEmptyOrderItems() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        List.of(),
                        orderDate,
                        orderDate.toLocalDate().plusDays(1),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingOrderDate() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        null,
                        LocalDate.now().plusDays(1),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectSameDayDelivery() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        orderDate,
                        orderDate.toLocalDate(),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectPastDeliveryDate() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        orderDate,
                        orderDate.toLocalDate().minusDays(1),
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingDeliveryDate() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        orderDate,
                        null,
                        DeliveryTimeSlot.MORNING,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingDeliveryTimeSlot() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        orderDate,
                        orderDate.toLocalDate().plusDays(1),
                        null,
                        billSummary,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingBillSummary() {

        assertThrows(IllegalArgumentException.class,
                () -> new Order(
                        "ORD-0001",
                        customerDetails,
                        items,
                        orderDate,
                        orderDate.toLocalDate().plusDays(1),
                        DeliveryTimeSlot.MORNING,
                        null,
                        OrderStatus.PENDING
                ));
    }

    @Test
    void shouldRejectMissingOrderStatus() {

        assertThrows(IllegalArgumentException.class,
                () -> createOrder(null));
    }

    @Test
    void shouldCancelPendingOrder() {

        Order order = createOrder(OrderStatus.PENDING);

        assertTrue(order.canCancel());

        order.cancel();

        assertEquals(OrderStatus.CANCELLED,
                order.getStatus());
    }

    @Test
    void shouldCancelConfirmedOrder() {

        Order order = createOrder(OrderStatus.CONFIRMED);

        assertTrue(order.canCancel());

        order.cancel();

        assertEquals(OrderStatus.CANCELLED,
                order.getStatus());
    }

    @Test
    void shouldCancelPreparingOrder() {

        Order order = createOrder(OrderStatus.PREPARING);

        assertTrue(order.canCancel());

        order.cancel();

        assertEquals(OrderStatus.CANCELLED,
                order.getStatus());
    }

    @Test
    void shouldRejectOutForDeliveryCancellation() {

        Order order =
                createOrder(OrderStatus.OUT_FOR_DELIVERY);

        assertFalse(order.canCancel());

        assertThrows(IllegalStateException.class,
                order::cancel);

        assertEquals(OrderStatus.OUT_FOR_DELIVERY,
                order.getStatus());
    }

    @Test
    void shouldRejectDeliveredOrderCancellation() {

        Order order = createOrder(OrderStatus.DELIVERED);

        assertFalse(order.canCancel());

        assertThrows(IllegalStateException.class,
                order::cancel);
    }

    @Test
    void shouldRejectRepeatedCancellation() {

        Order order = createOrder(OrderStatus.PENDING);

        order.cancel();

        assertFalse(order.canCancel());

        assertThrows(IllegalStateException.class,
                order::cancel);
    }

    // Verify the complete order status lifecycle.
    @Test
    void shouldAllowValidStatusTransitions() {

        Order order = createOrder(OrderStatus.PENDING);

        order.updateStatus(OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED,
                order.getStatus());

        order.updateStatus(OrderStatus.PREPARING);

        assertEquals(OrderStatus.PREPARING,
                order.getStatus());

        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);

        assertEquals(OrderStatus.OUT_FOR_DELIVERY,
                order.getStatus());

        order.updateStatus(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED,
                order.getStatus());
    }

    @Test
    void shouldRejectSkippedStatus() {

        Order order = createOrder(OrderStatus.PENDING);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.PREPARING));

        assertEquals(OrderStatus.PENDING,
                order.getStatus());
    }

    @Test
    void shouldRejectBackwardStatusTransition() {

        Order order = createOrder(OrderStatus.PREPARING);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.CONFIRMED));

        assertEquals(OrderStatus.PREPARING,
                order.getStatus());
    }

    @Test
    void shouldRejectDeliveredOrderStatusUpdate() {

        Order order = createOrder(OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.PENDING));
    }

    @Test
    void shouldRejectCancelledOrderStatusUpdate() {

        Order order = createOrder(OrderStatus.CANCELLED);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.CONFIRMED));
    }

    @Test
    void shouldRejectNullStatusUpdate() {

        Order order = createOrder(OrderStatus.PENDING);

        assertThrows(IllegalArgumentException.class,
                () -> order.updateStatus(null));
    }

    @Test
    void shouldRejectDirectCancelledStatusUpdate() {

        Order order = createOrder(OrderStatus.PENDING);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.CANCELLED));
    }

    // Protect the original order items from modification.
    @Test
    void shouldProtectOrderItems() {

        Order order = createOrder(OrderStatus.PENDING);

        assertThrows(UnsupportedOperationException.class,
                () -> order.getItems().clear());

        assertEquals(1, order.getItems().size());
    }
}
