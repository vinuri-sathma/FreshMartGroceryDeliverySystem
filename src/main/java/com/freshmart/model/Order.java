package com.freshmart.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Order {

    private final String orderId;
    private final CustomerDetails customerDetails;
    private final List<OrderItem> items;
    private final LocalDateTime orderDate;
    private final LocalDate deliveryDate;
    private final DeliveryTimeSlot deliveryTimeSlot;
    private final BillSummary billSummary;

    private OrderStatus status;

    public Order(String orderId,
                 CustomerDetails customerDetails,
                 List<OrderItem> items,
                 LocalDateTime orderDate,
                 LocalDate deliveryDate,
                 DeliveryTimeSlot deliveryTimeSlot,
                 BillSummary billSummary,
                 OrderStatus status) {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        if (customerDetails == null) {
            throw new IllegalArgumentException(
                    "Customer details are required.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product.");
        }

        if (orderDate == null) {
            throw new IllegalArgumentException(
                    "Order date is required.");
        }

        if (deliveryDate == null ||
                !deliveryDate.isAfter(orderDate.toLocalDate())) {

            throw new IllegalArgumentException(
                    "Delivery date must be after the order date.");
        }

        if (deliveryTimeSlot == null) {
            throw new IllegalArgumentException(
                    "Delivery time slot is required.");
        }

        if (billSummary == null || status == null) {
            throw new IllegalArgumentException(
                    "Bill summary and order status are required.");
        }

        this.orderId = orderId;
        this.customerDetails = customerDetails;
        this.items = List.copyOf(items);
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.billSummary = billSummary;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public CustomerDetails getCustomerDetails() {
        return customerDetails;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public DeliveryTimeSlot getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public BillSummary getBillSummary() {
        return billSummary;
    }

    public OrderStatus getStatus() {
        return status;
    }

    // Check whether the customer can cancel the order.
    public boolean canCancel() {
        return status == OrderStatus.PENDING ||
                status == OrderStatus.CONFIRMED ||
                status == OrderStatus.PREPARING;
    }

    public void cancel() {

        if (!canCancel()) {
            throw new IllegalStateException(
                    "This order cannot be cancelled.");
        }

        status = OrderStatus.CANCELLED;
    }

    // Allow only valid order status transitions.
    public void updateStatus(OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status is required.");
        }

        boolean validTransition = switch (status) {

            case PENDING ->
                    newStatus == OrderStatus.CONFIRMED;

            case CONFIRMED ->
                    newStatus == OrderStatus.PREPARING;

            case PREPARING ->
                    newStatus == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition.");
        }

        status = newStatus;
    }
}
