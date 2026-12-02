package com.freshmart.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductModelTest {

    private final ProductModel productModel =
            new ProductModel();

    private final List<String> testProductIds =
            new ArrayList<>();

    private Product createProduct(
            String name,
            ProductCategory category,
            int quantity) throws SQLException {

        Product product = productModel.addProduct(
                name + " " + UUID.randomUUID(),
                category,
                new BigDecimal("500.00"),
                quantity
        );

        testProductIds.add(product.getProductId());

        return product;
    }

    // Remove only the products created during testing.
    @AfterEach
    void cleanUp() throws SQLException {

        String sql = """
                DELETE FROM products
                WHERE product_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (String productId : testProductIds) {

                statement.setString(1, productId);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldAddProductSuccessfully() throws SQLException {

        Product product = createProduct(
                "Test Carrot",
                ProductCategory.VEGETABLES,
                20
        );

        Product savedProduct = productModel.findById(
                product.getProductId());

        assertNotNull(savedProduct);

        assertEquals(
                product.getProductName(),
                savedProduct.getProductName());

        assertEquals(
                ProductCategory.VEGETABLES,
                savedProduct.getCategory());

        assertEquals(
                0,
                new BigDecimal("500.00")
                        .compareTo(savedProduct.getUnitPrice()));

        assertEquals(20, savedProduct.getStockQuantity());
    }

    @Test
    void shouldGenerateUniqueProductIds() throws SQLException {

        Product first = createProduct(
                "Test Apple",
                ProductCategory.FRUITS,
                20
        );

        Product second = createProduct(
                "Test Orange",
                ProductCategory.FRUITS,
                20
        );

        assertNotEquals(
                first.getProductId(),
                second.getProductId());

        assertTrue(first.getProductId().startsWith("PRD-"));
    }

    @Test
    void shouldRejectInvalidProductName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "",
                        ProductCategory.VEGETABLES,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectMissingCategory() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        null,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectZeroPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        BigDecimal.ZERO,
                        20
                )
        );
    }

    @Test
    void shouldRejectNegativePrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("-100.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectInvalidDecimalPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("100.123"),
                        20
                )
        );
    }

    @Test
    void shouldRejectPriceAboveDatabaseLimit() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("10000000000.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectNegativeStock() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.addProduct(
                        "Test Product",
                        ProductCategory.DAIRY,
                        new BigDecimal("500.00"),
                        -1
                )
        );
    }

    @Test
    void shouldUpdateProductDetails() throws SQLException {

        Product product = createProduct(
                "Test Milk",
                ProductCategory.DAIRY,
                20
        );

        productModel.updateProduct(
                product.getProductId(),
                "Updated Test Milk",
                ProductCategory.DAIRY,
                new BigDecimal("750.00"),
                30
        );

        Product updated = productModel.findById(
                product.getProductId());

        assertNotNull(updated);

        assertEquals(
                "Updated Test Milk",
                updated.getProductName());

        assertEquals(
                0,
                new BigDecimal("750.00")
                        .compareTo(updated.getUnitPrice()));

        assertEquals(30, updated.getStockQuantity());
    }

    @Test
    void shouldRejectUpdateOfMissingProduct() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.updateProduct(
                        "MISSING-PRODUCT",
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldSetOutOfStockAtZero() throws SQLException {

        Product product = createProduct(
                "Test Banana",
                ProductCategory.FRUITS,
                20
        );

        Product updated = productModel.updateStock(
                product.getProductId(), 0);

        assertEquals(0, updated.getStockQuantity());

        assertEquals(
                StockStatus.OUT_OF_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldSetLowStockAtOne() throws SQLException {

        Product product = createProduct(
                "Test Banana",
                ProductCategory.FRUITS,
                20
        );

        Product updated = productModel.updateStock(
                product.getProductId(), 1);

        assertEquals(
                StockStatus.LOW_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldSetLowStockAtFive() throws SQLException {

        Product product = createProduct(
                "Test Banana",
                ProductCategory.FRUITS,
                20
        );

        Product updated = productModel.updateStock(
                product.getProductId(), 5);

        assertEquals(
                StockStatus.LOW_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldSetInStockAtSix() throws SQLException {

        Product product = createProduct(
                "Test Banana",
                ProductCategory.FRUITS,
                0
        );

        Product updated = productModel.updateStock(
                product.getProductId(), 6);

        assertEquals(
                StockStatus.IN_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldRejectNegativeStockUpdate() throws SQLException {

        Product product = createProduct(
                "Test Cheese",
                ProductCategory.DAIRY,
                20
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.updateStock(
                        product.getProductId(), -5)
        );

        assertEquals(
                20,
                productModel.findById(
                        product.getProductId()).getStockQuantity());
    }

    @Test
    void shouldRetrieveActiveProducts() throws SQLException {

        Product product = createProduct(
                "Test Soap",
                ProductCategory.HOUSEHOLD_ESSENTIALS,
                20
        );

        List<Product> products =
                productModel.getAllProducts();

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(product.getProductId())));
    }

    @Test
    void shouldFilterProductsByCategory() throws SQLException {

        Product vegetable = createProduct(
                "Test Potato",
                ProductCategory.VEGETABLES,
                20
        );

        Product fruit = createProduct(
                "Test Mango",
                ProductCategory.FRUITS,
                20
        );

        List<Product> products =
                productModel.getProductsByCategory(
                        ProductCategory.VEGETABLES);

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(vegetable.getProductId())));

        assertFalse(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(fruit.getProductId())));

        assertTrue(products.stream().allMatch(
                item -> item.getCategory()
                        == ProductCategory.VEGETABLES));
    }

    @Test
    void shouldFilterProductsByStockStatus() throws SQLException {

        Product lowStock = createProduct(
                "Test Yogurt",
                ProductCategory.DAIRY,
                3
        );

        Product inStock = createProduct(
                "Test Butter",
                ProductCategory.DAIRY,
                20
        );

        List<Product> products =
                productModel.getProductsByStockStatus(
                        StockStatus.LOW_STOCK);

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(lowStock.getProductId())));

        assertFalse(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(inStock.getProductId())));

        assertTrue(products.stream().allMatch(
                item -> item.getStockStatus()
                        == StockStatus.LOW_STOCK));
    }

    @Test
    void shouldSearchProductsByName() throws SQLException {

        Product product = createProduct(
                "Test Pineapple",
                ProductCategory.FRUITS,
                20
        );

        List<Product> products =
                productModel.searchProducts(
                        product.getProductName());

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(product.getProductId())));
    }

    @Test
    void shouldSupportCaseInsensitiveSearch()
            throws SQLException {

        Product product = createProduct(
                "Test Strawberry",
                ProductCategory.FRUITS,
                20
        );

        List<Product> products =
                productModel.searchProducts(
                        product.getProductName().toUpperCase(
                                java.util.Locale.ROOT));

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(product.getProductId())));
    }

    @Test
    void shouldSearchProductsById() throws SQLException {

        Product product = createProduct(
                "Test Tomato",
                ProductCategory.VEGETABLES,
                20
        );

        List<Product> products =
                productModel.searchProducts(
                        product.getProductId());

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(product.getProductId())));
    }

    @Test
    void shouldReturnEmptySearchResults() throws SQLException {

        List<Product> products =
                productModel.searchProducts(
                        UUID.randomUUID().toString());

        assertTrue(products.isEmpty());
    }

    @Test
    void shouldReturnAllProductsForEmptySearch()
            throws SQLException {

        Product product = createProduct(
                "Test Onion",
                ProductCategory.VEGETABLES,
                20
        );

        List<Product> products =
                productModel.searchProducts("");

        assertTrue(products.stream().anyMatch(
                item -> item.getProductId()
                        .equals(product.getProductId())));
    }

    @Test
    void shouldRemoveProductUsingSoftDelete()
            throws SQLException {

        Product product = createProduct(
                "Test Detergent",
                ProductCategory.HOUSEHOLD_ESSENTIALS,
                20
        );

        productModel.removeProduct(
                product.getProductId());

        assertNull(productModel.findById(
                product.getProductId()));

        String sql = """
                SELECT is_active
                FROM products
                WHERE product_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product.getProductId());

            try (ResultSet result = statement.executeQuery()) {

                assertTrue(result.next());
                assertFalse(result.getBoolean("is_active"));
            }
        }
    }

    @Test
    void shouldExcludeRemovedProductsFromSearch()
            throws SQLException {

        Product product = createProduct(
                "Test Removed Product",
                ProductCategory.FRUITS,
                20
        );

        productModel.removeProduct(
                product.getProductId());

        List<Product> products =
                productModel.searchProducts(
                        product.getProductId());

        assertTrue(products.isEmpty());
    }

    @Test
    void shouldRejectRemovingMissingProduct() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productModel.removeProduct(
                        "MISSING-PRODUCT")
        );
    }
}
