package com.freshmart.view;

import com.freshmart.model.BillSummary;
import com.freshmart.model.CustomerDetails;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class OrderDetailsDialog extends JDialog {

    private final Order order;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateTimeFormat =
            DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a");

    public OrderDetailsDialog(Window owner, Order order) {

        super(owner, "Order Details",
                ModalityType.APPLICATION_MODAL);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order details are required.");
        }

        this.order = order;

        initializeComponents();

        setSize(850, 690);
        setMinimumSize(new Dimension(720, 550));
        setLocationRelativeTo(owner);
    }

    private void initializeComponents() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 16));

        mainPanel.setBackground(GUITheme.BACKGROUND);

        mainPanel.setBorder(
                new EmptyBorder(20, 24, 20, 24));

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
                new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        headerPanel.setOpaque(false);

        headerPanel.add(
                UIComponents.createTitle(
                        "Order " + order.getOrderId()));

        headerPanel.add(Box.createVerticalStrut(5));

        headerPanel.add(
                UIComponents.createMutedLabel(
                        "Complete order and billing information"));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();

        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        contentPanel.setOpaque(false);

        addSection(contentPanel, createOrderInformation());
        addSection(contentPanel, createCustomerInformation());
        addSection(contentPanel, createProductInformation());
        addSection(contentPanel, createBillingInformation());

        JScrollPane scrollPane =
                new JScrollPane(contentPanel);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttonPanel.setOpaque(false);

        JButton closeButton =
                UIComponents.createPrimaryButton("Close");

        closeButton.addActionListener(
                event -> dispose());

        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        getRootPane().setDefaultButton(closeButton);

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void addSection(
            JPanel contentPanel,
            JPanel section) {

        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        section.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        section.getPreferredSize().height));

        contentPanel.add(section);
        contentPanel.add(Box.createVerticalStrut(12));
    }

    private JPanel createOrderInformation() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 12));

        card.add(
                UIComponents.createHeading("Order Information"),
                BorderLayout.NORTH);

        JPanel fields = createFieldsPanel();

        addField(fields, "Order ID",
                order.getOrderId());

        addField(fields, "Order Date",
                order.getOrderDate().format(dateTimeFormat));

        addField(fields, "Delivery Date",
                order.getDeliveryDate().toString());

        addField(fields, "Delivery Time Slot",
                order.getDeliveryTimeSlot().getDisplayName());

        addField(fields, "Order Status",
                formatText(order.getStatus().name()));

        card.add(fields, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCustomerInformation() {

        CustomerDetails customer =
                order.getCustomerDetails();

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 12));

        card.add(
                UIComponents.createHeading(
                        "Customer Information"),
                BorderLayout.NORTH);

        JPanel fields = createFieldsPanel();

        addField(fields, "Customer ID",
                customer.getCustomerId());

        addField(fields, "Full Name",
                customer.getFullName());

        addField(fields, "NIC",
                customer.getNic());

        addField(fields, "Contact Number",
                customer.getContactNumber());

        addField(fields, "Email",
                customer.getEmail());

        addField(fields, "Delivery Address",
                customer.getDeliveryAddress());

        card.add(fields, BorderLayout.CENTER);

        return card;
    }

    private JPanel createFieldsPanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setOpaque(false);

        return panel;
    }

    private void addField(
            JPanel panel,
            String label,
            String value) {

        int row = panel.getComponentCount() / 2;

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;

        constraints.anchor =
                GridBagConstraints.NORTHWEST;

        constraints.insets =
                new Insets(5, 0, 5, 20);

        panel.add(
                UIComponents.createMutedLabel(label),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(5, 0, 5, 0);

        JTextArea valueArea = new JTextArea(value);

        valueArea.setEditable(false);
        valueArea.setOpaque(false);
        valueArea.setLineWrap(true);
        valueArea.setWrapStyleWord(true);
        valueArea.setFont(GUITheme.BODY_FONT);
        valueArea.setForeground(GUITheme.TEXT);
        valueArea.setBorder(null);
        valueArea.setColumns(32);
        valueArea.setRows(1);

        if (value.length() > 45) {
            valueArea.setRows(
                    Math.min(6, (value.length() / 45) + 1));
        }

        panel.add(valueArea, constraints);
    }

    private JPanel createProductInformation() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 12));

        card.add(
                UIComponents.createHeading("Ordered Products"),
                BorderLayout.NORTH);

        DefaultTableModel model =
                UIComponents.createTableModel(
                        new String[]{
                                "Product ID",
                                "Product Name",
                                "Category",
                                "Unit Price",
                                "Quantity",
                                "Subtotal"
                        });

        // Display the original product details saved with the order.
        for (OrderItem item : order.getItems()) {

            model.addRow(new Object[]{
                    item.getProductId(),
                    item.getProductName(),
                    formatText(item.getCategory().name()),
                    moneyFormat.format(item.getUnitPrice()),
                    item.getQuantity(),
                    moneyFormat.format(item.getSubtotal())
            });
        }

        JTable table = UIComponents.createTable(model);

        int[] widths = {90, 150, 150, 100, 70, 110};

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        scrollPane.setPreferredSize(
                new Dimension(
                        650,
                        Math.min(
                                240,
                                45 + order.getItems().size() * 38)));

        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBillingInformation() {

        BillSummary bill = order.getBillSummary();

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 12));

        card.add(
                UIComponents.createHeading("Billing Summary"),
                BorderLayout.NORTH);

        JPanel rows = new JPanel(
                new GridLayout(4, 1, 0, 10));

        rows.setOpaque(false);

        rows.add(createMoneyRow(
                "Product Total", bill.getProductTotal()));

        rows.add(createMoneyRow(
                "Discount", bill.getDiscount().negate()));

        rows.add(createMoneyRow(
                "Delivery Fee", bill.getDeliveryFee()));

        rows.add(createMoneyRow(
                "Tax", bill.getTax()));

        card.add(rows, BorderLayout.CENTER);

        JPanel totalPanel = new JPanel(
                new BorderLayout(10, 0));

        totalPanel.setBackground(GUITheme.PRIMARY_LIGHT);

        totalPanel.setBorder(
                new EmptyBorder(12, 14, 12, 14));

        JLabel totalLabel =
                UIComponents.createHeading("Final Payable");

        JLabel totalValue =
                UIComponents.createHeading(
                        formatMoney(bill.getFinalAmount()));

        totalValue.setForeground(GUITheme.PRIMARY_DARK);

        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(totalValue, BorderLayout.EAST);

        card.add(totalPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createMoneyRow(
            String label,
            BigDecimal amount) {

        JPanel row = new JPanel(new BorderLayout());

        row.setOpaque(false);

        row.add(
                UIComponents.createLabel(label),
                BorderLayout.WEST);

        row.add(
                UIComponents.createLabel(formatMoney(amount)),
                BorderLayout.EAST);

        return row;
    }

    private String formatMoney(BigDecimal amount) {

        return "LKR " + moneyFormat.format(amount);
    }

    private String formatText(String value) {

        StringBuilder result = new StringBuilder();

        for (String word : value.toLowerCase(Locale.ROOT)
                .split("_")) {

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
