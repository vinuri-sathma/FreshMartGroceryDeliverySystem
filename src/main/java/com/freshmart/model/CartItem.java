package com.freshmart.model;

import java.math.BigDecimal;

public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product is required.");
        }

        this.product = product;
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (product.getStockStatus() != StockStatus.IN_STOCK) {
            throw new IllegalArgumentException(
                    "Product is not available for ordering.");
        }

        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds available stock.");
        }

        this.quantity = quantity;
    }

    // Calculate the total price of the cart item.
    public BigDecimal getSubtotal() {
        return product.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));
    }
}
