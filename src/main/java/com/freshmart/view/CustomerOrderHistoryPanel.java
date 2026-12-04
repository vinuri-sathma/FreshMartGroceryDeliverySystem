
package com.freshmart.view;

import com.freshmart.controller.OrderController;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class CustomerOrderHistoryPanel extends JPanel {

    private final OrderController orderController;

    private final List<Order> allOrders =
            new ArrayList<>();

    private final List<Order> filteredOrders =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final DateTimeFormatter dateTimeFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private JLabel totalOrdersLabel;
    private JLabel activeOrdersLabel;
    private JLabel deliveredOrdersLabel;
    private JLabel cancelledOrdersLabel;

    private JTextField searchField;
    private JComboBox<String> statusFilter;

    private JTable orderTable;
    private DefaultTableModel tableModel;

    private JButton refreshButton;
    private JButton clearButton;
    private JButton viewButton;
    private JButton cancelButton;

    private JLabel statusLabel;

    private boolean busy;

    public CustomerOrderHistoryPanel(
            OrderController orderController) {

        this.orderController = orderController;

        initializeComponents();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());

        setBackground(GUITheme.BACKGROUND);

        JPanel page = UIComponents.createPagePanel();

        page.setLayout(new BorderLayout(8, 8));

        page.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));

        JPanel topPanel = new JPanel();

        topPanel.setOpaque(false);

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(createHeadingPanel());

        topPanel.add(Box.createVerticalStrut(8));

        topPanel.add(createSummaryPanel());

        topPanel.add(Box.createVerticalStrut(8));

        topPanel.add(createFilterPanel());

        page.add(topPanel, BorderLayout.NORTH);

        page.add(createTablePanel(), BorderLayout.CENTER);

        page.add(createBottomPanel(), BorderLayout.SOUTH);

        add(page, BorderLayout.CENTER);

        updateButtonStates();
    }

    private JPanel createHeadingPanel() {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title =
                UIComponents.createTitle("My Orders");

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description =
                UIComponents.createMutedLabel(
                        "View your order history and manage your deliveries.");

        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);

        panel.add(Box.createVerticalStrut(3));

        panel.add(description);

        return panel;
    }

    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 4, 12, 0));

        panel.setOpaque(false);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalOrdersLabel = createCountLabel();

        activeOrdersLabel = createCountLabel();

        deliveredOrdersLabel = createCountLabel();

        cancelledOrdersLabel = createCountLabel();

        panel.add(createSummaryCard(
                "Total Orders",
                totalOrdersLabel,
                GUITheme.PRIMARY));

        panel.add(createSummaryCard(
                "Active Orders",
                activeOrdersLabel,
                GUITheme.WARNING));

        panel.add(createSummaryCard(
                "Delivered",
                deliveredOrdersLabel,
                GUITheme.SUCCESS));

        panel.add(createSummaryCard(
                "Cancelled",
                cancelledOrdersLabel,
                GUITheme.DANGER));

        return panel;
    }

    private JLabel createCountLabel() {

        JLabel label = new JLabel("0");

        label.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        return label;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel countLabel,
            Color color) {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(10, 0));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                10, 14, 10, 14)));

        countLabel.setForeground(color);

        countLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        card.add(
                UIComponents.createMutedLabel(title),
                BorderLayout.WEST);

        card.add(countLabel, BorderLayout.EAST);

        return card;
    }

    private JPanel createFilterPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(10, 0));

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                6, 10, 6, 10)));

        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        filters.setOpaque(false);

        searchField = UIComponents.createTextField();

        searchField.setPreferredSize(
                new Dimension(230, 38));

        statusFilter = UIComponents.createComboBox(
                new String[]{
                        "All Statuses",
                        "Pending",
                        "Confirmed",
                        "Preparing",
                        "Out for Delivery",
                        "Delivered",
                        "Cancelled"
                });

        statusFilter.setPreferredSize(
                new Dimension(180, 38));

        filters.add(
                UIComponents.createLabel("Search:"));

        filters.add(searchField);

        filters.add(
                UIComponents.createLabel("Status:"));

        filters.add(statusFilter);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        actions.setOpaque(false);

        clearButton =
                UIComponents.createSecondaryButton("Clear");

        refreshButton =
                UIComponents.createPrimaryButton("Refresh");

        actions.add(clearButton);

        actions.add(refreshButton);

        panel.add(filters, BorderLayout.CENTER);

        panel.add(actions, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilters();
                    }
                });

        statusFilter.addActionListener(
                event -> applyFilters());

        clearButton.addActionListener(event -> {

            searchField.setText("");

            statusFilter.setSelectedIndex(0);

            applyFilters();
        });

        refreshButton.addActionListener(
                event -> loadOrders());

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 6));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12)));

        panel.add(
                UIComponents.createHeading("Order History"),
                BorderLayout.NORTH);

        tableModel = UIComponents.createTableModel(
                new String[]{
                        "Order ID",
                        "Order Date",
                        "Delivery Date",
                        "Delivery Time",
                        "Final Amount (LKR)",
                        "Status"
                });

        orderTable = UIComponents.createTable(tableModel);

        orderTable.setRowHeight(28);

        orderTable.getTableHeader().setPreferredSize(
                new Dimension(0, 30));

        orderTable.setPreferredScrollableViewportSize(
                new Dimension(0, 254));

        orderTable.getColumnModel()
                .getColumn(0).setPreferredWidth(100);

        orderTable.getColumnModel()
                .getColumn(1).setPreferredWidth(180);

        orderTable.getColumnModel()
                .getColumn(2).setPreferredWidth(120);

        orderTable.getColumnModel()
                .getColumn(3).setPreferredWidth(180);

        orderTable.getColumnModel()
                .getColumn(4).setPreferredWidth(140);

        orderTable.getColumnModel()
                .getColumn(5).setPreferredWidth(140);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        centerRenderer.setVerticalAlignment(
                SwingConstants.CENTER);

        for (int i = 0; i < orderTable.getColumnCount(); i++) {

            orderTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        orderTable.getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table,
                                    Object value,
                                    boolean isSelected,
                                    boolean hasFocus,
                                    int row,
                                    int column) {

                                super.getTableCellRendererComponent(
                                        table, value,
                                        isSelected, hasFocus,
                                        row, column);

                                setFont(GUITheme.BUTTON_FONT);

                                setHorizontalAlignment(
                                        SwingConstants.CENTER);

                                setVerticalAlignment(
                                        SwingConstants.CENTER);

                                if (!isSelected) {

                                    String status =
                                            String.valueOf(value);

                                    setForeground(switch (status) {

                                        case "Pending",
                                             "Confirmed",
                                             "Preparing" -> new Color(161, 98, 7);

                                        case "Out for Delivery" -> new Color(37, 99, 235);

                                        case "Delivered" -> GUITheme.SUCCESS;

                                        case "Cancelled" -> GUITheme.DANGER;

                                        default -> GUITheme.TEXT;
                                    });
                                }

                                return this;
                            }
                        });

        orderTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {
                        updateButtonStates();
                    }
                });

        orderTable.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseClicked(MouseEvent event) {

                        if (event.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(event)
                                && orderTable.rowAtPoint(
                                event.getPoint()) >= 0
                                && !busy) {

                            viewOrderDetails();
                        }
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(orderTable);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setMinimumSize(
                new Dimension(0, 0));

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        statusLabel = UIComponents.createMutedLabel(
                "Your orders will appear here.");

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setOpaque(false);

        viewButton =
                UIComponents.createSecondaryButton(
                        "View Details");

        cancelButton =
                UIComponents.createDangerButton(
                        "Cancel Order");

        viewButton.addActionListener(
                event -> viewOrderDetails());

        cancelButton.addActionListener(
                event -> cancelSelectedOrder());

        actions.add(viewButton);

        actions.add(cancelButton);

        panel.add(statusLabel, BorderLayout.CENTER);

        panel.add(actions, BorderLayout.EAST);

        return panel;
    }

    public void loadOrders() {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText("Loading your orders...");

        SwingWorker<List<Order>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<Order> doInBackground()
                            throws Exception {

                        return orderController
                                .getCustomerOrders();
                    }

                    @Override
                    protected void done() {

                        try {

                            allOrders.clear();

                            allOrders.addAll(get());

                            updateSummary();

                            applyFilters();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            clearDisplayedOrders();

                            statusLabel.setText(
                                    "Order loading was interrupted.");

                        } catch (ExecutionException exception) {

                            clearDisplayedOrders();

                            statusLabel.setText(
                                    "Unable to load orders.");

                            showOperationError(
                                    exception.getCause(),
                                    "Unable to load your orders.");

                        } finally {

                            setBusy(false);
                        }
                    }
                };

        worker.execute();
    }

    private void clearDisplayedOrders() {

        allOrders.clear();

        filteredOrders.clear();

        tableModel.setRowCount(0);

        updateSummary();
    }

    private void updateSummary() {

        long active = allOrders.stream()
                .filter(order ->
                        order.getStatus() != OrderStatus.DELIVERED
                                && order.getStatus()
                                != OrderStatus.CANCELLED)
                .count();

        long delivered = allOrders.stream()
                .filter(order ->
                        order.getStatus() == OrderStatus.DELIVERED)
                .count();

        long cancelled = allOrders.stream()
                .filter(order ->
                        order.getStatus() == OrderStatus.CANCELLED)
                .count();

        totalOrdersLabel.setText(
                String.valueOf(allOrders.size()));

        activeOrdersLabel.setText(
                String.valueOf(active));

        deliveredOrdersLabel.setText(
                String.valueOf(delivered));

        cancelledOrdersLabel.setText(
                String.valueOf(cancelled));
    }

    private void applyFilters() {

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedStatus =
                (String) statusFilter.getSelectedItem();

        filteredOrders.clear();

        orderTable.clearSelection();

        tableModel.setRowCount(0);

        for (Order order : allOrders) {

            boolean matchesSearch =
                    order.getOrderId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            boolean matchesStatus =
                    "All Statuses".equals(selectedStatus)
                            || formatStatus(order.getStatus())
                            .equals(selectedStatus);

            if (matchesSearch && matchesStatus) {

                filteredOrders.add(order);

                tableModel.addRow(new Object[]{
                        order.getOrderId(),

                        order.getOrderDate()
                                .format(dateTimeFormat),

                        order.getDeliveryDate()
                                .format(dateFormat),

                        order.getDeliveryTimeSlot()
                                .getDisplayName(),

                        moneyFormat.format(
                                order.getBillSummary()
                                        .getFinalAmount()),

                        formatStatus(order.getStatus())
                });
            }
        }

        if (allOrders.isEmpty()) {

            statusLabel.setText(
                    "You have not placed any orders yet.");

        } else if (filteredOrders.isEmpty()) {

            statusLabel.setText(
                    "No orders match your search.");

        } else {

            statusLabel.setText(
                    "Showing " + filteredOrders.size()
                            + " of " + allOrders.size()
                            + " orders.");
        }

        updateButtonStates();
    }

    private String formatStatus(OrderStatus status) {

        return switch (status) {

            case PENDING -> "Pending";

            case CONFIRMED -> "Confirmed";

            case PREPARING -> "Preparing";

            case OUT_FOR_DELIVERY -> "Out for Delivery";

            case DELIVERED -> "Delivered";

            case CANCELLED -> "Cancelled";
        };
    }

    private Order getSelectedOrder() {

        int selectedRow = orderTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow =
                orderTable.convertRowIndexToModel(selectedRow);

        if (modelRow < 0
                || modelRow >= filteredOrders.size()) {

            return null;
        }

        return filteredOrders.get(modelRow);
    }

    private void updateButtonStates() {

        if (viewButton == null || cancelButton == null) {
            return;
        }

        Order selected = getSelectedOrder();

        viewButton.setEnabled(
                !busy && selected != null);

        cancelButton.setEnabled(
                !busy
                        && selected != null
                        && selected.canCancel());
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        refreshButton.setEnabled(!busy);

        clearButton.setEnabled(!busy);

        searchField.setEnabled(!busy);

        statusFilter.setEnabled(!busy);

        orderTable.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        updateButtonStates();
    }

    private void viewOrderDetails() {

        if (busy) {
            return;
        }

        Order selected = getSelectedOrder();

        if (selected == null) {

            UIComponents.showWarning(
                    this, "Please select an order.");

            return;
        }

        String orderId = selected.getOrderId();

        setBusy(true);

        SwingWorker<Order, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Order doInBackground()
                            throws Exception {

                        return orderController
                                .getOrderDetails(orderId);
                    }

                    @Override
                    protected void done() {

                        Order latestOrder = null;

                        try {

                            latestOrder = get();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                        } catch (ExecutionException exception) {

                            showOperationError(
                                    exception.getCause(),
                                    "Unable to load order details.");

                        } finally {

                            setBusy(false);
                        }

                        if (latestOrder != null && isShowing()) {

                            Window owner =
                                    SwingUtilities
                                            .getWindowAncestor(
                                                    CustomerOrderHistoryPanel.this);

                            OrderDetailsDialog dialog =
                                    new OrderDetailsDialog(
                                            owner, latestOrder);

                            dialog.setVisible(true);

                            loadOrders();
                        }
                    }
                };

        worker.execute();
    }

    private void cancelSelectedOrder() {

        if (busy) {
            return;
        }

        Order selected = getSelectedOrder();

        if (selected == null) {

            UIComponents.showWarning(
                    this, "Please select an order.");

            return;
        }

        if (!selected.canCancel()) {

            UIComponents.showWarning(
                    this,
                    "This order is no longer eligible for cancellation.");

            return;
        }

        String orderId = selected.getOrderId();

        boolean confirmed = UIComponents.confirm(
                this,
                "Are you sure you want to cancel order "
                        + orderId + "?\n\n"
                        + "This action cannot be undone.",
                "Cancel Order");

        if (!confirmed) {
            return;
        }

        setBusy(true);

        statusLabel.setText(
                "Cancelling order " + orderId + "...");

        // The controller validates cancellation and restores stock.
        SwingWorker<Order, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Order doInBackground()
                            throws Exception {

                        return orderController
                                .cancelOrder(orderId);
                    }

                    @Override
                    protected void done() {

                        try {

                            Order cancelledOrder = get();

                            if (isShowing()) {

                                UIComponents.showSuccess(
                                        CustomerOrderHistoryPanel.this,
                                        "Order "
                                                + cancelledOrder.getOrderId()
                                                + " has been cancelled successfully.");
                            }

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                        } catch (ExecutionException exception) {

                            showOperationError(
                                    exception.getCause(),
                                    "Unable to cancel the order.");

                        } finally {

                            setBusy(false);

                            if (isShowing()) {
                                loadOrders();
                            }
                        }
                    }
                };

        worker.execute();
    }

    private void showOperationError(
            Throwable cause,
            String defaultMessage) {

        if (!isShowing()) {
            return;
        }

        if (cause instanceof SQLException) {

            UIComponents.showError(
                    this,
                    defaultMessage
                            + " Please try again.");

        } else if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            UIComponents.showWarning(
                    this, cause.getMessage());

        } else {

            UIComponents.showError(
                    this, defaultMessage);
        }
    }
}
