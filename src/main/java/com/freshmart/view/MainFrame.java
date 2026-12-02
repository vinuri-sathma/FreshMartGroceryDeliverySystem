package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;
import com.freshmart.controller.InvoiceController;
import com.freshmart.controller.OrderController;
import com.freshmart.controller.ProductController;
import com.freshmart.controller.ShoppingCartController;
import com.freshmart.model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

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

        setMinimumSize(new Dimension(1000, 650));

        setLocationRelativeTo(null);

        setContentPane(contentPanel);
    }

    public void showWelcome() {

        authenticationController.logout();

        showScreen(
                "WELCOME",
                new WelcomePanel(this));
    }

    public void showLogin() {

        authenticationController.logout();

        showScreen(
                "LOGIN",
                new LoginPanel(this));
    }

    public void showRegistration() {

        authenticationController.logout();

        showScreen(
                "REGISTRATION",
                new RegistrationPanel(this));
    }

    // Open the dashboard according to the authenticated role.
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

        showScreen(
                "ADMIN_DASHBOARD",
                createDashboardPanel(
                        "Administrator Dashboard"));
    }

    public void showCustomerDashboard() {

        if (!authenticationController.isCustomer()) {

            showWelcome();

            return;
        }

        showScreen(
                "CUSTOMER_DASHBOARD",
                createDashboardPanel(
                        "Customer Dashboard"));
    }

    // Temporary dashboard until the full screens are implemented.
    private JPanel createDashboardPanel(String dashboardTitle) {

        User currentUser =
                authenticationController.getCurrentUser();

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(GUITheme.BACKGROUND);

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = UIComponents.createTitle(
                dashboardTitle);

        title.setForeground(GUITheme.PRIMARY);

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = UIComponents.createHeading(
                "Welcome, " + currentUser.getFullName());

        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel role = UIComponents.createLabel(
                "Role: " + currentUser.getRole());

        role.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel message = UIComponents.createMutedLabel(
                "You have logged in successfully.");

        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton logoutButton =
                UIComponents.createDangerButton("Logout");

        logoutButton.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        logoutButton.addActionListener(
                e -> logout());

        card.add(title);
        card.add(Box.createVerticalStrut(25));

        card.add(welcome);
        card.add(Box.createVerticalStrut(12));

        card.add(role);
        card.add(Box.createVerticalStrut(15));

        card.add(message);
        card.add(Box.createVerticalStrut(25));

        card.add(logoutButton);

        panel.add(card);

        return panel;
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