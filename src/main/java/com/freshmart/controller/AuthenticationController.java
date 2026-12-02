package com.freshmart.controller;

import com.freshmart.model.AdminModel;
import com.freshmart.model.Customer;
import com.freshmart.model.CustomerModel;
import com.freshmart.model.ShoppingCart;
import com.freshmart.model.User;

import java.sql.SQLException;

public class AuthenticationController {

    private final AdminModel adminModel;
    private final CustomerModel customerModel;
    private final ShoppingCart shoppingCart;

    private User currentUser;

    public AuthenticationController() {

        adminModel = new AdminModel();
        customerModel = new CustomerModel();
        shoppingCart = new ShoppingCart();
    }

    // Authenticate customers and administrators through one login.
    public boolean login(String identifier, String password)
            throws SQLException {

        if (identifier == null || identifier.isBlank()
                || password == null || password.isEmpty()) {

            logout();

            return false;
        }

        identifier = identifier.trim();

        if (identifier.contains("@")) {

            return loginCustomer(identifier, password);
        }

        return loginAdmin(identifier, password);
    }

    public boolean loginAdmin(String username,
                              String password)
            throws SQLException {

        logout();

        currentUser = adminModel.login(
                username, password);

        return currentUser != null;
    }

    public boolean loginCustomer(String email,
                                 String password)
            throws SQLException {

        logout();

        currentUser = customerModel.login(
                email, password);

        return currentUser != null;
    }

    public Customer registerCustomer(
            String nic,
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password,
            String confirmation)
            throws SQLException {

        return customerModel.registerCustomer(
                nic,
                fullName,
                contactNumber,
                deliveryAddress,
                email,
                password,
                confirmation
        );
    }

    // Retrieve the latest profile of the logged-in customer.
    public Customer getCustomerProfile()
            throws SQLException {

        Customer customer = requireCustomer();

        Customer savedCustomer = customerModel.findById(
                customer.getUserId());

        if (savedCustomer == null) {

            logout();

            throw new IllegalStateException(
                    "Customer account was not found.");
        }

        currentUser = savedCustomer;

        return savedCustomer;
    }

    // Update the profile of the logged-in customer.
    public Customer updateCustomerProfile(
            String fullName,
            String contactNumber,
            String deliveryAddress,
            String email)
            throws SQLException {

        Customer customer = requireCustomer();

        Customer updatedCustomer =
                customerModel.updateProfile(
                        customer.getUserId(),
                        fullName,
                        contactNumber,
                        deliveryAddress,
                        email
                );

        currentUser = updatedCustomer;

        return updatedCustomer;
    }

    // Change the password of the logged-in customer.
    public void changeCustomerPassword(
            String currentPassword,
            String newPassword,
            String confirmation)
            throws SQLException {

        Customer customer = requireCustomer();

        customerModel.changePassword(
                customer.getUserId(),
                currentPassword,
                newPassword,
                confirmation
        );

        logout();
    }

    private Customer requireCustomer() {

        if (!(currentUser instanceof Customer customer)) {

            throw new IllegalStateException(
                    "Please log in as a customer.");
        }

        return customer;
    }

    // Provide the cart only within the controller package.
    ShoppingCart getShoppingCart() {

        requireCustomer();

        return shoppingCart;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {

        return currentUser != null &&
                "ADMIN".equals(currentUser.getRole());
    }

    public boolean isCustomer() {

        return currentUser != null &&
                "CUSTOMER".equals(currentUser.getRole());
    }

    // Clear customer session data when logging out.
    public void logout() {

        shoppingCart.clear();
        currentUser = null;
    }
}
