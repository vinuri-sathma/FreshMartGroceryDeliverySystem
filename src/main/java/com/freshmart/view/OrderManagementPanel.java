package com.freshmart.view;

import com.freshmart.controller.OrderController;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class OrderManagementPanel extends JPanel {

    private final OrderController orderController;

    private final List<Order> allOrders =
            new ArrayList<>();

    private final List<Order> displayedOrders =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private JLabel totalValue;
    private JLabel pendingValue;
    private JLabel processingValue;
    private JLabel deliveredValue;
    private JLabel cancelledValue;

    private JLabel statusLabel;
    private JLabel countLabel;

    private JTextField searchField;
    private JComboBox<String> statusComboBox;

    private JTable orderTable;
    private DefaultTableModel tableModel;

    private JButton refreshButton;
    private JButton clearButton;
    private JButton viewButton;
    private JButton updateButton;

    private boolean busy;

    public OrderManagementPanel(
            OrderController orderController) {

        this.orderController = orderController;

        initializeComponents();
        updateActionButtons();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout(0, 14));

        setBackground(GUITheme.BACKGROUND);

        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setOpaque(false);

        JPanel headerPanel = createHeaderPanel();
        JPanel statisticsPanel = createStatisticsPanel();
        JPanel filterPanel = createFilterPanel();

        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statisticsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(statisticsPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(filterPanel);

        add(topPanel, BorderLayout.NORTH);

        add(createTablePanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createTitle("Order Management"));

        headingPanel.add(Box.createVerticalStrut(5));

        headingPanel.add(
                UIComponents.createMutedLabel(
                        "View customer orders and manage delivery progress."));

        headingPanel.add(Box.createVerticalStrut(4));

        statusLabel = UIComponents.createMutedLabel(
                "Ready to load orders.");

        headingPanel.add(statusLabel);

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                event -> loadOrders());

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttons.setOpaque(false);
        buttons.add(refreshButton);

        panel.add(headingPanel, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);

        return panel;
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 5, 10, 0));

        panel.setOpaque(false);

        totalValue = createStatisticValue(GUITheme.PRIMARY);

        pendingValue = createStatisticValue(
                new Color(180, 83, 9));

        processingValue = createStatisticValue(
                new Color(37, 99, 235));

        deliveredValue = createStatisticValue(
                GUITheme.SUCCESS);

        cancelledValue = createStatisticValue(
                GUITheme.DANGER);

        panel.add(createStatisticCard(
                "Total Orders", totalValue));

        panel.add(createStatisticCard(
                "Pending", pendingValue));

        panel.add(createStatisticCard(
                "Processing", processingValue));

        panel.add(createStatisticCard(
                "Delivered", deliveredValue));

        panel.add(createStatisticCard(
                "Cancelled", cancelledValue));

        panel.setPreferredSize(
                new Dimension(650, 95));

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 95));

        return panel;
    }

    private JLabel createStatisticValue(Color color) {

        JLabel label = new JLabel("--");

        label.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        label.setForeground(color);

        return label;
    }

    private JPanel createStatisticCard(
            String title,
            JLabel value) {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 8));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(12, 12, 12, 12)));

        panel.add(
                UIComponents.createMutedLabel(title),
                BorderLayout.NORTH);

        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFilterPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new GridBagLayout());

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(12, 14, 12, 14)));

        searchField = UIComponents.createTextField();

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search order ID or customer name...");

        statusComboBox = UIComponents.createComboBox(
                new String[]{
                        "All Statuses",
                        "Pending",
                        "Confirmed",
                        "Preparing",
                        "Out for Delivery",
                        "Delivered",
                        "Cancelled"
                });

        statusComboBox.setPreferredSize(
                new Dimension(210, 40));

        clearButton =
                UIComponents.createSecondaryButton("Clear");

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = 0;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(0, 0, 0, 12);

        constraints.gridx = 0;
        constraints.weightx = 1;

        panel.add(createFilterField(
                "Search Orders", searchField), constraints);

        constraints.gridx = 1;
        constraints.weightx = 0;

        panel.add(createFilterField(
                "Order Status", statusComboBox), constraints);

        constraints.gridx = 2;

        constraints.anchor = GridBagConstraints.SOUTH;

        constraints.insets = new Insets(0, 0, 0, 0);

        panel.add(clearButton, constraints);

        searchField.getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        applyFilters();
                    }
                });

        statusComboBox.addActionListener(
                event -> applyFilters());

        clearButton.addActionListener(
                event -> clearFilters());

        return panel;
    }

    private JPanel createFilterField(
            String title,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setOpaque(false);

        panel.add(
                UIComponents.createLabel(title),
                BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 12));

        JPanel headingPanel = new JPanel(
                new BorderLayout());

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createHeading("Order Records"),
                BorderLayout.WEST);

        countLabel = UIComponents.createMutedLabel(
                "0 orders found");

        headingPanel.add(countLabel, BorderLayout.EAST);

        tableModel = UIComponents.createTableModel(
                new String[]{
                        "Order ID",
                        "Customer",
                        "Order Date",
                        "Delivery Date",
                        "Amount (LKR)",
                        "Status"
                });

        orderTable = UIComponents.createTable(tableModel);

        orderTable.setRowHeight(40);

        int[] widths = {100, 170, 110, 110, 125, 140};

        for (int i = 0; i < widths.length; i++) {

            orderTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        configureTableRenderers();

        orderTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {
                        updateActionButtons();
                    }
                });

        orderTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent event) {

                        if (event.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(event)
                                && orderTable.rowAtPoint(
                                event.getPoint()) >= 0
                                && !busy) {

                            openOrderDialog(false);
                        }
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(orderTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        scrollPane.setPreferredSize(
                new Dimension(650, 230));

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        actionPanel.setOpaque(false);

        updateButton =
                UIComponents.createPrimaryButton("Update Status");

        viewButton =
                UIComponents.createSecondaryButton("View Details");

        updateButton.addActionListener(
                event -> openOrderDialog(true));

        viewButton.addActionListener(
                event -> openOrderDialog(false));

        actionPanel.add(updateButton);
        actionPanel.add(viewButton);

        panel.add(headingPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void configureTableRenderers() {

        DefaultTableCellRenderer amountRenderer =
                new DefaultTableCellRenderer();

        amountRenderer.setHorizontalAlignment(
                SwingConstants.RIGHT);

        orderTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(amountRenderer);

        orderTable.getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table,
                                    Object value,
                                    boolean selected,
                                    boolean focused,
                                    int row,
                                    int column) {

                                super.getTableCellRendererComponent(
                                        table, value, selected,
                                        focused, row, column);

                                setHorizontalAlignment(
                                        SwingConstants.CENTER);

                                setFont(GUITheme.BUTTON_FONT);

                                if (value instanceof OrderStatus status) {

                                    setText(formatStatus(status));

                                    Color color = switch (status) {

                                        case PENDING ->
                                                new Color(180, 83, 9);

                                        case CONFIRMED, PREPARING,
                                             OUT_FOR_DELIVERY ->
                                                new Color(37, 99, 235);

                                        case DELIVERED ->
                                                GUITheme.SUCCESS;

                                        case CANCELLED ->
                                                GUITheme.DANGER;
                                    };

                                    setForeground(color);

                                } else {

                                    setText("");
                                    setForeground(GUITheme.TEXT);
                                }

                                return this;
                            }
                        });
    }

    // Load orders without blocking the Swing interface.
    public void loadOrders() {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText("Loading orders...");
        statusLabel.setForeground(GUITheme.MUTED_TEXT);

        SwingWorker<List<Order>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<Order> doInBackground()
                            throws Exception {

                        return orderController.getAllOrders();
                    }

                    @Override
                    protected void done() {

                        try {

                            List<Order> orders = get();

                            allOrders.clear();
                            allOrders.addAll(orders);

                            updateStatistics();
                            applyFilters();

                            statusLabel.setText(
                                    orders.isEmpty()
                                            ? "No customer orders available."
                                            : "Orders loaded successfully.");

                            statusLabel.setForeground(
                                    orders.isEmpty()
                                            ? GUITheme.MUTED_TEXT
                                            : GUITheme.SUCCESS);

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            clearOrderData();

                            showError(
                                    "Order loading was interrupted.");

                        } catch (ExecutionException exception) {

                            clearOrderData();

                            handleError(exception.getCause());

                        } finally {

                            setBusy(false);
                        }
                    }
                };

        worker.execute();
    }

    private void updateStatistics() {

        int pending = 0;
        int processing = 0;
        int delivered = 0;
        int cancelled = 0;

        for (Order order : allOrders) {

            switch (order.getStatus()) {

                case PENDING -> pending++;

                case CONFIRMED, PREPARING,
                     OUT_FOR_DELIVERY -> processing++;

                case DELIVERED -> delivered++;

                case CANCELLED -> cancelled++;
            }
        }

        totalValue.setText(
                String.valueOf(allOrders.size()));

        pendingValue.setText(String.valueOf(pending));

        processingValue.setText(String.valueOf(processing));

        deliveredValue.setText(String.valueOf(delivered));

        cancelledValue.setText(String.valueOf(cancelled));
    }

    // Apply the keyword and status filters together.
    private void applyFilters() {

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        OrderStatus selectedStatus =
                getSelectedStatus();

        displayedOrders.clear();

        tableModel.setRowCount(0);

        for (Order order : allOrders) {

            boolean matchesKeyword =
                    order.getOrderId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword)

                            || order.getCustomerDetails()
                            .getFullName()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            boolean matchesStatus =
                    selectedStatus == null
                            || order.getStatus() == selectedStatus;

            if (matchesKeyword && matchesStatus) {

                displayedOrders.add(order);

                tableModel.addRow(new Object[]{
                        order.getOrderId(),
                        order.getCustomerDetails().getFullName(),
                        order.getOrderDate().toLocalDate(),
                        order.getDeliveryDate(),
                        moneyFormat.format(
                                order.getBillSummary().getFinalAmount()),
                        order.getStatus()
                });
            }
        }

        countLabel.setText(
                displayedOrders.size()
                        + (displayedOrders.size() == 1
                        ? " order found"
                        : " orders found"));

        orderTable.clearSelection();

        updateActionButtons();
    }

    private OrderStatus getSelectedStatus() {

        return switch (statusComboBox.getSelectedIndex()) {

            case 1 -> OrderStatus.PENDING;

            case 2 -> OrderStatus.CONFIRMED;

            case 3 -> OrderStatus.PREPARING;

            case 4 -> OrderStatus.OUT_FOR_DELIVERY;

            case 5 -> OrderStatus.DELIVERED;

            case 6 -> OrderStatus.CANCELLED;

            default -> null;
        };
    }

    private void clearFilters() {

        searchField.setText("");

        statusComboBox.setSelectedIndex(0);

        applyFilters();
    }

    private Order getSelectedOrder() {

        int row = orderTable.getSelectedRow();

        if (row < 0) {
            return null;
        }

        int modelRow =
                orderTable.convertRowIndexToModel(row);

        if (modelRow >= displayedOrders.size()) {
            return null;
        }

        return displayedOrders.get(modelRow);
    }

    private void openOrderDialog(boolean updateMode) {

        if (busy) {
            return;
        }

        Order selectedOrder = getSelectedOrder();

        if (selectedOrder == null) {

            UIComponents.showWarning(
                    this, "Please select an order.");

            return;
        }

        setBusy(true);

        SwingWorker<Order, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Order doInBackground()
                            throws Exception {

                        return orderController.getOrderDetails(
                                selectedOrder.getOrderId());
                    }

                    @Override
                    protected void done() {

                        Order latestOrder;

                        try {

                            latestOrder = get();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            showError(
                                    "The operation was interrupted.");

                            return;

                        } catch (ExecutionException exception) {

                            handleError(exception.getCause());

                            return;

                        } finally {

                            setBusy(false);
                        }

                        if (!OrderManagementPanel.this.isShowing()) {
                            return;
                        }

                        Window owner =
                                SwingUtilities.getWindowAncestor(
                                        OrderManagementPanel.this);

                        if (updateMode) {

                            if (OrderStatusUpdateDialog.getNextStatus(
                                    latestOrder.getStatus()) == null) {

                                UIComponents.showWarning(
                                        OrderManagementPanel.this,
                                        "This order cannot be updated.");

                                loadOrders();

                                return;
                            }

                            OrderStatusUpdateDialog dialog =
                                    new OrderStatusUpdateDialog(
                                            owner,
                                            orderController,
                                            latestOrder);

                            dialog.setVisible(true);

                        } else {

                            OrderDetailsDialog dialog =
                                    new OrderDetailsDialog(
                                            owner, latestOrder);

                            dialog.setVisible(true);
                        }

                        loadOrders();
                    }
                };

        worker.execute();
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        searchField.setEnabled(!busy);
        statusComboBox.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);

        orderTable.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        updateActionButtons();
    }

    private void updateActionButtons() {

        Order selectedOrder = getSelectedOrder();

        viewButton.setEnabled(
                !busy && selectedOrder != null);

        updateButton.setEnabled(
                !busy
                        && selectedOrder != null
                        && OrderStatusUpdateDialog.getNextStatus(
                        selectedOrder.getStatus()) != null);
    }

    private void clearOrderData() {

        allOrders.clear();

        totalValue.setText("--");
        pendingValue.setText("--");
        processingValue.setText("--");
        deliveredValue.setText("--");
        cancelledValue.setText("--");

        applyFilters();
    }

    private void handleError(Throwable cause) {

        if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            showError(cause.getMessage());

        } else if (cause instanceof SQLException) {

            showError(
                    "Unable to access orders. "
                            + "Check the database connection.");

        } else {

            showError("An unexpected error occurred.");
        }
    }

    private void showError(String message) {

        statusLabel.setText(message);
        statusLabel.setForeground(GUITheme.DANGER);

        UIComponents.showError(this, message);
    }

    private String formatStatus(OrderStatus status) {

        StringBuilder result = new StringBuilder();

        for (String word : status.name()
                .toLowerCase(Locale.ROOT).split("_")) {

            if (!result.isEmpty()) {
                result.append(" ");
            }

            result.append(
                    Character.toUpperCase(word.charAt(0)));

            result.append(word.substring(1));
        }

        return result.toString();
    }
}
