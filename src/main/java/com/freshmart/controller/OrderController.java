package com.freshmart.controller;

import com.freshmart.model.BillSummary;
import com.freshmart.model.BillingCalculator;
import com.freshmart.model.Customer;
import com.freshmart.model.DeliveryTimeSlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.OrderModel;
import com.freshmart.model.OrderStatus;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrderController {

    private final AuthenticationController
            authenticationController;

    private final ShoppingCartController
            shoppingCartController;

    private final OrderModel orderModel;

    private final BillingCalculator billingCalculator;

    public OrderController(
            AuthenticationController authenticationController) {

        if (authenticationController == null) {

            throw new IllegalArgumentException(
                    "Authentication controller is required.");
        }

        this.authenticationController =
                authenticationController;

        shoppingCartController =
                new ShoppingCartController(
                        authenticationController);

        orderModel = new OrderModel();

        billingCalculator = new BillingCalculator();
    }

    // Calculate the bill before confirming the order.
    public BillSummary previewBill()
            throws SQLException {

        requireCustomer();

        List<OrderItem> items =
                shoppingCartController.prepareOrderItems();

        return billingCalculator.calculate(items);
    }

    // Place an order using the logged-in customer's cart.
    public Order placeOrder(
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot)
            throws SQLException {

        Customer customer = requireCustomer();

        if (deliveryDate == null ||
                !deliveryDate.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Delivery date must be tomorrow or later.");
        }

        if (deliveryTimeSlot == null) {

            throw new IllegalArgumentException(
                    "Delivery time slot is required.");
        }

        List<OrderItem> items =
                shoppingCartController.prepareOrderItems();

        Order order = orderModel.placeOrder(
                customer.getUserId(),
                items,
                deliveryDate,
                deliveryTimeSlot
        );

        // Clear the cart only after successful order placement.
        shoppingCartController.clearCart();

        return order;
    }

    public List<Order> getCustomerOrders()
            throws SQLException {

        Customer customer = requireCustomer();

        return orderModel.getOrdersByCustomer(
                customer.getUserId());
    }

    public Order getOrderDetails(String orderId)
            throws SQLException {

        if (!authenticationController.isLoggedIn()) {

            throw new IllegalStateException(
                    "Please log in to continue.");
        }

        validateOrderId(orderId);

        Order order = orderModel.findById(orderId);

        if (order == null) {

            throw new IllegalArgumentException(
                    "Order was not found.");
        }

        if (authenticationController.isAdmin()) {

            return order;
        }

        Customer customer = requireCustomer();

        if (!order.getCustomerDetails()
                .getCustomerId()
                .equals(customer.getUserId())) {

            throw new IllegalArgumentException(
                    "Order was not found.");
        }

        return order;
    }

    public Order cancelOrder(String orderId)
            throws SQLException {

        Customer customer = requireCustomer();

        validateOrderId(orderId);

        return orderModel.cancelOrder(
                orderId,
                customer.getUserId());
    }

    public List<Order> getAllOrders()
            throws SQLException {

        requireAdmin();

        return orderModel.getAllOrders();
    }

    public List<Order> getOrdersByStatus(
            OrderStatus status)
            throws SQLException {

        requireAdmin();

        return orderModel.getOrdersByStatus(status);
    }

    public Order updateOrderStatus(
            String orderId,
            OrderStatus newStatus)
            throws SQLException {

        requireAdmin();

        validateOrderId(orderId);

        if (newStatus == null) {

            throw new IllegalArgumentException(
                    "Order status is required.");
        }

        return orderModel.updateOrderStatus(
                orderId, newStatus);
    }

    private void validateOrderId(String orderId) {

        if (orderId == null || orderId.isBlank()) {

            throw new IllegalArgumentException(
                    "Order ID is required.");
        }
    }

    // Restrict customer operations to the current customer.
    private Customer requireCustomer() {

        if (!(authenticationController.getCurrentUser()
                instanceof Customer customer)) {

            throw new IllegalStateException(
                    "Please log in as a customer.");
        }

        return customer;
    }

    private void requireAdmin() {

        if (!authenticationController.isAdmin()) {

            throw new IllegalStateException(
                    "Administrator access is required.");
        }
    }
}
