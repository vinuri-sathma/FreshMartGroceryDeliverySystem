package com.freshmart.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Product createProduct(int quantity) {
        return new Product(
                "PRD-0001",
                "Carrots",
                ProductCategory.VEGETABLES,
                new BigDecimal("500.00"),
                quantity
        );
    }

    @Test
    void testOutOfStock() {
        assertEquals(StockStatus.OUT_OF_STOCK,
                createProduct(0).getStockStatus());
    }

    @Test
    void testLowStockMinimum() {
        assertEquals(StockStatus.LOW_STOCK,
                createProduct(1).getStockStatus());
    }

    @Test
    void testLowStockMaximum() {
        assertEquals(StockStatus.LOW_STOCK,
                createProduct(5).getStockStatus());
    }

    @Test
    void testInStockMinimum() {
        assertEquals(StockStatus.IN_STOCK,
                createProduct(6).getStockStatus());
    }

    @Test
    void testNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> createProduct(-1));
    }

    @Test
    void testInvalidPrice() {
        Product product = createProduct(10);

        assertThrows(IllegalArgumentException.class,
                () -> product.setUnitPrice(BigDecimal.ZERO));
    }

    @Test
    void testStockStatusUpdate() {
        Product product = createProduct(10);

        product.setStockQuantity(3);

        assertEquals(StockStatus.LOW_STOCK,
                product.getStockStatus());
    }
}
