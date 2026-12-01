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

        if (items.containsKey(productId)) {
            CartItem existingItem = items.get(productId);

            int newQuantity = Math.addExact(
                    existingItem.getQuantity(), quantity);

            items.put(productId,
                    new CartItem(product, newQuantity));
        } else {
            items.put(productId,
                    new CartItem(product, quantity));
        }
    }

    public void updateQuantity(String productId, int quantity) {

        CartItem item = items.get(productId);

        if (item == null) {
            throw new IllegalArgumentException(
                    "Product not found in cart.");
        }

        item.setQuantity(quantity);
    }

    public void removeProduct(String productId) {
        items.remove(productId);
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public int getItemCount() {
        return items.size();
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
}
