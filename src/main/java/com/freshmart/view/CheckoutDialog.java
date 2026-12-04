package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;
import com.freshmart.controller.OrderController;
import com.freshmart.model.BillSummary;
import com.freshmart.model.Customer;
import com.freshmart.model.DeliveryTimeSlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutionException;

public class CheckoutDialog extends JDialog {

    private final AuthenticationController authenticationController;
    private final OrderController orderController;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private OrderController.CheckoutPreview checkoutPreview;

    private Order placedOrder;

    private JLabel customerNameLabel;
    private JLabel contactLabel;
    private JTextArea addressArea;

    private JSpinner deliveryDateSpinner;

    private JComboBox<DeliveryTimeSlot> timeSlotComboBox;

    private JTable orderTable;
    private DefaultTableModel tableModel;

    private JLabel productTotalLabel;
    private JLabel discountLabel;
    private JLabel deliveryFeeLabel;
    private JLabel taxLabel;
    private JLabel finalAmountLabel;
    private JLabel statusLabel;

    private JButton confirmButton;
    private JButton cancelButton;

    private boolean busy;
    private boolean checkoutReady;

    public CheckoutDialog(
            Window owner,
            AuthenticationController authenticationController,
            OrderController orderController) {

        super(owner, "Checkout",
                ModalityType.APPLICATION_MODAL);

        this.authenticationController =
                authenticationController;

        this.orderController = orderController;

        initializeComponents();

        configureDialog(owner);

        loadCheckout();
    }

    private void configureDialog(Window owner) {

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        setSize(900, 740);

        setMinimumSize(new Dimension(720, 550));

        setLocationRelativeTo(owner);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {
                closeDialog();
            }
        });

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void initializeComponents() {

        JPanel root = UIComponents.createPagePanel();

        root.setLayout(new BorderLayout(12, 12));

        root.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 20, 16, 20));

        JPanel headingPanel = new JPanel();

        headingPanel.setOpaque(false);

        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        JLabel title = UIComponents.createTitle("Checkout");

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description =
                UIComponents.createMutedLabel(
                        "Review your order and select your delivery details.");

        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(4));
        headingPanel.add(description);

        root.add(headingPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());

        contentPanel.setBackground(GUITheme.BACKGROUND);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(0, 0, 12, 0);

        constraints.gridy = 0;
        contentPanel.add(createCustomerPanel(), constraints);

        constraints.gridy = 1;
        contentPanel.add(createDeliveryPanel(), constraints);

        constraints.gridy = 2;
        contentPanel.add(createOrderItemsPanel(), constraints);

        constraints.gridy = 3;
        constraints.insets = new Insets(0, 0, 0, 0);

        contentPanel.add(createBillPanel(), constraints);

        constraints.gridy = 4;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;

        JPanel spacer = new JPanel();

        spacer.setOpaque(false);

        contentPanel.add(spacer, constraints);

        JScrollPane scrollPane =
                new JScrollPane(contentPanel);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(20);

        root.add(scrollPane, BorderLayout.CENTER);

        root.add(createActionPanel(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createCustomerPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 10));

        panel.add(
                UIComponents.createHeading("Customer Details"),
                BorderLayout.NORTH);

        JPanel details = new JPanel(new GridBagLayout());

        details.setOpaque(false);

        customerNameLabel = UIComponents.createLabel("--");

        contactLabel = UIComponents.createLabel("--");

        addressArea = UIComponents.createTextArea(2, 30);

        addressArea.setEditable(false);
        addressArea.setFocusable(false);
        addressArea.setOpaque(false);
        addressArea.setBorder(null);

        addDetailRow(details, 0,
                "Customer Name", customerNameLabel);

        addDetailRow(details, 1,
                "Contact Number", contactLabel);

        addDetailRow(details, 2,
                "Delivery Address", addressArea);

        panel.add(details, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDeliveryPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 10));

        panel.add(
                UIComponents.createHeading("Delivery Details"),
                BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridLayout(1, 2, 16, 0));

        fields.setOpaque(false);

        Date tomorrow = Date.from(
                LocalDate.now().plusDays(1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant());

        SpinnerDateModel dateModel =
                new SpinnerDateModel(
                        tomorrow,
                        tomorrow,
                        null,
                        Calendar.DAY_OF_MONTH);

        deliveryDateSpinner = new JSpinner(dateModel);

        deliveryDateSpinner.setFont(GUITheme.BODY_FONT);

        deliveryDateSpinner.setPreferredSize(
                new Dimension(240, 38));

        JSpinner.DateEditor dateEditor =
                new JSpinner.DateEditor(
                        deliveryDateSpinner, "dd MMM yyyy");

        deliveryDateSpinner.setEditor(dateEditor);

        dateEditor.getTextField().setFocusLostBehavior(
                JFormattedTextField.PERSIST);

        timeSlotComboBox =
                UIComponents.createComboBox(
                        DeliveryTimeSlot.values());

        timeSlotComboBox.setSelectedIndex(-1);

        fields.add(createField(
                "Delivery Date *", deliveryDateSpinner));

        fields.add(createField(
                "Delivery Time Slot *", timeSlotComboBox));

        panel.add(fields, BorderLayout.CENTER);

        panel.add(
                UIComponents.createMutedLabel(
                        "Delivery is available from tomorrow onwards."),
                BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createField(
            String title, JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 6));

        panel.setOpaque(false);

        panel.add(
                UIComponents.createLabel(title),
                BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrderItemsPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 10));

        panel.add(
                UIComponents.createHeading("Order Items"),
                BorderLayout.NORTH);

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price (LKR)",
                "Quantity",
                "Subtotal (LKR)"
        };

        tableModel = UIComponents.createTableModel(columns);

        orderTable = UIComponents.createTable(tableModel);

        orderTable.setRowHeight(30);

        orderTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        orderTable.getColumnModel().getColumn(1)
                .setPreferredWidth(180);

        orderTable.getColumnModel().getColumn(2)
                .setPreferredWidth(150);

        JPanel tableContainer = new JPanel(
                new BorderLayout());

        tableContainer.setBackground(GUITheme.WHITE);

        tableContainer.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        tableContainer.add(
                orderTable.getTableHeader(),
                BorderLayout.NORTH);

        tableContainer.add(
                orderTable, BorderLayout.CENTER);

        panel.add(tableContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBillPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 12));

        panel.add(
                UIComponents.createHeading("Bill Summary"),
                BorderLayout.NORTH);

        JPanel details = new JPanel(new GridBagLayout());

        details.setOpaque(false);

        productTotalLabel = createAmountLabel();

        discountLabel = createAmountLabel();

        deliveryFeeLabel = createAmountLabel();

        taxLabel = createAmountLabel();

        finalAmountLabel = createAmountLabel();

        finalAmountLabel.setFont(GUITheme.TITLE_FONT);

        finalAmountLabel.setForeground(GUITheme.PRIMARY);

        addDetailRow(details, 0,
                "Product Total", productTotalLabel);

        addDetailRow(details, 1,
                "Discount", discountLabel);

        addDetailRow(details, 2,
                "Delivery Fee", deliveryFeeLabel);

        addDetailRow(details, 3,
                "Tax", taxLabel);

        panel.add(details, BorderLayout.CENTER);

        JPanel finalPanel = new JPanel(
                new BorderLayout(12, 0));

        finalPanel.setBackground(GUITheme.PRIMARY_LIGHT);

        finalPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 14, 12, 14));

        finalPanel.add(
                UIComponents.createHeading(
                        "Final Payable Amount"),
                BorderLayout.WEST);

        finalPanel.add(
                finalAmountLabel,
                BorderLayout.EAST);

        panel.add(finalPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel createAmountLabel() {

        JLabel label = UIComponents.createLabel("LKR 0.00");

        label.setHorizontalAlignment(SwingConstants.RIGHT);

        return label;
    }

    private void addDetailRow(
            JPanel panel,
            int row,
            String title,
            JComponent value) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(4, 0, 4, 20);

        panel.add(
                UIComponents.createMutedLabel(title),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(4, 0, 4, 0);

        panel.add(value, constraints);
    }

    private JPanel createActionPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10));

        panel.setOpaque(false);

        statusLabel = UIComponents.createMutedLabel(
                "Preparing checkout...");

        panel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttons.setOpaque(false);

        cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        confirmButton =
                UIComponents.createPrimaryButton(
                        "Confirm & Place Order");

        confirmButton.setEnabled(false);

        cancelButton.addActionListener(
                event -> closeDialog());

        confirmButton.addActionListener(
                event -> confirmOrder());

        buttons.add(cancelButton);
        buttons.add(confirmButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private record CheckoutData(
            Customer customer,
            OrderController.CheckoutPreview preview) {
    }

    // Load the latest customer and order information.
    private void loadCheckout() {

        checkoutReady = false;

        setBusy(true, "Preparing checkout...");

        SwingWorker<CheckoutData, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected CheckoutData doInBackground()
                            throws Exception {

                        Customer customer =
                                authenticationController
                                        .getCustomerProfile();

                        OrderController.CheckoutPreview preview =
                                orderController.prepareCheckout();

                        return new CheckoutData(
                                customer, preview);
                    }

                    @Override
                    protected void done() {

                        try {

                            CheckoutData data = get();

                            checkoutPreview = data.preview();

                            displayCustomer(data.customer());

                            displayOrderItems();

                            displayBill(
                                    checkoutPreview.billSummary());

                            checkoutReady = true;

                            setBusy(false,
                                    "Select your delivery details.");

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            handleLoadFailure(exception);

                        } catch (ExecutionException exception) {

                            handleLoadFailure(
                                    exception.getCause());
                        }
                    }
                };

        worker.execute();
    }

    private void displayCustomer(Customer customer) {

        customerNameLabel.setText(
                customer.getFullName());

        contactLabel.setText(
                customer.getContactNumber());

        addressArea.setText(
                customer.getDeliveryAddress());

        addressArea.setCaretPosition(0);
    }

    private void displayOrderItems() {

        tableModel.setRowCount(0);

        for (OrderItem item : checkoutPreview.items()) {

            String category = switch (item.getCategory()) {

                case VEGETABLES -> "Vegetables";
                case FRUITS -> "Fruits";
                case DAIRY -> "Dairy";
                case HOUSEHOLD_ESSENTIALS ->
                        "Household Essentials";
            };

            tableModel.addRow(new Object[]{
                    item.getProductId(),
                    item.getProductName(),
                    category,
                    moneyFormat.format(item.getUnitPrice()),
                    item.getQuantity(),
                    moneyFormat.format(item.getSubtotal())
            });
        }

        int rowHeight = Math.max(
                1, orderTable.getRowCount())
                * orderTable.getRowHeight();

        orderTable.setPreferredSize(
                new Dimension(700, rowHeight));

        orderTable.setMinimumSize(
                new Dimension(0, rowHeight));

        orderTable.revalidate();

        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private void displayBill(BillSummary bill) {

        productTotalLabel.setText(
                "LKR " + moneyFormat.format(
                        bill.getProductTotal()));

        discountLabel.setText(
                "- LKR " + moneyFormat.format(
                        bill.getDiscount()));

        deliveryFeeLabel.setText(
                "LKR " + moneyFormat.format(
                        bill.getDeliveryFee()));

        taxLabel.setText(
                "LKR " + moneyFormat.format(
                        bill.getTax()));

        finalAmountLabel.setText(
                "LKR " + moneyFormat.format(
                        bill.getFinalAmount()));
    }

    private void handleLoadFailure(Throwable cause) {

        checkoutReady = false;

        setBusy(false, "Unable to prepare checkout.");

        showCheckoutError(cause);

        dispose();
    }

    private LocalDate readDeliveryDate()
            throws ParseException {

        deliveryDateSpinner.commitEdit();

        Date selectedDate =
                (Date) deliveryDateSpinner.getValue();

        return selectedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void confirmOrder() {

        if (busy || !checkoutReady
                || checkoutPreview == null) {

            return;
        }

        LocalDate deliveryDate;

        try {

            deliveryDate = readDeliveryDate();

        } catch (ParseException exception) {

            UIComponents.showWarning(
                    this, "Please enter a valid delivery date.");

            return;
        }

        if (!deliveryDate.isAfter(LocalDate.now())) {

            UIComponents.showWarning(
                    this,
                    "Delivery date must be tomorrow or later.");

            return;
        }

        DeliveryTimeSlot timeSlot =
                (DeliveryTimeSlot)
                        timeSlotComboBox.getSelectedItem();

        if (timeSlot == null) {

            UIComponents.showWarning(
                    this, "Please select a delivery time slot.");

            return;
        }

        boolean confirmed = UIComponents.confirm(
                this,
                "Place this order for LKR "
                        + moneyFormat.format(
                        checkoutPreview.billSummary()
                                .getFinalAmount())
                        + "?",
                "Confirm Order");

        if (!confirmed) {
            return;
        }

        placeOrder(deliveryDate, timeSlot);
    }

    // Submit the reviewed order without blocking the interface.
    private void placeOrder(
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot) {

        setBusy(true, "Placing your order. Please wait...");

        SwingWorker<Order, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Order doInBackground()
                            throws Exception {

                        return orderController.placeOrder(
                                checkoutPreview,
                                deliveryDate,
                                timeSlot);
                    }

                    @Override
                    protected void done() {

                        try {

                            placedOrder = get();

                            checkoutReady = false;

                            dispose();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            handleOrderFailure(exception);

                        } catch (ExecutionException exception) {

                            handleOrderFailure(
                                    exception.getCause());
                        }
                    }
                };

        worker.execute();
    }

    private void handleOrderFailure(Throwable cause) {

        checkoutReady = false;

        setBusy(false, "Order confirmation unsuccessful.");

        showCheckoutError(cause);

        dispose();
    }

    private void showCheckoutError(Throwable cause) {

        if (cause instanceof SQLException) {

            UIComponents.showError(
                    this,
                    "Unable to confirm the operation. "
                            + "Please check your order history "
                            + "before trying again.");

        } else if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            UIComponents.showWarning(
                    this, cause.getMessage());

        } else {

            UIComponents.showError(
                    this,
                    "An unexpected checkout error occurred. "
                            + "Please check your order history.");
        }
    }

    private void setBusy(
            boolean busy, String message) {

        this.busy = busy;

        statusLabel.setText(message);

        deliveryDateSpinner.setEnabled(
                !busy && checkoutReady);

        timeSlotComboBox.setEnabled(
                !busy && checkoutReady);

        confirmButton.setEnabled(
                !busy && checkoutReady);

        cancelButton.setEnabled(!busy);

        setCursor(busy
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
    }

    private void closeDialog() {

        if (!busy) {
            dispose();
        }
    }

    public Order getPlacedOrder() {

        return placedOrder;
    }
}
