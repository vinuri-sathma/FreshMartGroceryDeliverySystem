package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;
import com.freshmart.controller.InvoiceController;
import com.freshmart.controller.OrderController;
import com.freshmart.controller.ProductController;
import com.freshmart.controller.ShoppingCartController;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private static final Dimension AUTH_MINIMUM_SIZE =
            new Dimension(1000, 650);

    private static final Dimension DASHBOARD_MINIMUM_SIZE =
            new Dimension(1280, 750);

    private final AuthenticationController
            authenticationController;

    private final ProductController productController;

    private final ShoppingCartController cartController;

    private final OrderController orderController;

    private final InvoiceController invoiceController;

    private final CardLayout cardLayout;

    private final JPanel contentPanel;

    public MainFrame() {

        authenticationController =
                new AuthenticationController();

        productController =
                new ProductController(authenticationController);

        cartController =
                new ShoppingCartController(authenticationController);

        orderController =
                new OrderController(authenticationController);

        invoiceController =
                new InvoiceController(authenticationController);

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        configureWindow();

        showWelcome();
    }

    private void configureWindow() {

        setTitle("FreshMart Grocery Delivery System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1280, 800);

        setMinimumSize(AUTH_MINIMUM_SIZE);

        setLocationRelativeTo(null);

        setContentPane(contentPanel);
    }

    public void showWelcome() {

        authenticationController.logout();

        setMinimumSize(AUTH_MINIMUM_SIZE);

        showScreen(
                "WELCOME",
                new WelcomePanel(this));
    }

    public void showLogin() {

        authenticationController.logout();

        setMinimumSize(AUTH_MINIMUM_SIZE);

        showScreen(
                "LOGIN",
                new LoginPanel(this));
    }

    public void showRegistration() {

        authenticationController.logout();

        setMinimumSize(AUTH_MINIMUM_SIZE);

        showScreen(
                "REGISTRATION",
                new RegistrationPanel(this));
    }

    public void showDashboard() {

        if (authenticationController.isAdmin()) {

            showAdminDashboard();

        } else if (authenticationController.isCustomer()) {

            showCustomerDashboard();

        } else {

            showWelcome();
        }
    }

    public void showAdminDashboard() {

        if (!authenticationController.isAdmin()) {

            showWelcome();
            return;
        }

        setMinimumSize(DASHBOARD_MINIMUM_SIZE);

        if (getWidth() < DASHBOARD_MINIMUM_SIZE.width
                || getHeight() < DASHBOARD_MINIMUM_SIZE.height) {

            setSize(
                    Math.max(getWidth(),
                            DASHBOARD_MINIMUM_SIZE.width),
                    Math.max(getHeight(),
                            DASHBOARD_MINIMUM_SIZE.height));

            setLocationRelativeTo(null);
        }

        showScreen(
                "ADMIN_DASHBOARD",
                new AdminDashboardView(this));
    }

    public void showCustomerDashboard() {

        if (!authenticationController.isCustomer()) {

            showWelcome();

            return;
        }

        setMinimumSize(DASHBOARD_MINIMUM_SIZE);

        if (getWidth() < DASHBOARD_MINIMUM_SIZE.width
                || getHeight() < DASHBOARD_MINIMUM_SIZE.height) {

            setSize(
                    Math.max(
                            getWidth(),
                            DASHBOARD_MINIMUM_SIZE.width),
                    Math.max(
                            getHeight(),
                            DASHBOARD_MINIMUM_SIZE.height));

            setLocationRelativeTo(null);
        }

        showScreen(
                "CUSTOMER_DASHBOARD",
                new CustomerDashboardView(this));
    }

    public void logout() {

        boolean confirmed = UIComponents.confirm(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout");

        if (confirmed) {

            showWelcome();
        }
    }

    public void showScreen(String name, JPanel panel) {

        contentPanel.removeAll();

        contentPanel.add(panel, name);

        cardLayout.show(contentPanel, name);

        contentPanel.revalidate();

        contentPanel.repaint();
    }

    public AuthenticationController getAuthenticationController() {

        return authenticationController;
    }

    public ProductController getProductController() {

        return productController;
    }

    public ShoppingCartController getCartController() {

        return cartController;
    }

    public OrderController getOrderController() {

        return orderController;
    }

    public InvoiceController getInvoiceController() {

        return invoiceController;
    }
}