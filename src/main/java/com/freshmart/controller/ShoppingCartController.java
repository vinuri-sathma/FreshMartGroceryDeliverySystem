
package com.freshmart.controller;

import com.freshmart.model.CartItem;
import com.freshmart.model.OrderItem;
import com.freshmart.model.Product;
import com.freshmart.model.ProductModel;
import com.freshmart.model.ShoppingCart;
import com.freshmart.model.StockStatus;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCartController {

    private final AuthenticationController
            authenticationController;

    private final ProductModel productModel;

    public ShoppingCartController(
            AuthenticationController authenticationController) {

        if (authenticationController == null) {

            throw new IllegalArgumentException(
                    "Authentication controller is required.");
        }

        this.authenticationController =
                authenticationController;

        this.productModel = new ProductModel();
    }

    // Add a product using its latest database information.
    public void addProduct(String productId, int quantity)
            throws SQLException {

        ShoppingCart cart = getCart();

        validateQuantity(quantity);

        Product product = findAvailableProduct(productId);

        cart.addProduct(product, quantity);
    }

    // Update the quantity after checking available stock.
    public void updateQuantity(String productId, int quantity)
            throws SQLException {

        ShoppingCart cart = getCart();

        validateQuantity(quantity);

        if (!cart.containsProduct(productId)) {

            throw new IllegalArgumentException(
                    "Product not found in cart.");
        }

        Product product = findAvailableProduct(productId);

        cart.updateProduct(product, quantity);
    }

    public void removeProduct(String productId) {

        ShoppingCart cart = getCart();

        if (!cart.containsProduct(productId)) {

            throw new IllegalArgumentException(
                    "Product not found in cart.");
        }

        cart.removeProduct(productId);
    }

    public List<CartItem> getCartItems() {

        return getCart().getItems();
    }

    public int getItemCount() {

        return getCart().getItemCount();
    }

    public long getTotalQuantity() {

        return getCart().getTotalQuantity();
    }

    public BigDecimal getProductTotal() {

        return getCart().getProductTotal();
    }

    public boolean isEmpty() {

        return getCart().isEmpty();
    }

    public void clearCart() {

        getCart().clear();
    }

    // Refresh prices and stock information before checkout.
    public boolean refreshCart() throws SQLException {

        ShoppingCart cart = getCart();

        List<CartItem> currentItems = cart.getItems();

        List<CartItem> refreshedItems = new ArrayList<>();

        boolean priceChanged = false;

        for (CartItem item : currentItems) {

            Product latestProduct = findAvailableProduct(
                    item.getProduct().getProductId());

            CartItem refreshedItem = new CartItem(
                    latestProduct,
                    item.getQuantity()
            );

            if (latestProduct.getUnitPrice().compareTo(
                    item.getProduct().getUnitPrice()) != 0

                    || latestProduct.getCategory()
                    != item.getProduct().getCategory()

                    || !latestProduct.getProductName().equals(
                    item.getProduct().getProductName())) {

                priceChanged = true;
            }

            refreshedItems.add(refreshedItem);
        }

        // Apply changes only after every item passes validation.
        for (CartItem item : refreshedItems) {

            cart.updateProduct(
                    item.getProduct(),
                    item.getQuantity()
            );
        }

        return priceChanged;
    }

    // Prepare validated product snapshots for order placement.
    public List<OrderItem> prepareOrderItems()
            throws SQLException {

        ShoppingCart cart = getCart();

        if (cart.isEmpty()) {

            throw new IllegalArgumentException(
                    "Shopping cart is empty.");
        }

        boolean priceChanged = refreshCart();

        if (priceChanged) {

            throw new IllegalStateException(
                    "Product information has changed. " +
                            "Please review your cart before continuing.");
        }

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem item : cart.getItems()) {

            orderItems.add(new OrderItem(item));
        }

        return List.copyOf(orderItems);
    }

    private Product findAvailableProduct(String productId)
            throws SQLException {

        if (productId == null || productId.isBlank()) {

            throw new IllegalArgumentException(
                    "Product ID is required.");
        }

        Product product = productModel.findById(productId);

        if (product == null) {

            throw new IllegalArgumentException(
                    "Product is no longer available.");
        }

        if (product.getStockStatus() != StockStatus.IN_STOCK) {

            throw new IllegalArgumentException(
                    product.getProductName() +
                            " is not available for ordering.");
        }

        return product;
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }
    }

    // Restrict cart operations to authenticated customers.
    private ShoppingCart getCart() {

        if (!authenticationController.isCustomer()) {

            throw new IllegalStateException(
                    "Please log in as a customer.");
        }

        return authenticationController.getShoppingCart();
    }
}
