package com.freshmart.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ShoppingCartTest {

    private Product createProduct() {
        return new Product(
                "PRD-0001",
                "Carrots",
                ProductCategory.VEGETABLES,
                new BigDecimal("500.00"),
                20
        );
    }

    @Test
    void testAddProduct() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(createProduct(), 4);

        assertEquals(1, cart.getItemCount());
        assertEquals(new BigDecimal("2000.00"),
                cart.getProductTotal());
    }

    @Test
    void testDuplicateProduct() {
        ShoppingCart cart = new ShoppingCart();
        Product product = createProduct();

        cart.addProduct(product, 2);
        cart.addProduct(product, 3);

        assertEquals(1, cart.getItemCount());
        assertEquals(5, cart.getItems().getFirst().getQuantity());
    }

    @Test
    void testUpdateQuantity() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(createProduct(), 4);
        cart.updateQuantity("PRD-0001", 6);

        assertEquals(new BigDecimal("3000.00"),
                cart.getProductTotal());
    }

    @Test
    void testRemoveProduct() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(createProduct(), 4);
        cart.removeProduct("PRD-0001");

        assertTrue(cart.isEmpty());
    }

    @Test
    void testExceedAvailableStock() {
        ShoppingCart cart = new ShoppingCart();

        assertThrows(IllegalArgumentException.class,
                () -> cart.addProduct(createProduct(), 21));
    }

    @Test
    void testLowStockProduct() {
        ShoppingCart cart = new ShoppingCart();
        Product product = createProduct();

        product.setStockQuantity(5);

        assertThrows(IllegalArgumentException.class,
                () -> cart.addProduct(product, 1));
    }

    @Test
    void testClearCart() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(createProduct(), 4);
        cart.clear();

        assertTrue(cart.isEmpty());
    }
}
