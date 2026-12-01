package com.freshmart.model;

import java.math.BigDecimal;

public class Product {

    private final String productId;
    private String productName;
    private ProductCategory category;
    private BigDecimal unitPrice;
    private int stockQuantity;

    public Product(String productId, String productName,
                   ProductCategory category, BigDecimal unitPrice,
                   int stockQuantity) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID is required.");
        }

        this.productId = productId;
        setProductName(productName);
        setCategory(category);
        setUnitPrice(unitPrice);
        setStockQuantity(stockQuantity);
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

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setProductName(String productName) {
        if (productName == null ||
                productName.trim().length() < 2 ||
                productName.trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Product name must contain 2 to 100 characters.");
        }

        this.productName = productName.trim();
    }

    public void setCategory(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category is required.");
        }

        this.category = category;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null ||
                unitPrice.compareTo(BigDecimal.ZERO) <= 0 ||
                unitPrice.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Unit price must be positive with up to two decimal places.");
        }

        this.unitPrice = unitPrice;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        this.stockQuantity = stockQuantity;
    }

    // Determine stock status based on the available quantity.
    public StockStatus getStockStatus() {
        if (stockQuantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }

        if (stockQuantity <= 5) {
            return StockStatus.LOW_STOCK;
        }

        return StockStatus.IN_STOCK;
    }
}
