package com.freshmart.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final Map<String, CartItem> items;

    public ShoppingCart() {
        items = new LinkedHashMap<>();
    }

    public void addProduct(Product product, int quantity) {

        if (product == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product or quantity.");
        }

        String productId = product.getProductId();

        int newQuantity = quantity;

        if (items.containsKey(productId)) {

            CartItem existingItem = items.get(productId);

            try {
                newQuantity = Math.addExact(
                        existingItem.getQuantity(), quantity);

            } catch (ArithmeticException exception) {

                throw new IllegalArgumentException(
                        "Requested quantity is too large.");
            }
        }

        items.put(productId,
                new CartItem(copyProduct(product), newQuantity));
    }

    public void updateQuantity(String productId, int quantity) {

        CartItem item = items.get(productId);

        if (item == null) {
            throw new IllegalArgumentException(
                    "Product not found in cart.");
        }

        item.setQuantity(quantity);
    }

    // Update a cart item using the latest product information.
    public void updateProduct(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product is required.");
        }

        String productId = product.getProductId();

        if (!items.containsKey(productId)) {
            throw new IllegalArgumentException(
                    "Product not found in cart.");
        }

        items.put(productId,
                new CartItem(copyProduct(product), quantity));
    }

    public void removeProduct(String productId) {
        items.remove(productId);
    }

    public boolean containsProduct(String productId) {
        return items.containsKey(productId);
    }

    public int getQuantity(String productId) {

        CartItem item = items.get(productId);

        return item == null ? 0 : item.getQuantity();
    }

    // Return copies to protect the internal cart data.
    public List<CartItem> getItems() {

        return items.values().stream()
                .map(item -> new CartItem(
                        copyProduct(item.getProduct()),
                        item.getQuantity()))
                .toList();
    }

    public int getItemCount() {
        return items.size();
    }

    public long getTotalQuantity() {

        long totalQuantity = 0;

        for (CartItem item : items.values()) {
            totalQuantity += item.getQuantity();
        }

        return totalQuantity;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    // Calculate the total value of all cart items.
    public BigDecimal getProductTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items.values()) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    private Product copyProduct(Product product) {

        return new Product(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getUnitPrice(),
                product.getStockQuantity()
        );
    }
}
