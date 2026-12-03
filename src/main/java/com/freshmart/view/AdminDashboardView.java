package com.freshmart.view;

import com.freshmart.controller.AdminDashboardController;
import com.freshmart.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdminDashboardView extends JPanel {

    private final MainFrame mainFrame;
    private final AdminDashboardController dashboardController;
    private final String administratorName;

    private final CardLayout pageLayout = new CardLayout();

    private final Map<String, JButton> navigationButtons =
            new LinkedHashMap<>();

    private JPanel pageContainer;
    private JLabel pageTitleLabel;
    private AdminHomePanel homePanel;
    private ProductManagementPanel productManagementPanel;
    private InventoryManagementPanel inventoryManagementPanel;
    private OrderManagementPanel orderManagementPanel;

    private String currentPage;

    public AdminDashboardView(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        if (!mainFrame.getAuthenticationController().isAdmin()) {

            throw new IllegalStateException(
                    "Administrator access is required.");
        }

        User administrator = mainFrame
                .getAuthenticationController()
                .getCurrentUser();

        administratorName = administrator.getFullName();

        dashboardController = new AdminDashboardController(
                mainFrame.getAuthenticationController(),
                mainFrame.getProductController(),
                mainFrame.getOrderController());

        initializeComponents();

        showPage("DASHBOARD");
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());
        setBackground(GUITheme.BACKGROUND);

        add(createSidebar(), BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(GUITheme.BACKGROUND);

        mainPanel.add(createHeader(), BorderLayout.NORTH);

        pageContainer = new JPanel(pageLayout);

        pageContainer.setBackground(GUITheme.BACKGROUND);

        initializePages();

        mainPanel.add(pageContainer, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(GUITheme.PRIMARY_DARK);

        sidebar.setPreferredSize(new Dimension(225, 0));

        sidebar.setBorder(
                new EmptyBorder(22, 14, 18, 14));

        sidebar.add(createBrandPanel(), BorderLayout.NORTH);

        JPanel navigationPanel = new JPanel();

        navigationPanel.setLayout(
                new BoxLayout(
                        navigationPanel,
                        BoxLayout.Y_AXIS));

        navigationPanel.setOpaque(false);

        JLabel menuLabel = new JLabel("MAIN MENU");

        menuLabel.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        menuLabel.setForeground(
                new Color(187, 247, 208));

        menuLabel.setBorder(
                new EmptyBorder(0, 10, 12, 0));

        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigationPanel.add(menuLabel);

        addNavigationButton(
                navigationPanel,
                "Dashboard",
                "DASHBOARD");

        addNavigationButton(
                navigationPanel,
                "Manage Products",
                "PRODUCTS");

        addNavigationButton(
                navigationPanel,
                "Inventory",
                "INVENTORY");

        addNavigationButton(
                navigationPanel,
                "Manage Orders",
                "ORDERS");

        addNavigationButton(
                navigationPanel,
                "Invoices",
                "INVOICES");

        navigationPanel.add(Box.createVerticalGlue());

        sidebar.add(navigationPanel, BorderLayout.CENTER);

        sidebar.add(
                createSidebarFooter(),
                BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createBrandPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        panel.setBorder(
                new EmptyBorder(0, 10, 30, 0));

        JLabel brandLabel = new JLabel("FreshMart");

        brandLabel.setFont(
                new Font("SansSerif", Font.BOLD, 29));

        brandLabel.setForeground(Color.WHITE);

        JLabel portalLabel = new JLabel("ADMIN PORTAL");

        portalLabel.setFont(
                new Font("SansSerif", Font.BOLD, 11));

        portalLabel.setForeground(
                new Color(187, 247, 208));

        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        portalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(brandLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(portalLabel);
        panel.add(Box.createVerticalStrut(22));

        JSeparator separator = new JSeparator();

        separator.setForeground(
                new Color(74, 130, 95));

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1));

        panel.add(separator);

        return panel;
    }

    private void addNavigationButton(
            JPanel navigationPanel,
            String buttonText,
            String pageName) {

        JButton button = new JButton(buttonText);

        button.setFont(GUITheme.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(GUITheme.PRIMARY_DARK);

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46));

        button.setPreferredSize(new Dimension(197, 46));

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(
                e -> showPage(pageName));

        navigationButtons.put(pageName, button);

        navigationPanel.add(button);

        navigationPanel.add(
                Box.createVerticalStrut(8));
    }

    private JPanel createSidebarFooter() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        JSeparator separator = new JSeparator();

        separator.setForeground(
                new Color(74, 130, 95));

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1));

        JButton logoutButton = new JButton("Logout");

        logoutButton.setFont(GUITheme.BUTTON_FONT);

        logoutButton.setBackground(
                new Color(22, 101, 52));

        logoutButton.setForeground(Color.WHITE);

        logoutButton.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);

        logoutButton.setHorizontalAlignment(
                SwingConstants.LEFT);

        logoutButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        logoutButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        logoutButton.addActionListener(
                e -> mainFrame.logout());

        JLabel footerLabel =
                new JLabel("FreshMart Management System");

        footerLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 10));

        footerLabel.setForeground(
                new Color(187, 247, 208));

        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(separator);
        panel.add(Box.createVerticalStrut(15));
        panel.add(logoutButton);
        panel.add(Box.createVerticalStrut(15));
        panel.add(footerLabel);

        return panel;
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout(15, 0));

        header.setBackground(Color.WHITE);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0,
                                GUITheme.BORDER),
                        new EmptyBorder(15, 24, 15, 24)));

        pageTitleLabel =
                UIComponents.createHeading(
                        "Administrator Dashboard");

        JPanel accountPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0));

        accountPanel.setOpaque(false);

        JLabel avatarLabel = new JLabel(
                "A", SwingConstants.CENTER);

        avatarLabel.setFont(
                new Font("SansSerif", Font.BOLD, 18));

        avatarLabel.setForeground(
                GUITheme.PRIMARY_DARK);

        avatarLabel.setBackground(
                GUITheme.PRIMARY_LIGHT);

        avatarLabel.setOpaque(true);

        avatarLabel.setPreferredSize(
                new Dimension(42, 42));

        JPanel informationPanel = new JPanel();

        informationPanel.setLayout(
                new BoxLayout(
                        informationPanel,
                        BoxLayout.Y_AXIS));

        informationPanel.setOpaque(false);

        JLabel nameLabel =
                UIComponents.createLabel(
                        administratorName);

        nameLabel.setFont(GUITheme.BUTTON_FONT);

        JLabel roleLabel =
                UIComponents.createMutedLabel(
                        "Administrator");

        informationPanel.add(nameLabel);

        informationPanel.add(
                Box.createVerticalStrut(4));

        informationPanel.add(roleLabel);

        accountPanel.add(avatarLabel);
        accountPanel.add(informationPanel);

        header.add(pageTitleLabel, BorderLayout.WEST);

        header.add(accountPanel, BorderLayout.EAST);

        return header;
    }


    private void initializePages() {

        homePanel = new AdminHomePanel(
                dashboardController,
                administratorName,
                this::showPage);

        pageContainer.add(homePanel, "DASHBOARD");

        productManagementPanel =
                new ProductManagementPanel(
                        mainFrame.getProductController());

        pageContainer.add(
                productManagementPanel,
                "PRODUCTS");

        // Temporary pages for the remaining management modules.
        inventoryManagementPanel =
                new InventoryManagementPanel(
                        mainFrame.getProductController());

        pageContainer.add(
                inventoryManagementPanel,
                "INVENTORY");

        orderManagementPanel =
                new OrderManagementPanel(
                        mainFrame.getOrderController());

        pageContainer.add(
                orderManagementPanel,
                "ORDERS");

        pageContainer.add(
                createPlaceholderPage(
                        "Invoice Management",
                        "View customer invoices and billing details."),
                "INVOICES");
    }


    private JPanel createPlaceholderPage(
            String title,
            String description) {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(GUITheme.BACKGROUND);

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLabel =
                UIComponents.createTitle(title);

        titleLabel.setForeground(GUITheme.PRIMARY_DARK);

        JLabel descriptionLabel =
                UIComponents.createLabel(description);

        JLabel messageLabel =
                UIComponents.createMutedLabel(
                        "This section will be available in the next development steps.");

        JButton backButton =
                UIComponents.createSecondaryButton(
                        "Back to Dashboard");

        backButton.addActionListener(
                e -> showPage("DASHBOARD"));

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        descriptionLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        messageLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(descriptionLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(25));
        card.add(backButton);

        panel.add(card);

        return panel;
    }


    public void showPage(String pageName) {

        if (!mainFrame.getAuthenticationController().isAdmin()) {

            mainFrame.showWelcome();

            return;
        }

        boolean openAddProduct =
                "ADD_PRODUCT".equals(pageName);

        if (openAddProduct) {

            pageName = "PRODUCTS";
        }

        if (!navigationButtons.containsKey(pageName)) {

            UIComponents.showWarning(
                    this,
                    "The requested page is not available.");

            return;
        }

        String previousPage = currentPage;

        currentPage = pageName;

        pageLayout.show(pageContainer, pageName);

        pageTitleLabel.setText(getPageTitle(pageName));

        updateNavigationSelection(pageName);

        // Refresh statistics when returning to the dashboard.
        if ("DASHBOARD".equals(pageName)
                && previousPage != null
                && !"DASHBOARD".equals(previousPage)) {

            homePanel.loadDashboardData();
        }

        pageContainer.revalidate();
        pageContainer.repaint();

        // Open the product form directly from the dashboard.
        if ("PRODUCTS".equals(pageName)) {

            if (openAddProduct) {

                productManagementPanel.openAddProductDialog();
            }

            productManagementPanel.loadProducts();
        }
        if ("INVENTORY".equals(pageName)) {

            inventoryManagementPanel.loadInventory();
        }
        if ("ORDERS".equals(pageName)) {

            orderManagementPanel.loadOrders();
        }
    }


    private String getPageTitle(String pageName) {

        return switch (pageName) {

            case "DASHBOARD" ->
                    "Administrator Dashboard";

            case "PRODUCTS" ->
                    "Manage Products";

            case "INVENTORY" ->
                    "Inventory Management";

            case "ORDERS" ->
                    "Manage Orders";

            case "INVOICES" ->
                    "Invoice Management";

            default ->
                    "Administrator Dashboard";
        };
    }

    private void updateNavigationSelection(
            String selectedPage) {

        for (Map.Entry<String, JButton> entry
                : navigationButtons.entrySet()) {

            JButton button = entry.getValue();

            boolean selected =
                    entry.getKey().equals(selectedPage);

            button.setBackground(
                    selected
                            ? GUITheme.PRIMARY
                            : GUITheme.PRIMARY_DARK);

            button.setForeground(Color.WHITE);
        }
    }
}