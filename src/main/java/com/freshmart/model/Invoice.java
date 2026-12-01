package com.freshmart.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public class Invoice {

    private final String invoiceId;
    private final Order order;
    private final LocalDateTime issuedDate;

    public Invoice(String invoiceId, Order order,
                   LocalDateTime issuedDate) {

        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException(
                    "Invoice ID is required.");
        }

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order details are required.");
        }

        if (issuedDate == null ||
                issuedDate.isBefore(order.getOrderDate())) {

            throw new IllegalArgumentException(
                    "Invalid invoice date.");
        }

        this.invoiceId = invoiceId;
        this.order = order;
        this.issuedDate = issuedDate;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public Order getOrder() {
        return order;
    }

    public LocalDateTime getIssuedDate() {
        return issuedDate;
    }

    public CustomerDetails getCustomerDetails() {
        return order.getCustomerDetails();
    }

    public List<OrderItem> getItems() {
        return order.getItems();
    }

    public BigDecimal getProductTotal() {
        return order.getBillSummary().getProductTotal();
    }

    public BigDecimal getDiscount() {
        return order.getBillSummary().getDiscount();
    }

    public BigDecimal getDeliveryFee() {
        return order.getBillSummary().getDeliveryFee();
    }

    public BigDecimal getTax() {
        return order.getBillSummary().getTax();
    }

    public BigDecimal getFinalAmount() {
        return order.getBillSummary().getFinalAmount();
    }
}
