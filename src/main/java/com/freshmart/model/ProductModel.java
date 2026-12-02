package com.freshmart.model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductModel {

    // Add a new product to the database.
    public Product addProduct(
            String productName,
            ProductCategory category,
            BigDecimal unitPrice,
            int stockQuantity)
            throws SQLException {

        Product product = new Product(
                IdGenerator.generateId(IdType.PRODUCT),
                productName,
                category,
                unitPrice,
                stockQuantity
        );

        validatePriceLimit(product.getUnitPrice());

        String sql = """
                INSERT INTO products
                (product_id, product_name, category_id,
                 unit_price, stock_quantity)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product.getProductId());
            statement.setString(2, product.getProductName());
            statement.setString(3, product.getCategory().name());
            statement.setBigDecimal(4, product.getUnitPrice());
            statement.setInt(5, product.getStockQuantity());

            statement.executeUpdate();
        }

        return product;
    }

    // Retrieve an active product by its ID.
    public Product findById(String productId)
            throws SQLException {

        if (productId == null || productId.isBlank()) {
            return null;
        }

        String sql = """
                SELECT *
                FROM products
                WHERE product_id = ?
                AND is_active = TRUE
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, productId.trim());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapProduct(result);
                }
            }
        }

        return null;
    }

    // Update product information.
    public Product updateProduct(
            String productId,
            String productName,
            ProductCategory category,
            BigDecimal unitPrice,
            int stockQuantity)
            throws SQLException {

        Product product = new Product(
                productId,
                productName,
                category,
                unitPrice,
                stockQuantity
        );

        validatePriceLimit(product.getUnitPrice());

        String sql = """
                UPDATE products
                SET product_name = ?,
                    category_id = ?,
                    unit_price = ?,
                    stock_quantity = ?
                WHERE product_id = ?
                AND is_active = TRUE
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product.getProductName());
            statement.setString(2, product.getCategory().name());
            statement.setBigDecimal(3, product.getUnitPrice());
            statement.setInt(4, product.getStockQuantity());
            statement.setString(5, product.getProductId());

            int updatedRows = statement.executeUpdate();

            if (updatedRows == 0) {
                throw new IllegalArgumentException(
                        "Product was not found.");
            }
        }

        return product;
    }

    // Remove a product without deleting its order history.
    public void removeProduct(String productId)
            throws SQLException {

        validateProductId(productId);

        String sql = """
                UPDATE products
                SET is_active = FALSE
                WHERE product_id = ?
                AND is_active = TRUE
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, productId.trim());

            if (statement.executeUpdate() == 0) {

                throw new IllegalArgumentException(
                        "Product was not found.");
            }
        }
    }

    // Update the available stock quantity.
    public Product updateStock(
            String productId,
            int stockQuantity)
            throws SQLException {

        validateProductId(productId);

        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        String sql = """
                UPDATE products
                SET stock_quantity = ?
                WHERE product_id = ?
                AND is_active = TRUE
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, stockQuantity);
            statement.setString(2, productId.trim());

            if (statement.executeUpdate() == 0) {

                throw new IllegalArgumentException(
                        "Product was not found.");
            }
        }

        Product product = findById(productId);

        if (product == null) {
            throw new IllegalStateException(
                    "Product is no longer available.");
        }

        return product;
    }

    // Retrieve all active products.
    public List<Product> getAllProducts()
            throws SQLException {

        String sql = """
                SELECT *
                FROM products
                WHERE is_active = TRUE
                ORDER BY product_name, product_id
                """;

        List<Product> products = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                products.add(mapProduct(result));
            }
        }

        return products;
    }

    // Retrieve products belonging to a selected category.
    public List<Product> getProductsByCategory(
            ProductCategory category)
            throws SQLException {

        if (category == null) {
            return getAllProducts();
        }

        String sql = """
                SELECT *
                FROM products
                WHERE category_id = ?
                AND is_active = TRUE
                ORDER BY product_name, product_id
                """;

        List<Product> products = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, category.name());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    products.add(mapProduct(result));
                }
            }
        }

        return products;
    }

    // Retrieve products with a selected stock status.
    public List<Product> getProductsByStockStatus(
            StockStatus stockStatus)
            throws SQLException {

        if (stockStatus == null) {
            return getAllProducts();
        }

        String sql = """
                SELECT *
                FROM products
                WHERE stock_status = ?
                AND is_active = TRUE
                ORDER BY product_name, product_id
                """;

        List<Product> products = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, stockStatus.name());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    products.add(mapProduct(result));
                }
            }
        }

        return products;
    }

    // Search products by name or product ID.
    public List<Product> searchProducts(String keyword)
            throws SQLException {

        if (keyword == null || keyword.isBlank()) {
            return getAllProducts();
        }

        String sql = """
                SELECT *
                FROM products
                WHERE is_active = TRUE
                AND (
                    LOWER(product_name) LIKE LOWER(?) ESCAPE '!'
                    OR LOWER(product_id) LIKE LOWER(?) ESCAPE '!'
                )
                ORDER BY product_name, product_id
                """;

        String escapedKeyword = keyword.trim()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        String searchValue = "%" + escapedKeyword + "%";

        List<Product> products = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    products.add(mapProduct(result));
                }
            }
        }

        return products;
    }

    // Convert a database record into a Product object.
    private Product mapProduct(ResultSet result)
            throws SQLException {

        return new Product(
                result.getString("product_id"),
                result.getString("product_name"),
                ProductCategory.valueOf(
                        result.getString("category_id")),
                result.getBigDecimal("unit_price"),
                result.getInt("stock_quantity")
        );
    }

    private void validateProductId(String productId) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID is required.");
        }
    }

    // Ensure the price fits the database column.
    private void validatePriceLimit(BigDecimal unitPrice) {

        BigDecimal maximumPrice =
                new BigDecimal("9999999999.99");

        if (unitPrice.compareTo(maximumPrice) > 0) {

            throw new IllegalArgumentException(
                    "Unit price exceeds the maximum allowed value.");
        }
    }
}
