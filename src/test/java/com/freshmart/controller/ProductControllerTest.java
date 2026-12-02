package com.freshmart.controller;

import com.freshmart.model.Admin;
import com.freshmart.model.AdminModel;
import com.freshmart.model.Customer;
import com.freshmart.model.DatabaseConnection;
import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;
import com.freshmart.model.StockStatus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class ProductControllerTest {

    private final AuthenticationController authentication =
            new AuthenticationController();

    private final ProductController productController =
            new ProductController(authentication);

    private final List<String> testProductIds =
            new ArrayList<>();

    private String testAdminId;
    private String testCustomerId;

    private static final String TEST_PASSWORD =
            "TestPass123!";

    private void loginAsAdmin() throws SQLException {

        String username = "test_" +
                UUID.randomUUID().toString().replace("-", "");

        AdminModel adminModel = new AdminModel();

        Admin admin = adminModel.createAdmin(
                username,
                "Test Administrator",
                TEST_PASSWORD
        );

        testAdminId = admin.getUserId();

        assertTrue(authentication.loginAdmin(
                username, TEST_PASSWORD));
    }

    private void loginAsCustomer() throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L,
                        1000000000000L));

        String email = UUID.randomUUID() +
                "@example.com";

        Customer customer =
                authentication.registerCustomer(
                        nic,
                        "Test Customer",
                        "0771234567",
                        "Colombo Sri Lanka",
                        email,
                        TEST_PASSWORD,
                        TEST_PASSWORD
                );

        testCustomerId = customer.getUserId();

        assertTrue(authentication.loginCustomer(
                email, TEST_PASSWORD));
    }

    private Product createProduct() throws SQLException {

        Product product = productController.addProduct(
                "Test Product " + UUID.randomUUID(),
                ProductCategory.FRUITS,
                new BigDecimal("500.00"),
                20
        );

        testProductIds.add(product.getProductId());

        return product;
    }

    // Remove temporary test records after each test.
    @AfterEach
    void cleanUp() throws SQLException {

        authentication.logout();

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 "DELETE FROM products WHERE product_id = ?")) {

                for (String productId : testProductIds) {

                    statement.setString(1, productId);
                    statement.executeUpdate();
                }
            }

            if (testAdminId != null) {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM admins WHERE admin_id = ?")) {

                    statement.setString(1, testAdminId);
                    statement.executeUpdate();
                }
            }

            if (testCustomerId != null) {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM customers WHERE customer_id = ?")) {

                    statement.setString(1, testCustomerId);
                    statement.executeUpdate();
                }
            }
        }
    }

    @Test
    void shouldRejectUnauthenticatedProductCreation() {

        assertThrows(
                IllegalStateException.class,
                () -> productController.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectUnauthenticatedProductBrowsing() {

        assertThrows(
                IllegalStateException.class,
                productController::getAllProducts
        );
    }

    @Test
    void shouldAllowAdminToAddProduct() throws SQLException {

        loginAsAdmin();

        Product product = createProduct();

        assertNotNull(product);

        assertNotNull(
                productController.findProductById(
                        product.getProductId()));
    }

    @Test
    void shouldAllowAdminToUpdateProduct() throws SQLException {

        loginAsAdmin();

        Product product = createProduct();

        Product updated =
                productController.updateProduct(
                        product.getProductId(),
                        "Updated Test Product",
                        ProductCategory.DAIRY,
                        new BigDecimal("750.00"),
                        30
                );

        assertEquals(
                "Updated Test Product",
                updated.getProductName());

        assertEquals(
                ProductCategory.DAIRY,
                updated.getCategory());

        assertEquals(30, updated.getStockQuantity());
    }

    @Test
    void shouldAllowAdminToRemoveProduct() throws SQLException {

        loginAsAdmin();

        Product product = createProduct();

        productController.removeProduct(
                product.getProductId());

        assertNull(
                productController.findProductById(
                        product.getProductId()));
    }

    @Test
    void shouldAllowAdminToUpdateStock() throws SQLException {

        loginAsAdmin();

        Product product = createProduct();

        Product updated = productController.updateStock(
                product.getProductId(), 3);

        assertEquals(3, updated.getStockQuantity());

        assertEquals(
                StockStatus.LOW_STOCK,
                updated.getStockStatus());
    }

    @Test
    void shouldAllowCustomerToBrowseProducts()
            throws SQLException {

        loginAsCustomer();

        assertNotNull(
                productController.getAllProducts());
    }

    @Test
    void shouldAllowCustomerToFilterProducts()
            throws SQLException {

        loginAsCustomer();

        assertNotNull(
                productController.getProductsByCategory(
                        ProductCategory.FRUITS));
    }

    @Test
    void shouldAllowCustomerToSearchProducts()
            throws SQLException {

        loginAsCustomer();

        assertNotNull(
                productController.searchProducts("Apple"));
    }

    @Test
    void shouldRejectCustomerProductCreation()
            throws SQLException {

        loginAsCustomer();

        assertThrows(
                IllegalStateException.class,
                () -> productController.addProduct(
                        "Test Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectCustomerProductUpdate()
            throws SQLException {

        loginAsCustomer();

        assertThrows(
                IllegalStateException.class,
                () -> productController.updateProduct(
                        "PRD-0001",
                        "Updated Product",
                        ProductCategory.FRUITS,
                        new BigDecimal("500.00"),
                        20
                )
        );
    }

    @Test
    void shouldRejectCustomerProductRemoval()
            throws SQLException {

        loginAsCustomer();

        assertThrows(
                IllegalStateException.class,
                () -> productController.removeProduct(
                        "PRD-0001")
        );
    }

    @Test
    void shouldRejectCustomerStockUpdate()
            throws SQLException {

        loginAsCustomer();

        assertThrows(
                IllegalStateException.class,
                () -> productController.updateStock(
                        "PRD-0001", 100)
        );
    }

    @Test
    void shouldRejectCustomerInventoryStatusFilter()
            throws SQLException {

        loginAsCustomer();

        assertThrows(
                IllegalStateException.class,
                () -> productController.getProductsByStockStatus(
                        StockStatus.LOW_STOCK)
        );
    }

    @Test
    void shouldRejectProductAccessAfterLogout()
            throws SQLException {

        loginAsCustomer();

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                productController::getAllProducts
        );
    }
}
