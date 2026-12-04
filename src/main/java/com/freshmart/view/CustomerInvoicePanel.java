package com.freshmart.view;

import com.freshmart.controller.InvoiceController;
import com.freshmart.model.Invoice;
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

public class CustomerInvoicePanel extends JPanel {

    private final InvoiceController invoiceController;

    private final boolean adminMode;

    private final List<Invoice> allInvoices =
            new ArrayList<>();

    private final List<Invoice> filteredInvoices =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateTimeFormat =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy, hh:mm a");

    private JLabel totalLabel;
    private JLabel activeLabel;
    private JLabel cancelledLabel;
    private JLabel statusLabel;

    private JTextField searchField;
    private JComboBox<String> statusFilter;

    private JButton refreshButton;
    private JButton clearButton;
    private JButton viewButton;

    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    private boolean busy;

    public CustomerInvoicePanel(
            InvoiceController invoiceController) {

        this(invoiceController, false);
    }

    protected CustomerInvoicePanel(
            InvoiceController invoiceController,
            boolean adminMode) {

        if (invoiceController == null) {

            throw new IllegalArgumentException(
                    "Invoice controller is required.");
        }

        this.invoiceController = invoiceController;

        this.adminMode = adminMode;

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

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setOpaque(false);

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

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = UIComponents.createTitle(
                adminMode
                        ? "Invoice Management"
                        : "My Invoices");

        JLabel description =
                UIComponents.createMutedLabel(
                        adminMode
                                ? "View and manage customer invoice records."
                                : "View your invoices and complete billing details.");

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        description.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.add(title);

        panel.add(Box.createVerticalStrut(3));

        panel.add(description);

        return panel;
    }

    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 3, 12, 0));

        panel.setOpaque(false);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalLabel = createCountLabel();

        activeLabel = createCountLabel();

        cancelledLabel = createCountLabel();

        panel.add(createSummaryCard(
                "Total Invoices",
                totalLabel,
                GUITheme.PRIMARY));

        panel.add(createSummaryCard(
                "Non-cancelled Orders",
                activeLabel,
                GUITheme.SUCCESS));

        panel.add(createSummaryCard(
                "Cancelled Orders",
                cancelledLabel,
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
                new Dimension(210, 38));

        searchField.setToolTipText(
                adminMode
                        ? "Search by invoice ID, order ID or customer name"
                        : "Search by invoice ID or order ID");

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
                new Dimension(170, 38));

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
                    public void insertUpdate(
                            DocumentEvent event) {

                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(
                            DocumentEvent event) {

                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(
                            DocumentEvent event) {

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
                event -> loadInvoices());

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
                UIComponents.createHeading(
                        "Invoice History"),
                BorderLayout.NORTH);

        String[] columns;

        if (adminMode) {

            columns = new String[]{
                    "Invoice ID",
                    "Order ID",
                    "Customer Name",
                    "Issued Date",
                    "Final Amount (LKR)",
                    "Order Status"
            };

        } else {

            columns = new String[]{
                    "Invoice ID",
                    "Order ID",
                    "Issued Date",
                    "Final Amount (LKR)",
                    "Order Status"
            };
        }

        tableModel =
                UIComponents.createTableModel(columns);

        invoiceTable =
                UIComponents.createTable(tableModel);

        invoiceTable.setRowHeight(28);

        invoiceTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(0, 30));

        invoiceTable.setPreferredScrollableViewportSize(
                new Dimension(0, 254));

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        centerRenderer.setVerticalAlignment(
                SwingConstants.CENTER);

        int[] widths = adminMode
                ? new int[]{100, 100, 180, 180, 150, 130}
                : new int[]{120, 120, 220, 180, 150};

        for (int i = 0;
             i < invoiceTable.getColumnCount();
             i++) {

            invoiceTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);

            invoiceTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        int statusColumn =
                invoiceTable.getColumnCount() - 1;

        invoiceTable.getColumnModel()
                .getColumn(statusColumn)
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

                                    setForeground(
                                            switch (status) {

                                                case "Pending",
                                                     "Preparing" -> new Color(161, 98, 7);

                                                case "Confirmed" -> new Color(37, 99, 235);

                                                case "Out for Delivery" -> new Color(
                                                        37, 99, 235);

                                                case "Delivered" -> GUITheme.SUCCESS;

                                                case "Cancelled" -> GUITheme.DANGER;

                                                default -> GUITheme.TEXT;
                                            });
                                }

                                return this;
                            }
                        });

        invoiceTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {

                        updateButtonStates();
                    }
                });

        invoiceTable.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            MouseEvent event) {

                        if (event.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(event)
                                && invoiceTable.rowAtPoint(
                                event.getPoint()) >= 0
                                && !busy) {

                            viewInvoiceDetails();
                        }
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(invoiceTable);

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

        statusLabel =
                UIComponents.createMutedLabel(
                        "Invoice records will appear here.");

        viewButton =
                UIComponents.createPrimaryButton(
                        "View Invoice");

        viewButton.addActionListener(
                event -> viewInvoiceDetails());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setOpaque(false);

        actions.add(viewButton);

        panel.add(statusLabel, BorderLayout.CENTER);

        panel.add(actions, BorderLayout.EAST);

        return panel;
    }

    public void loadInvoices() {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText("Loading invoices...");

        // Database operations run outside the Swing event thread.
        SwingWorker<List<Invoice>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<Invoice> doInBackground()
                            throws Exception {

                        if (adminMode) {

                            return invoiceController
                                    .getAllInvoices();
                        }

                        return invoiceController
                                .getCustomerInvoices();
                    }

                    @Override
                    protected void done() {

                        try {

                            allInvoices.clear();

                            allInvoices.addAll(get());

                            updateSummary();

                            applyFilters();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            clearDisplayedInvoices();

                            statusLabel.setText(
                                    "Invoice loading was interrupted.");

                        } catch (ExecutionException exception) {

                            clearDisplayedInvoices();

                            statusLabel.setText(
                                    "Unable to load invoices.");

                            showOperationError(
                                    exception.getCause(),
                                    "Unable to load invoices.");

                        } finally {

                            setBusy(false);
                        }
                    }
                };

        worker.execute();
    }

    private void clearDisplayedInvoices() {

        allInvoices.clear();

        filteredInvoices.clear();

        tableModel.setRowCount(0);

        updateSummary();
    }

    private void updateSummary() {

        long cancelled = allInvoices.stream()
                .filter(invoice ->
                        invoice.getOrder().getStatus()
                                == OrderStatus.CANCELLED)
                .count();

        totalLabel.setText(
                String.valueOf(allInvoices.size()));

        activeLabel.setText(
                String.valueOf(
                        allInvoices.size() - cancelled));

        cancelledLabel.setText(
                String.valueOf(cancelled));
    }

    private void applyFilters() {

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedStatus =
                (String) statusFilter.getSelectedItem();

        filteredInvoices.clear();

        invoiceTable.clearSelection();

        tableModel.setRowCount(0);

        for (Invoice invoice : allInvoices) {

            boolean matchesSearch =
                    invoice.getInvoiceId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword)

                            || invoice.getOrder()
                            .getOrderId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            if (adminMode) {

                matchesSearch = matchesSearch

                        || invoice.getCustomerDetails()
                        .getFullName()
                        .toLowerCase(Locale.ROOT)
                        .contains(keyword);
            }

            String status = formatStatus(
                    invoice.getOrder().getStatus());

            boolean matchesStatus =
                    "All Statuses".equals(selectedStatus)

                            || status.equals(selectedStatus);

            if (matchesSearch && matchesStatus) {

                filteredInvoices.add(invoice);

                if (adminMode) {

                    tableModel.addRow(new Object[]{
                            invoice.getInvoiceId(),

                            invoice.getOrder().getOrderId(),

                            invoice.getCustomerDetails()
                                    .getFullName(),

                            invoice.getIssuedDate()
                                    .format(dateTimeFormat),

                            moneyFormat.format(
                                    invoice.getFinalAmount()),

                            status
                    });

                } else {

                    tableModel.addRow(new Object[]{
                            invoice.getInvoiceId(),

                            invoice.getOrder().getOrderId(),

                            invoice.getIssuedDate()
                                    .format(dateTimeFormat),

                            moneyFormat.format(
                                    invoice.getFinalAmount()),

                            status
                    });
                }
            }
        }

        if (allInvoices.isEmpty()) {

            statusLabel.setText(
                    adminMode
                            ? "No invoice records are available."
                            : "You do not have any invoices yet.");

        } else if (filteredInvoices.isEmpty()) {

            statusLabel.setText(
                    "No invoices match your search.");

        } else {

            statusLabel.setText(
                    "Showing "
                            + filteredInvoices.size()
                            + " of "
                            + allInvoices.size()
                            + " invoices.");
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

    private Invoice getSelectedInvoice() {

        int selectedRow =
                invoiceTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow =
                invoiceTable.convertRowIndexToModel(
                        selectedRow);

        if (modelRow < 0
                || modelRow >= filteredInvoices.size()) {

            return null;
        }

        return filteredInvoices.get(modelRow);
    }

    private void updateButtonStates() {

        if (viewButton == null) {
            return;
        }

        viewButton.setEnabled(
                !busy && getSelectedInvoice() != null);
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        refreshButton.setEnabled(!busy);

        clearButton.setEnabled(!busy);

        searchField.setEnabled(!busy);

        statusFilter.setEnabled(!busy);

        invoiceTable.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        updateButtonStates();
    }

    private void viewInvoiceDetails() {

        if (busy) {
            return;
        }

        Invoice selected = getSelectedInvoice();

        if (selected == null) {

            UIComponents.showWarning(
                    this, "Please select an invoice.");

            return;
        }

        String invoiceId = selected.getInvoiceId();

        setBusy(true);

        SwingWorker<Invoice, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Invoice doInBackground()
                            throws Exception {

                        return invoiceController
                                .getInvoiceDetails(invoiceId);
                    }

                    @Override
                    protected void done() {

                        Invoice latestInvoice = null;

                        try {

                            latestInvoice = get();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                        } catch (ExecutionException exception) {

                            showOperationError(
                                    exception.getCause(),
                                    "Unable to load invoice details.");

                        } finally {

                            setBusy(false);
                        }

                        if (latestInvoice != null
                                && isShowing()) {

                            Window owner =
                                    SwingUtilities
                                            .getWindowAncestor(
                                                    CustomerInvoicePanel.this);

                            InvoiceDetailsDialog dialog =
                                    new InvoiceDetailsDialog(
                                            owner, latestInvoice);

                            dialog.setVisible(true);

                            if (isShowing()) {

                                loadInvoices();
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
                    defaultMessage + " Please try again.");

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
