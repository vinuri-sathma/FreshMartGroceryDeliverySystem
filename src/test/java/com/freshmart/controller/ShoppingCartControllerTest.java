package com.freshmart.controller;

import com.freshmart.model.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

class ShoppingCartControllerTest {

    private final AuthenticationController authentication =
            new AuthenticationController();

    private final ShoppingCartController cartController =
            new ShoppingCartController(authentication);

    private final ProductModel productModel =
            new ProductModel();

    private final List<String> testProductIds =
            new ArrayList<>();

    private final List<String> testCustomerIds =
            new ArrayList<>();

    private static final String TEST_PASSWORD =
            "TestPass123!";

    private Customer customer;

    @BeforeEach
    void setUp() throws SQLException {

        customer = createCustomer();

        assertTrue(authentication.loginCustomer(
                customer.getEmail(),
                TEST_PASSWORD));
    }

    private Customer createCustomer() throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L,
                        1000000000000L));

        Customer newCustomer =
                authentication.registerCustomer(
                        nic,
                        "Test Customer",
                        "0771234567",
                        "Colombo Sri Lanka",
                        UUID.randomUUID() + "@example.com",
                        TEST_PASSWORD,
                        TEST_PASSWORD
                );

        testCustomerIds.add(newCustomer.getUserId());

        return newCustomer;
    }

    private Product createProduct(int stockQuantity)
            throws SQLException {

        Product product = productModel.addProduct(
                "Test Product " + UUID.randomUUID(),
                ProductCategory.FRUITS,
                new BigDecimal("500.00"),
                stockQuantity
        );

        testProductIds.add(product.getProductId());

        return product;
    }

    // Remove only the records created by these tests.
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

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 "DELETE FROM customers WHERE customer_id = ?")) {

                for (String customerId : testCustomerIds) {

                    statement.setString(1, customerId);
                    statement.executeUpdate();
                }
            }
        }
    }

    @Test
    void shouldStartWithEmptyCart() {

        assertTrue(cartController.isEmpty());
        assertEquals(0, cartController.getItemCount());

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(
                        cartController.getProductTotal()));
    }

    @Test
    void shouldAddProductToCart() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        assertEquals(1, cartController.getItemCount());

        assertEquals(
                3,
                cartController.getCartItems()
                        .getFirst().getQuantity());
    }

    @Test
    void shouldMergeDuplicateProducts() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 2);

        cartController.addProduct(
                product.getProductId(), 3);

        assertEquals(1, cartController.getItemCount());
        assertEquals(5L, cartController.getTotalQuantity());
    }

    @Test
    void shouldAddMultipleProducts() throws SQLException {

        Product first = createProduct(20);
        Product second = createProduct(20);

        cartController.addProduct(first.getProductId(), 2);
        cartController.addProduct(second.getProductId(), 3);

        assertEquals(2, cartController.getItemCount());
        assertEquals(5L, cartController.getTotalQuantity());
    }

    @Test
    void shouldCalculateCartTotal() throws SQLException {

        Product first = createProduct(20);
        Product second = createProduct(20);

        cartController.addProduct(first.getProductId(), 2);
        cartController.addProduct(second.getProductId(), 3);

        assertEquals(
                0,
                new BigDecimal("2500.00").compareTo(
                        cartController.getProductTotal()));
    }

    @Test
    void shouldUpdateCartQuantity() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 2);

        cartController.updateQuantity(
                product.getProductId(), 5);

        assertEquals(5L, cartController.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("2500.00").compareTo(
                        cartController.getProductTotal()));
    }

    @Test
    void shouldRemoveCartItem() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 2);

        cartController.removeProduct(
                product.getProductId());

        assertTrue(cartController.isEmpty());
    }

    @Test
    void shouldClearCart() throws SQLException {

        Product first = createProduct(20);
        Product second = createProduct(20);

        cartController.addProduct(first.getProductId(), 2);
        cartController.addProduct(second.getProductId(), 3);

        cartController.clearCart();

        assertTrue(cartController.isEmpty());
        assertEquals(0L, cartController.getTotalQuantity());
    }

    @Test
    void shouldRejectZeroQuantity() throws SQLException {

        Product product = createProduct(20);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 0));
    }

    @Test
    void shouldRejectNegativeQuantity() throws SQLException {

        Product product = createProduct(20);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), -2));
    }

    @Test
    void shouldRejectQuantityAboveStock() throws SQLException {

        Product product = createProduct(20);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 21));
    }

    @Test
    void shouldAllowQuantityEqualToStock() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 20);

        assertEquals(20L, cartController.getTotalQuantity());
    }

    @Test
    void shouldRejectCombinedQuantityAboveStock()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 15);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 6));

        assertEquals(15L, cartController.getTotalQuantity());
    }

    @Test
    void shouldRejectLowStockProduct() throws SQLException {

        Product product = createProduct(5);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 1));
    }

    @Test
    void shouldRejectOutOfStockProduct() throws SQLException {

        Product product = createProduct(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 1));
    }

    @Test
    void shouldRejectRemovedProduct() throws SQLException {

        Product product = createProduct(20);

        productModel.removeProduct(
                product.getProductId());

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        product.getProductId(), 1));
    }

    @Test
    void shouldRejectMissingProduct() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.addProduct(
                        "MISSING-PRODUCT", 1));
    }

    @Test
    void shouldRejectInvalidQuantityUpdate()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.updateQuantity(
                        product.getProductId(), 0));

        assertEquals(3L, cartController.getTotalQuantity());
    }

    @Test
    void shouldValidateLatestStockDuringUpdate()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        productModel.updateStock(
                product.getProductId(), 8);

        assertThrows(
                IllegalArgumentException.class,
                () -> cartController.updateQuantity(
                        product.getProductId(), 9));
    }

    @Test
    void shouldRejectCheckoutWhenStockIsInsufficient()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 10);

        productModel.updateStock(
                product.getProductId(), 6);

        assertThrows(
                IllegalArgumentException.class,
                cartController::prepareOrderItems);
    }

    @Test
    void shouldRejectCheckoutWhenProductIsRemoved()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        productModel.removeProduct(
                product.getProductId());

        assertThrows(
                IllegalArgumentException.class,
                cartController::prepareOrderItems);
    }

    @Test
    void shouldRefreshChangedProductPrice()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 2);

        productModel.updateProduct(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                new BigDecimal("750.00"),
                20
        );

        assertTrue(cartController.refreshCart());

        assertEquals(
                0,
                new BigDecimal("1500.00").compareTo(
                        cartController.getProductTotal()));
    }

    @Test
    void shouldRequestReviewWhenCheckoutPriceChanges()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 5);

        productModel.updateProduct(
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                new BigDecimal("750.00"),
                20
        );

        assertThrows(
                IllegalStateException.class,
                cartController::prepareOrderItems);

        assertEquals(
                0,
                new BigDecimal("3750.00").compareTo(
                        cartController.getProductTotal()));

        assertEquals(
                1,
                cartController.prepareOrderItems().size());
    }

    @Test
    void shouldPrepareValidOrderItems() throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 5);

        List<OrderItem> items =
                cartController.prepareOrderItems();

        assertEquals(1, items.size());

        OrderItem item = items.getFirst();

        assertEquals(
                product.getProductId(),
                item.getProductId());

        assertEquals(5, item.getQuantity());

        assertEquals(
                0,
                new BigDecimal("2500.00")
                        .compareTo(item.getSubtotal()));
    }

    @Test
    void shouldRejectEmptyCartCheckout() {

        assertThrows(
                IllegalArgumentException.class,
                cartController::prepareOrderItems);
    }

    @Test
    void shouldNotDeductStockWhenAddingToCart()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 5);

        Product savedProduct = productModel.findById(
                product.getProductId());

        assertNotNull(savedProduct);
        assertEquals(20, savedProduct.getStockQuantity());
    }

    @Test
    void shouldProtectInternalCartData()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        CartItem returnedItem =
                cartController.getCartItems().getFirst();

        returnedItem.setQuantity(10);

        returnedItem.getProduct().setUnitPrice(
                new BigDecimal("100.00"));

        assertEquals(3L, cartController.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("1500.00").compareTo(
                        cartController.getProductTotal()));
    }

    @Test
    void shouldClearCartAfterLogoutAndLogin()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        authentication.logout();

        assertTrue(authentication.loginCustomer(
                customer.getEmail(),
                TEST_PASSWORD));

        assertTrue(cartController.isEmpty());
    }

    @Test
    void shouldIsolateDifferentCustomerSessions()
            throws SQLException {

        Product product = createProduct(20);

        cartController.addProduct(
                product.getProductId(), 3);

        Customer secondCustomer = createCustomer();

        assertTrue(authentication.loginCustomer(
                secondCustomer.getEmail(),
                TEST_PASSWORD));

        assertTrue(cartController.isEmpty());
    }

    @Test
    void shouldRejectCartAccessAfterLogout() {

        authentication.logout();

        assertThrows(
                IllegalStateException.class,
                cartController::getCartItems);
    }
}
