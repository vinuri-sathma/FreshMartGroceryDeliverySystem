
package com.freshmart.view;

import com.freshmart.model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CustomerDashboardView extends JPanel {

    private final MainFrame mainFrame;

    private final String customerName;

    private final CardLayout pageLayout =
            new CardLayout();

    private final Map<String, JButton> navigationButtons =
            new LinkedHashMap<>();

    private JPanel pageContainer;

    private JButton cartButton;

    private CustomerProductCatalogPanel catalogPanel;
    private ShoppingCartPanel shoppingCartPanel;
    private CustomerOrderHistoryPanel orderHistoryPanel;
    private CustomerInvoicePanel customerInvoicePanel;

    private String currentPage;

    public CustomerDashboardView(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        if (!mainFrame.getAuthenticationController()
                .isCustomer()) {

            throw new IllegalStateException(
                    "Customer access is required.");
        }

        customerName =
                mainFrame.getAuthenticationController()
                        .getCurrentUser()
                        .getFullName();

        initializeComponents();

        refreshCartCount();

        showPage("SHOP");
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());

        setBackground(GUITheme.BACKGROUND);

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(createHeaderPanel());
        topPanel.add(createNavigationPanel());

        add(topPanel, BorderLayout.NORTH);

        pageContainer = new JPanel(pageLayout);

        pageContainer.setBackground(GUITheme.BACKGROUND);

        initializePages();

        add(pageContainer, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(20, 0));

        panel.setBackground(GUITheme.PRIMARY_DARK);

        panel.setBorder(
                new EmptyBorder(16, 24, 16, 24));

        JPanel brandPanel = new JPanel();

        brandPanel.setLayout(
                new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        brandPanel.setOpaque(false);

        JLabel brand = new JLabel("FreshMart");

        brand.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        brand.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "GROCERY DELIVERY SYSTEM");

        subtitle.setFont(GUITheme.SMALL_FONT);
        subtitle.setForeground(new Color(187, 247, 208));

        brandPanel.add(brand);
        brandPanel.add(subtitle);

        panel.add(brandPanel, BorderLayout.WEST);

        JPanel accountPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 4));

        accountPanel.setOpaque(false);

        JLabel customerLabel = new JLabel(
                "Hello, " + customerName);

        customerLabel.setFont(GUITheme.BODY_FONT);
        customerLabel.setForeground(Color.WHITE);

        cartButton =
                UIComponents.createSecondaryButton("Cart (0)");

        cartButton.addActionListener(
                event -> showPage("CART"));

        JButton logoutButton =
                UIComponents.createSecondaryButton("Logout");

        logoutButton.addActionListener(
                event -> mainFrame.logout());

        accountPanel.add(customerLabel);
        accountPanel.add(cartButton);
        accountPanel.add(logoutButton);

        panel.add(accountPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createNavigationPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 8));

        panel.setBackground(GUITheme.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, GUITheme.BORDER),
                        new EmptyBorder(0, 14, 0, 14)));

        addNavigationButton(panel, "Shop", "SHOP");

        addNavigationButton(panel, "My Cart", "CART");

        addNavigationButton(panel, "My Orders", "ORDERS");

        addNavigationButton(panel, "Invoices", "INVOICES");

        addNavigationButton(panel, "My Profile", "PROFILE");

        return panel;
    }

    private void addNavigationButton(
            JPanel panel,
            String title,
            String pageName) {

        JButton button =
                UIComponents.createSecondaryButton(title);

        button.setBackground(GUITheme.WHITE);
        button.setForeground(GUITheme.TEXT);

        button.addActionListener(
                event -> showPage(pageName));

        navigationButtons.put(pageName, button);

        panel.add(button);
    }

    private void initializePages() {

        catalogPanel =
                new CustomerProductCatalogPanel(
                        mainFrame.getProductController(),
                        mainFrame.getCartController(),
                        customerName,
                        this::refreshCartCount);

        pageContainer.add(catalogPanel, "SHOP");

        shoppingCartPanel =
                new ShoppingCartPanel(
                        mainFrame.getCartController(),
                        this::refreshCartCount,
                        () -> showPage("SHOP"),
                        this::openCheckout);

        pageContainer.add(shoppingCartPanel, "CART");

        orderHistoryPanel =
                new CustomerOrderHistoryPanel(
                        mainFrame.getOrderController());

        pageContainer.add(orderHistoryPanel, "ORDERS");

        customerInvoicePanel =
                new CustomerInvoicePanel(
                        mainFrame.getInvoiceController());

        pageContainer.add(
                customerInvoicePanel,
                "INVOICES");

        pageContainer.add(
                createPlaceholderPage(
                        "My Profile",
                        "Manage your personal account information."),
                "PROFILE");
    }

    private JPanel createPlaceholderPage(
            String title,
            String description) {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(GUITheme.BACKGROUND);

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLabel = UIComponents.createTitle(title);

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descriptionLabel =
                UIComponents.createMutedLabel(description);

        descriptionLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel noticeLabel =
                UIComponents.createMutedLabel(
                        "This section will be available "
                                + "in the next development steps.");

        noticeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backButton =
                UIComponents.createPrimaryButton(
                        "Continue Shopping");

        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        backButton.addActionListener(
                event -> showPage("SHOP"));

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(descriptionLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(noticeLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(backButton);

        panel.add(card);

        return panel;
    }

    public void showPage(String pageName) {

        if (!mainFrame.getAuthenticationController()
                .isCustomer()) {

            mainFrame.showWelcome();

            return;
        }

        if (!navigationButtons.containsKey(pageName)) {

            UIComponents.showWarning(
                    this, "This page is unavailable.");

            return;
        }

        currentPage = pageName;

        pageLayout.show(pageContainer, pageName);

        updateNavigationSelection();

        refreshCartCount();

        if ("SHOP".equals(pageName)) {

            catalogPanel.loadProducts();

        } else if ("CART".equals(pageName)) {

            shoppingCartPanel.loadCart();

        } else if ("ORDERS".equals(pageName)) {

            orderHistoryPanel.loadOrders();

        } else if ("INVOICES".equals(pageName)) {

            customerInvoicePanel.loadInvoices();
        }

        pageContainer.revalidate();
        pageContainer.repaint();
    }

    private void updateNavigationSelection() {

        for (Map.Entry<String, JButton> entry
                : navigationButtons.entrySet()) {

            boolean active =
                    entry.getKey().equals(currentPage);

            JButton button = entry.getValue();

            button.setBackground(
                    active
                            ? GUITheme.PRIMARY_LIGHT
                            : GUITheme.WHITE);

            button.setForeground(
                    active
                            ? GUITheme.PRIMARY_DARK
                            : GUITheme.TEXT);
        }
    }

    public void refreshCartCount() {

        if (!mainFrame.getAuthenticationController()
                .isCustomer()) {

            return;
        }

        long quantity = mainFrame.getCartController()
                .getTotalQuantity();

        cartButton.setText("Cart (" + quantity + ")");
    }

    private void openCheckout() {

        if (!mainFrame.getAuthenticationController()
                .isCustomer()) {

            mainFrame.showWelcome();

            return;
        }

        if (mainFrame.getCartController().isEmpty()) {

            UIComponents.showWarning(
                    this, "Your shopping cart is empty.");

            return;
        }

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        CheckoutDialog checkoutDialog =
                new CheckoutDialog(
                        owner,
                        mainFrame.getAuthenticationController(),
                        mainFrame.getOrderController());

        checkoutDialog.setVisible(true);

        Order placedOrder =
                checkoutDialog.getPlacedOrder();

        if (!mainFrame.getAuthenticationController()
                .isCustomer()) {

            mainFrame.showWelcome();

            return;
        }

        shoppingCartPanel.loadCart();

        refreshCartCount();

        if (placedOrder != null) {

            OrderSuccessDialog successDialog =
                    new OrderSuccessDialog(
                            owner, placedOrder);

            successDialog.setVisible(true);

            showPage("SHOP");
        }
    }
}
