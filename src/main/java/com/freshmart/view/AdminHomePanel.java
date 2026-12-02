package com.freshmart.view;

import com.freshmart.controller.AdminDashboardController;
import com.freshmart.model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class AdminHomePanel extends JPanel {

    private final AdminDashboardController dashboardController;
    private final String administratorName;
    private final Consumer<String> navigationHandler;

    private JLabel totalProductsLabel;
    private JLabel lowStockLabel;
    private JLabel outOfStockLabel;
    private JLabel totalOrdersLabel;
    private JLabel pendingOrdersLabel;
    private JLabel deliveredOrdersLabel;

    private JLabel statusLabel;
    private JButton refreshButton;
    private DefaultTableModel recentOrdersModel;

    private final DecimalFormat amountFormat =
            new DecimalFormat("#,##0.00");

    public AdminHomePanel(
            AdminDashboardController dashboardController,
            String administratorName,
            Consumer<String> navigationHandler) {

        this.dashboardController = dashboardController;
        this.administratorName = administratorName;
        this.navigationHandler = navigationHandler;

        initializeComponents();
        loadDashboardData();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());
        setBackground(GUITheme.BACKGROUND);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        contentPanel.setBackground(GUITheme.BACKGROUND);
        contentPanel.setBorder(
                new EmptyBorder(18, 20, 18, 20));

        JPanel welcomePanel = createWelcomePanel();
        JPanel statisticsPanel = createStatisticsPanel();
        JPanel quickActionsPanel = createQuickActionsPanel();
        JPanel recentOrdersPanel = createRecentOrdersPanel();

        welcomePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statisticsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickActionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recentOrdersPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(welcomePanel);
        contentPanel.add(Box.createVerticalStrut(12));

        contentPanel.add(statisticsPanel);
        contentPanel.add(Box.createVerticalStrut(12));

        contentPanel.add(quickActionsPanel);
        contentPanel.add(Box.createVerticalStrut(12));

        contentPanel.add(recentOrdersPanel);
        contentPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPane =
                new JScrollPane(contentPanel);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createWelcomePanel() {

        JPanel panel = new JPanel(
                new BorderLayout(15, 10));

        panel.setOpaque(false);

        JPanel textPanel = new JPanel();

        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.setOpaque(false);

        JLabel welcomeLabel = UIComponents.createTitle(
                "Welcome back, " + administratorName + "!");

        welcomeLabel.setForeground(GUITheme.PRIMARY_DARK);

        JLabel descriptionLabel =
                UIComponents.createMutedLabel(
                        "Here is an overview of your grocery delivery system.");

        statusLabel = UIComponents.createMutedLabel(
                "Loading dashboard data...");

        textPanel.add(welcomeLabel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(descriptionLabel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(statusLabel);

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                e -> loadDashboardData());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);

        panel.add(textPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 110));

        return panel;
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 6, 10, 0));

        panel.setOpaque(false);

        totalProductsLabel =
                createStatisticValue(GUITheme.PRIMARY);

        lowStockLabel =
                createStatisticValue(new Color(180, 83, 9));

        outOfStockLabel =
                createStatisticValue(GUITheme.DANGER);

        totalOrdersLabel =
                createStatisticValue(GUITheme.PRIMARY);

        pendingOrdersLabel =
                createStatisticValue(new Color(180, 83, 9));

        deliveredOrdersLabel =
                createStatisticValue(GUITheme.SUCCESS);

        panel.add(createStatisticCard(
                "Total Products",
                totalProductsLabel,
                GUITheme.PRIMARY));

        panel.add(createStatisticCard(
                "Low Stock",
                lowStockLabel,
                GUITheme.WARNING));

        panel.add(createStatisticCard(
                "Out of Stock",
                outOfStockLabel,
                GUITheme.DANGER));

        panel.add(createStatisticCard(
                "Total Orders",
                totalOrdersLabel,
                GUITheme.PRIMARY));

        panel.add(createStatisticCard(
                "Pending Orders",
                pendingOrdersLabel,
                GUITheme.WARNING));

        panel.add(createStatisticCard(
                "Delivered",
                deliveredOrdersLabel,
                GUITheme.SUCCESS));

        panel.setPreferredSize(
                new Dimension(600, 105));

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105));

        return panel;
    }

    private JLabel createStatisticValue(Color color) {

        JLabel label = new JLabel("--");

        label.setFont(
                new Font("SansSerif", Font.BOLD, 32));

        label.setForeground(color);

        return label;
    }

    private JPanel createStatisticCard(
            String title,
            JLabel valueLabel,
            Color accentColor) {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(8, 0));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(10, 8, 10, 8)));

        JPanel accentPanel = new JPanel();

        accentPanel.setBackground(accentColor);
        accentPanel.setPreferredSize(new Dimension(5, 60));

        JPanel informationPanel = new JPanel();

        informationPanel.setLayout(
                new BoxLayout(
                        informationPanel,
                        BoxLayout.Y_AXIS));

        informationPanel.setOpaque(false);

        JLabel titleLabel =
                UIComponents.createMutedLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        titleLabel.setToolTipText(title);

        informationPanel.add(titleLabel);
        informationPanel.add(Box.createVerticalStrut(10));
        informationPanel.add(valueLabel);

        card.add(accentPanel, BorderLayout.WEST);
        card.add(informationPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createQuickActionsPanel() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 15));

        JLabel heading =
                UIComponents.createHeading("Quick Actions");

        JPanel buttonsPanel = new JPanel(
                new GridLayout(1, 3, 12, 0));

        buttonsPanel.setOpaque(false);

        JButton addProductButton =
                UIComponents.createPrimaryButton(
                        "Add Product");

        JButton inventoryButton =
                UIComponents.createSecondaryButton(
                        "View Inventory");

        JButton ordersButton =
                UIComponents.createSecondaryButton(
                        "Manage Orders");

        addProductButton.addActionListener(
                e -> navigationHandler.accept("ADD_PRODUCT"));

        inventoryButton.addActionListener(
                e -> navigationHandler.accept("INVENTORY"));

        ordersButton.addActionListener(
                e -> navigationHandler.accept("ORDERS"));

        buttonsPanel.add(addProductButton);
        buttonsPanel.add(inventoryButton);
        buttonsPanel.add(ordersButton);

        card.add(heading, BorderLayout.NORTH);
        card.add(buttonsPanel, BorderLayout.CENTER);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105));

        return card;
    }

    private JPanel createRecentOrdersPanel() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 15));

        JPanel headerPanel = new JPanel(
                new BorderLayout());

        headerPanel.setOpaque(false);

        JLabel heading =
                UIComponents.createHeading("Recent Orders");

        JButton viewAllButton =
                UIComponents.createSecondaryButton("View All");

        viewAllButton.addActionListener(
                e -> navigationHandler.accept("ORDERS"));

        headerPanel.add(heading, BorderLayout.WEST);
        headerPanel.add(viewAllButton, BorderLayout.EAST);

        String[] columns = {
                "Order ID",
                "Customer",
                "Delivery Date",
                "Amount (LKR)",
                "Status"
        };

        recentOrdersModel =
                UIComponents.createTableModel(columns);

        JTable table =
                UIComponents.createTable(recentOrdersModel);

        table.getColumnModel()
                .getColumn(0).setPreferredWidth(90);

        table.getColumnModel()
                .getColumn(1).setPreferredWidth(180);

        table.getColumnModel()
                .getColumn(2).setPreferredWidth(110);

        table.getColumnModel()
                .getColumn(3).setPreferredWidth(120);

        table.getColumnModel()
                .getColumn(4).setPreferredWidth(120);

        JScrollPane tableScrollPane =
                new JScrollPane(table);

        tableScrollPane.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        tableScrollPane.setPreferredSize(
                new Dimension(600, 190));

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(tableScrollPane, BorderLayout.CENTER);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 275));

        return card;
    }

    // Load database information without freezing the interface.
    public void loadDashboardData() {

        if (!refreshButton.isEnabled()) {
            return;
        }

        refreshButton.setEnabled(false);
        refreshButton.setText("Loading...");

        statusLabel.setText("Loading dashboard data...");
        statusLabel.setForeground(GUITheme.MUTED_TEXT);

        SwingWorker<
                AdminDashboardController.DashboardData,
                Void> worker = new SwingWorker<>() {

            @Override
            protected AdminDashboardController.DashboardData
            doInBackground() throws SQLException {

                return dashboardController.getDashboardData();
            }

            @Override
            protected void done() {

                try {

                    AdminDashboardController.DashboardData data =
                            get();

                    displayDashboardData(data);

                    statusLabel.setText(
                            "Dashboard data is up to date.");

                    statusLabel.setForeground(GUITheme.SUCCESS);

                } catch (InterruptedException exception) {

                    Thread.currentThread().interrupt();

                    showLoadingError(
                            "Dashboard loading was interrupted.");

                } catch (ExecutionException exception) {

                    Throwable cause = exception.getCause();

                    if (cause instanceof SQLException) {

                        showLoadingError(
                                "Unable to load dashboard data. "
                                        + "Please check the database connection.");

                    } else if (cause instanceof IllegalStateException) {

                        showLoadingError(cause.getMessage());

                    } else {

                        showLoadingError(
                                "Unable to load dashboard data.");
                    }

                } finally {

                    refreshButton.setEnabled(true);
                    refreshButton.setText("Refresh");
                }
            }
        };

        worker.execute();
    }

    private void displayDashboardData(
            AdminDashboardController.DashboardData data) {

        totalProductsLabel.setText(
                String.valueOf(data.getTotalProducts()));

        lowStockLabel.setText(
                String.valueOf(data.getLowStockProducts()));

        outOfStockLabel.setText(
                String.valueOf(data.getOutOfStockProducts()));

        totalOrdersLabel.setText(
                String.valueOf(data.getTotalOrders()));

        pendingOrdersLabel.setText(
                String.valueOf(data.getPendingOrders()));

        deliveredOrdersLabel.setText(
                String.valueOf(data.getDeliveredOrders()));

        recentOrdersModel.setRowCount(0);

        for (Order order : data.getRecentOrders()) {

            recentOrdersModel.addRow(new Object[]{
                    order.getOrderId(),

                    order.getCustomerDetails()
                            .getFullName(),

                    order.getDeliveryDate(),

                    amountFormat.format(
                            order.getBillSummary()
                                    .getFinalAmount()),

                    formatStatus(
                            order.getStatus().name())
            });
        }

        if (data.getRecentOrders().isEmpty()) {

            recentOrdersModel.addRow(new Object[]{
                    "-",
                    "No orders available",
                    "-",
                    "-",
                    "-"
            });
        }
    }

    private String formatStatus(String status) {

        String[] words = status
                .toLowerCase(Locale.ROOT)
                .split("_");

        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (!result.isEmpty()) {
                result.append(" ");
            }

            result.append(
                    Character.toUpperCase(word.charAt(0)));

            result.append(word.substring(1));
        }

        return result.toString();
    }

    private void showLoadingError(String message) {

        statusLabel.setText(message);
        statusLabel.setForeground(GUITheme.DANGER);

        totalProductsLabel.setText("--");
        lowStockLabel.setText("--");
        outOfStockLabel.setText("--");
        totalOrdersLabel.setText("--");
        pendingOrdersLabel.setText("--");
        deliveredOrdersLabel.setText("--");

        recentOrdersModel.setRowCount(0);
    }
}