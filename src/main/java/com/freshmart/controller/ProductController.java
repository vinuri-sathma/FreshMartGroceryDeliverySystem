package com.freshmart.controller;

import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;
import com.freshmart.model.ProductModel;
import com.freshmart.model.StockStatus;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductController {

    private final ProductModel productModel;

    private final AuthenticationController
            authenticationController;

    public ProductController(
            AuthenticationController authenticationController) {

        if (authenticationController == null) {

            throw new IllegalArgumentException(
                    "Authentication controller is required.");
        }

        this.authenticationController =
                authenticationController;

        this.productModel = new ProductModel();
    }

    // Add a product as an administrator.
    public Product addProduct(
            String productName,
            ProductCategory category,
            BigDecimal unitPrice,
            int stockQuantity)
            throws SQLException {

        requireAdmin();

        return productModel.addProduct(
                productName,
                category,
                unitPrice,
                stockQuantity
        );
    }

    // Update product details as an administrator.
    public Product updateProduct(
            String productId,
            String productName,
            ProductCategory category,
            BigDecimal unitPrice,
            int stockQuantity)
            throws SQLException {

        requireAdmin();

        return productModel.updateProduct(
                productId,
                productName,
                category,
                unitPrice,
                stockQuantity
        );
    }

    public void removeProduct(String productId)
            throws SQLException {

        requireAdmin();

        productModel.removeProduct(productId);
    }

    // Update stock quantity and its calculated status.
    public Product updateStock(
            String productId,
            int stockQuantity)
            throws SQLException {

        requireAdmin();

        return productModel.updateStock(
                productId,
                stockQuantity
        );
    }

    public Product findProductById(String productId)
            throws SQLException {

        requireLogin();

        return productModel.findById(productId);
    }

    public List<Product> getAllProducts()
            throws SQLException {

        requireLogin();

        return productModel.getAllProducts();
    }

    public List<Product> getProductsByCategory(
            ProductCategory category)
            throws SQLException {

        requireLogin();

        return productModel.getProductsByCategory(category);
    }

    public List<Product> getProductsByStockStatus(
            StockStatus stockStatus)
            throws SQLException {

        requireAdmin();

        return productModel.getProductsByStockStatus(
                stockStatus);
    }

    public List<Product> searchProducts(String keyword)
            throws SQLException {

        requireLogin();

        return productModel.searchProducts(keyword);
    }

    // Prevent unauthorized product management.
    private void requireAdmin() {

        if (!authenticationController.isAdmin()) {

            throw new IllegalStateException(
                    "Administrator access is required.");
        }
    }

    // Restrict product browsing to authenticated users.
    private void requireLogin() {

        if (!authenticationController.isLoggedIn()) {

            throw new IllegalStateException(
                    "Please log in to continue.");
        }
    }
}
