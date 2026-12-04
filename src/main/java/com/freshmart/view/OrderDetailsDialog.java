
package com.freshmart.view;

import com.freshmart.model.BillSummary;
import com.freshmart.model.CustomerDetails;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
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
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public OrderDetailsDialog(Window owner, Order order) {

        super(owner, "Order Details",
                ModalityType.APPLICATION_MODAL);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order details are required.");
        }

        this.order = order;

        initializeComponents();

        configureWindow(owner);
    }

    private void configureWindow(Window owner) {

        pack();

        GraphicsConfiguration configuration =
                owner != null
                        ? owner.getGraphicsConfiguration()
                        : getGraphicsConfiguration();

        Rectangle bounds = configuration.getBounds();

        Insets screenInsets = Toolkit.getDefaultToolkit()
                .getScreenInsets(configuration);

        int availableWidth = bounds.width
                - screenInsets.left
                - screenInsets.right - 20;

        int availableHeight = bounds.height
                - screenInsets.top
                - screenInsets.bottom - 20;

        int width = Math.min(
                Math.max(getWidth(), 1060),
                availableWidth);

        int height = Math.min(
                Math.max(getHeight(), 580),
                availableHeight);

        setMinimumSize(new Dimension(
                Math.min(900, availableWidth),
                Math.min(520, availableHeight)));

        setSize(width, height);

        setLocationRelativeTo(owner);
    }

    private void initializeComponents() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 10));

        mainPanel.setBackground(GUITheme.BACKGROUND);

        mainPanel.setBorder(
                new EmptyBorder(12, 16, 12, 16));

        mainPanel.add(
                createHeaderPanel(),
                BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(
                new GridBagLayout());

        contentPanel.setOpaque(false);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;

        JPanel informationPanel = new JPanel(
                new GridLayout(1, 2, 10, 0));

        informationPanel.setOpaque(false);

        informationPanel.add(createOrderInformation());

        informationPanel.add(createCustomerInformation());

        constraints.gridy = 0;

        constraints.insets =
                new Insets(0, 0, 8, 0);

        contentPanel.add(
                informationPanel, constraints);

        constraints.gridy = 1;

        contentPanel.add(
                createProductInformation(), constraints);

        constraints.gridy = 2;

        constraints.insets =
                new Insets(0, 0, 0, 0);

        contentPanel.add(
                createBillingInformation(), constraints);

        constraints.gridy = 3;
        constraints.weighty = 1;

        contentPanel.add(
                Box.createVerticalGlue(), constraints);

        // Scrolling is only needed when content exceeds the screen size.
        JScrollPane scrollPane =
                new JScrollPane(contentPanel);

        scrollPane.setBorder(null);

        scrollPane.setOpaque(false);

        scrollPane.getViewport().setOpaque(false);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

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

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = UIComponents.createTitle(
                "Order " + order.getOrderId());

        title.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        panel.add(title);

        panel.add(Box.createVerticalStrut(3));

        panel.add(UIComponents.createMutedLabel(
                "Complete order and billing information"));

        return panel;
    }

    private JPanel createCompactCard() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 6));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(10, 14, 10, 14)));

        return card;
    }

    private JPanel createOrderInformation() {

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading("Order Information"),
                BorderLayout.NORTH);

        JPanel fields = createFieldsPanel();

        addField(fields, "Order ID",
                order.getOrderId());

        addField(fields, "Order Date",
                order.getOrderDate().format(dateTimeFormat));

        addField(fields, "Delivery Date",
                order.getDeliveryDate().format(dateFormat));

        addField(fields, "Delivery Time Slot",
                order.getDeliveryTimeSlot().getDisplayName());

        addField(fields, "Order Status",
                formatText(order.getStatus().name()));

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setOpaque(false);

        wrapper.add(fields, BorderLayout.NORTH);

        card.add(wrapper, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCustomerInformation() {

        CustomerDetails customer =
                order.getCustomerDetails();

        JPanel card = createCompactCard();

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
                new Insets(2, 0, 2, 12);

        panel.add(
                UIComponents.createMutedLabel(label),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(2, 0, 2, 0);

        JTextArea valueArea = new JTextArea(value);

        valueArea.setEditable(false);
        valueArea.setOpaque(false);
        valueArea.setLineWrap(true);
        valueArea.setWrapStyleWord(true);
        valueArea.setFont(GUITheme.BODY_FONT);
        valueArea.setForeground(GUITheme.TEXT);
        valueArea.setBorder(null);
        valueArea.setColumns(26);

        valueArea.setSize(
                new Dimension(240, Short.MAX_VALUE));

        Dimension preferredSize =
                valueArea.getPreferredSize();

        valueArea.setPreferredSize(
                new Dimension(
                        240,
                        preferredSize.height));

        panel.add(valueArea, constraints);
    }

    private JPanel createProductInformation() {

        JPanel card = createCompactCard();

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

        // Use the original product details saved with the order.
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

        table.setRowHeight(26);

        table.setFillsViewportHeight(false);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 30));

        int[] widths = {100, 220, 180, 110, 80, 120};

        for (int i = 0; i < widths.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer rightRenderer =
                new DefaultTableCellRenderer();

        rightRenderer.setHorizontalAlignment(
                SwingConstants.RIGHT);

        table.getColumnModel()
                .getColumn(3)
                .setCellRenderer(rightRenderer);

        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(rightRenderer);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(centerRenderer);

        int tableHeight =
                table.getRowCount() * table.getRowHeight();

        table.setPreferredSize(
                new Dimension(810, tableHeight));

        table.setMinimumSize(
                new Dimension(0, tableHeight));

        // Keep the table header and every product row visible.
        JPanel tablePanel = new JPanel(
                new BorderLayout());

        tablePanel.setBackground(GUITheme.WHITE);

        tablePanel.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        tablePanel.add(
                table.getTableHeader(),
                BorderLayout.NORTH);

        tablePanel.add(table, BorderLayout.CENTER);

        card.add(tablePanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createBillingInformation() {

        BillSummary bill = order.getBillSummary();

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading("Billing Summary"),
                BorderLayout.NORTH);

        JPanel rows = new JPanel(
                new GridLayout(2, 2, 30, 6));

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
                new EmptyBorder(8, 12, 8, 12));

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

        JPanel row = new JPanel(
                new BorderLayout(10, 0));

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
