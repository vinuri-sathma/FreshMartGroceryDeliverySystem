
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

    // Store the order information reviewed by the customer.
    public record CheckoutPreview(
            String customerId,
            List<OrderItem> items,
            BillSummary billSummary) {

        public CheckoutPreview {

            if (customerId == null || customerId.isBlank()
                    || items == null || items.isEmpty()
                    || billSummary == null) {

                throw new IllegalArgumentException(
                        "Invalid checkout information.");
            }

            items = List.copyOf(items);
        }
    }

    public CheckoutPreview prepareCheckout()
            throws SQLException {

        Customer customer = requireCustomer();

        List<OrderItem> items =
                shoppingCartController.prepareOrderItems();

        BillSummary billSummary =
                billingCalculator.calculate(items);

        return new CheckoutPreview(
                customer.getUserId(),
                items,
                billSummary);
    }

    // Calculate the bill before confirming the order.
    public BillSummary previewBill()
            throws SQLException {

        return prepareCheckout().billSummary();
    }

    // Place an order using the logged-in customer's cart.
    public Order placeOrder(
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot)
            throws SQLException {

        Customer customer = requireCustomer();

        validateDeliveryDetails(
                deliveryDate, deliveryTimeSlot);

        List<OrderItem> items =
                shoppingCartController.prepareOrderItems();

        return completeOrder(
                customer,
                items,
                deliveryDate,
                deliveryTimeSlot);
    }

    // Verify the reviewed checkout information before placing an order.
    public Order placeOrder(
            CheckoutPreview preview,
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot)
            throws SQLException {

        Customer customer = requireCustomer();

        if (preview == null) {

            throw new IllegalArgumentException(
                    "Checkout information is required.");
        }

        if (!customer.getUserId().equals(
                preview.customerId())) {

            throw new IllegalStateException(
                    "Checkout information is no longer valid.");
        }

        validateDeliveryDetails(
                deliveryDate, deliveryTimeSlot);

        List<OrderItem> currentItems =
                shoppingCartController.prepareOrderItems();

        BillSummary currentBill =
                billingCalculator.calculate(currentItems);

        if (!sameOrderItems(
                preview.items(), currentItems)

                || !sameBill(
                preview.billSummary(), currentBill)) {

            throw new IllegalStateException(
                    "Order information has changed. "
                            + "Please review your cart again.");
        }

        return completeOrder(
                customer,
                currentItems,
                deliveryDate,
                deliveryTimeSlot);
    }

    private Order completeOrder(
            Customer customer,
            List<OrderItem> items,
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot)
            throws SQLException {

        Order order = orderModel.placeOrder(
                customer.getUserId(),
                items,
                deliveryDate,
                deliveryTimeSlot);

        // Clear the cart only after successful order placement.
        shoppingCartController.clearCart();

        return order;
    }

    private void validateDeliveryDetails(
            LocalDate deliveryDate,
            DeliveryTimeSlot deliveryTimeSlot) {

        if (deliveryDate == null ||
                !deliveryDate.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Delivery date must be tomorrow or later.");
        }

        if (deliveryTimeSlot == null) {

            throw new IllegalArgumentException(
                    "Delivery time slot is required.");
        }
    }

    private boolean sameOrderItems(
            List<OrderItem> reviewedItems,
            List<OrderItem> currentItems) {

        if (reviewedItems.size() != currentItems.size()) {
            return false;
        }

        for (int index = 0;
             index < reviewedItems.size();
             index++) {

            OrderItem reviewed = reviewedItems.get(index);

            OrderItem current = currentItems.get(index);

            if (!reviewed.getProductId().equals(
                    current.getProductId())

                    || !reviewed.getProductName().equals(
                    current.getProductName())

                    || reviewed.getCategory()
                    != current.getCategory()

                    || reviewed.getUnitPrice().compareTo(
                    current.getUnitPrice()) != 0

                    || reviewed.getQuantity()
                    != current.getQuantity()) {

                return false;
            }
        }

        return true;
    }

    private boolean sameBill(
            BillSummary reviewed,
            BillSummary current) {

        return reviewed.getProductTotal().compareTo(
                current.getProductTotal()) == 0

                && reviewed.getDiscount().compareTo(
                current.getDiscount()) == 0

                && reviewed.getDeliveryFee().compareTo(
                current.getDeliveryFee()) == 0

                && reviewed.getTax().compareTo(
                current.getTax()) == 0

                && reviewed.getFinalAmount().compareTo(
                current.getFinalAmount()) == 0;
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
