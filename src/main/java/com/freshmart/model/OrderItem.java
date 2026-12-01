package com.freshmart.model;

import java.math.BigDecimal;

public class OrderItem {

    private final String productId;
    private final String productName;
    private final ProductCategory category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public OrderItem(String productId, String productName,
                     ProductCategory category,
                     BigDecimal unitPrice, int quantity) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID is required.");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category is required.");
        }

        if (unitPrice == null ||
                unitPrice.compareTo(BigDecimal.ZERO) <= 0 ||
                unitPrice.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Invalid unit price.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Invalid quantity.");
        }

        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public OrderItem(CartItem cartItem) {

        this(
                cartItem.getProduct().getProductId(),
                cartItem.getProduct().getProductName(),
                cartItem.getProduct().getCategory(),
                cartItem.getProduct().getUnitPrice(),
                cartItem.getQuantity()
        );
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    // Calculate the total price of the ordered item.
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
