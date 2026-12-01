package com.freshmart.model;

import com.freshmart.controller.AuthenticationController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class CustomerAccountTest {

    private final CustomerModel customerModel =
            new CustomerModel();

    private final AuthenticationController controller =
            new AuthenticationController();

    private final List<String> testCustomerIds =
            new ArrayList<>();

    private static final String PASSWORD = "TestPass123!";
    private static final String NEW_PASSWORD = "NewPass456!";

    // Create a temporary customer for testing.
    private Customer createCustomer() throws SQLException {

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L, 999999999999L));

        String email = "test-" + UUID.randomUUID()
                + "@example.com";

        Customer customer = customerModel.registerCustomer(
                nic,
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                email,
                PASSWORD,
                PASSWORD
        );

        testCustomerIds.add(customer.getUserId());

        return customer;
    }

    // Remove temporary customer records after each test.
    @AfterEach
    void cleanUp() throws SQLException {

        controller.logout();

        String sql = """
                DELETE FROM customers
                WHERE customer_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (String customerId : testCustomerIds) {

                statement.setString(1, customerId);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldRegisterCustomer() throws SQLException {

        Customer customer = createCustomer();

        assertNotNull(customer);
        assertNotNull(customer.getUserId());
        assertEquals("Test Customer", customer.getFullName());
        assertEquals("CUSTOMER", customer.getRole());

        assertNotEquals(
                PASSWORD, customer.getPasswordHash());

        assertNotNull(customerModel.findById(
                customer.getUserId()));
    }

    @Test
    void shouldRejectDuplicateNic() throws SQLException {

        Customer customer = createCustomer();

        assertThrows(
                IllegalArgumentException.class,
                () -> customerModel.registerCustomer(
                        customer.getNic(),
                        "Another Customer",
                        "0711234567",
                        "Kandy, Sri Lanka",
                        UUID.randomUUID() + "@example.com",
                        PASSWORD,
                        PASSWORD
                )
        );
    }

    @Test
    void shouldRejectDuplicateEmail() throws SQLException {

        Customer customer = createCustomer();

        String nic = String.valueOf(
                ThreadLocalRandom.current().nextLong(
                        100000000000L, 999999999999L));

        assertThrows(
                IllegalArgumentException.class,
                () -> customerModel.registerCustomer(
                        nic,
                        "Another Customer",
                        "0711234567",
                        "Kandy, Sri Lanka",
                        customer.getEmail(),
                        PASSWORD,
                        PASSWORD
                )
        );
    }

    @Test
    void shouldRejectInvalidNic() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerModel.registerCustomer(
                        "123",
                        "Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        UUID.randomUUID() + "@example.com",
                        PASSWORD,
                        PASSWORD
                )
        );
    }

    @Test
    void shouldRejectInvalidEmail() {

        assertThrows(
                IllegalArgumentException.class,
                () -> customerModel.registerCustomer(
                        "200012345678",
                        "Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        "invalid-email",
                        PASSWORD,
                        PASSWORD
                )
        );
    }

    @Test
    void shouldLoginWithCorrectCredentials()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        assertTrue(controller.isLoggedIn());
        assertTrue(controller.isCustomer());
        assertFalse(controller.isAdmin());
    }

    @Test
    void shouldRejectIncorrectPassword()
            throws SQLException {

        Customer customer = createCustomer();

        assertFalse(controller.loginCustomer(
                customer.getEmail(), "WrongPass123!"));

        assertFalse(controller.isLoggedIn());
    }

    @Test
    void shouldLogoutCustomer() throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        controller.logout();

        assertFalse(controller.isLoggedIn());
        assertNull(controller.getCurrentUser());
    }

    @Test
    void shouldRetrieveCustomerProfile()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        Customer profile = controller.getCustomerProfile();

        assertEquals(customer.getUserId(),
                profile.getUserId());

        assertEquals(customer.getNic(),
                profile.getNic());

        assertEquals(customer.getEmail(),
                profile.getEmail());
    }

    @Test
    void shouldUpdateCustomerProfile()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        String newEmail = UUID.randomUUID()
                + "@example.com";

        Customer updated = controller.updateCustomerProfile(
                "Updated Customer",
                "0719876543",
                "Kandy, Sri Lanka",
                newEmail
        );

        assertEquals("Updated Customer",
                updated.getFullName());

        assertEquals("0719876543",
                updated.getContactNumber());

        assertEquals("Kandy, Sri Lanka",
                updated.getDeliveryAddress());

        assertEquals(newEmail, updated.getEmail());

        Customer saved = customerModel.findById(
                customer.getUserId());

        assertEquals(newEmail, saved.getEmail());
        assertEquals("Updated Customer", saved.getFullName());

        assertEquals(customer.getUserId(),
                saved.getUserId());

        assertEquals(customer.getNic(),
                saved.getNic());

        assertEquals(newEmail,
                ((Customer) controller.getCurrentUser())
                        .getEmail());
    }

    @Test
    void shouldRejectDuplicateEmailDuringUpdate()
            throws SQLException {

        Customer firstCustomer = createCustomer();
        Customer secondCustomer = createCustomer();

        assertTrue(controller.loginCustomer(
                firstCustomer.getEmail(), PASSWORD));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.updateCustomerProfile(
                        firstCustomer.getFullName(),
                        firstCustomer.getContactNumber(),
                        firstCustomer.getDeliveryAddress(),
                        secondCustomer.getEmail()
                )
        );

        Customer saved = customerModel.findById(
                firstCustomer.getUserId());

        assertEquals(firstCustomer.getEmail(),
                saved.getEmail());
    }

    @Test
    void shouldChangeCustomerPassword()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        controller.changeCustomerPassword(
                PASSWORD,
                NEW_PASSWORD,
                NEW_PASSWORD
        );

        assertFalse(controller.isLoggedIn());

        assertFalse(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        assertTrue(controller.loginCustomer(
                customer.getEmail(), NEW_PASSWORD));
    }

    @Test
    void shouldRejectIncorrectCurrentPassword()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.changeCustomerPassword(
                        "WrongPass123!",
                        NEW_PASSWORD,
                        NEW_PASSWORD
                )
        );

        assertTrue(controller.isLoggedIn());

        assertNotNull(customerModel.login(
                customer.getEmail(), PASSWORD));
    }

    @Test
    void shouldRejectMismatchedPasswordConfirmation()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.changeCustomerPassword(
                        PASSWORD,
                        NEW_PASSWORD,
                        "DifferentPass123!"
                )
        );
    }

    @Test
    void shouldRejectSamePassword()
            throws SQLException {

        Customer customer = createCustomer();

        assertTrue(controller.loginCustomer(
                customer.getEmail(), PASSWORD));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.changeCustomerPassword(
                        PASSWORD,
                        PASSWORD,
                        PASSWORD
                )
        );
    }

    @Test
    void shouldRejectUnauthorizedProfileAccess() {

        assertThrows(
                IllegalStateException.class,
                controller::getCustomerProfile
        );
    }

    @Test
    void shouldRejectUnauthorizedProfileUpdate() {

        assertThrows(
                IllegalStateException.class,
                () -> controller.updateCustomerProfile(
                        "Test Customer",
                        "0771234567",
                        "Colombo, Sri Lanka",
                        "test@example.com"
                )
        );
    }

    @Test
    void shouldRejectUnauthorizedPasswordChange() {

        assertThrows(
                IllegalStateException.class,
                () -> controller.changeCustomerPassword(
                        PASSWORD,
                        NEW_PASSWORD,
                        NEW_PASSWORD
                )
        );
    }
}
