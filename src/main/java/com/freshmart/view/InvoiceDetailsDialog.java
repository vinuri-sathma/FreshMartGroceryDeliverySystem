package com.freshmart.view;

import com.freshmart.model.CustomerDetails;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class InvoiceDetailsDialog extends JDialog {

    private final Invoice invoice;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateTimeFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public InvoiceDetailsDialog(
            Window owner,
            Invoice invoice) {

        super(owner, "Invoice Details",
                ModalityType.APPLICATION_MODAL);

        if (invoice == null) {
            throw new IllegalArgumentException(
                    "Invoice is required.");
        }

        this.invoice = invoice;

        initializeComponents();

        configureWindow(owner);
    }

    private void initializeComponents() {

        JPanel root = new JPanel(
                new BorderLayout(0, 10));

        root.setBackground(GUITheme.BACKGROUND);

        root.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 16, 12, 16));

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS));

        content.setOpaque(false);

        JPanel informationPanel = new JPanel(
                new GridLayout(1, 2, 10, 0));

        informationPanel.setOpaque(false);

        informationPanel.add(
                createInvoiceInformation());

        informationPanel.add(
                createCustomerInformation());

        content.add(informationPanel);

        content.add(Box.createVerticalStrut(10));

        content.add(createProductsPanel());

        content.add(Box.createVerticalStrut(10));

        content.add(createBillingPanel());

        JPanel contentWrapper = new JPanel(
                new BorderLayout());

        contentWrapper.setOpaque(false);

        contentWrapper.add(
                content, BorderLayout.NORTH);

        JScrollPane scrollPane =
                new JScrollPane(contentWrapper);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(
                GUITheme.BACKGROUND);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        root.add(scrollPane, BorderLayout.CENTER);

        root.add(createFooter(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        titlePanel.setOpaque(false);

        JLabel title = UIComponents.createTitle(
                "FreshMart Invoice");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        title.setForeground(GUITheme.PRIMARY_DARK);

        titlePanel.add(title);

        titlePanel.add(Box.createVerticalStrut(3));

        titlePanel.add(
                UIComponents.createMutedLabel(
                        "FreshMart Grocery Delivery System"));

        JLabel invoiceNumber = new JLabel(
                invoice.getInvoiceId());

        invoiceNumber.setFont(
                GUITheme.HEADING_FONT);

        invoiceNumber.setForeground(
                GUITheme.PRIMARY);

        panel.add(titlePanel, BorderLayout.WEST);

        panel.add(invoiceNumber, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCompactCard() {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 6));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                10, 14, 10, 14)));

        return card;
    }

    private JPanel createInvoiceInformation() {

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading(
                        "Invoice Information"),
                BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridBagLayout());

        fields.setOpaque(false);

        Order order = invoice.getOrder();

        addField(fields, 0,
                "Invoice ID",
                invoice.getInvoiceId());

        addField(fields, 1,
                "Order ID",
                order.getOrderId());

        addField(fields, 2,
                "Issued Date",
                invoice.getIssuedDate()
                        .format(dateTimeFormat));

        addField(fields, 3,
                "Delivery Date",
                order.getDeliveryDate()
                        .format(dateFormat));

        addField(fields, 4,
                "Delivery Time",
                order.getDeliveryTimeSlot()
                        .getDisplayName());

        addField(fields, 5,
                "Order Status",
                formatText(order.getStatus().name()));

        card.add(fields, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCustomerInformation() {

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading(
                        "Customer Information"),
                BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridBagLayout());

        fields.setOpaque(false);

        CustomerDetails customer =
                invoice.getCustomerDetails();

        addField(fields, 0,
                "Customer ID",
                customer.getCustomerId());

        addField(fields, 1,
                "Full Name",
                customer.getFullName());

        addField(fields, 2,
                "NIC",
                customer.getNic());

        addField(fields, 3,
                "Contact Number",
                customer.getContactNumber());

        addField(fields, 4,
                "Email",
                customer.getEmail());

        addField(fields, 5,
                "Delivery Address",
                customer.getDeliveryAddress());

        card.add(fields, BorderLayout.CENTER);

        return card;
    }

    private void addField(
            JPanel panel,
            int row,
            String label,
            String value) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = row;

        constraints.gridx = 0;

        constraints.anchor =
                GridBagConstraints.NORTHWEST;

        constraints.insets =
                new Insets(3, 0, 3, 12);

        JLabel fieldLabel =
                UIComponents.createMutedLabel(label);

        panel.add(fieldLabel, constraints);

        JTextArea valueArea = new JTextArea(value);

        valueArea.setFont(GUITheme.BODY_FONT);

        valueArea.setForeground(GUITheme.TEXT);

        valueArea.setEditable(false);

        valueArea.setFocusable(false);

        valueArea.setOpaque(false);

        valueArea.setLineWrap(true);

        valueArea.setWrapStyleWord(true);

        valueArea.setColumns(24);

        valueArea.setBorder(null);

        constraints.gridx = 1;

        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(3, 0, 3, 0);

        panel.add(valueArea, constraints);
    }

    private JPanel createProductsPanel() {

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading(
                        "Ordered Products"),
                BorderLayout.NORTH);

        DefaultTableModel model =
                UIComponents.createTableModel(
                        new String[]{
                                "Product ID",
                                "Product Name",
                                "Category",
                                "Unit Price (LKR)",
                                "Quantity",
                                "Subtotal (LKR)"
                        });

        for (OrderItem item : invoice.getItems()) {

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

        table.setRowHeight(28);

        table.setFocusable(false);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 30));

        int[] widths = {
                100, 210, 170, 130, 80, 130
        };

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        centerRenderer.setVerticalAlignment(
                SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        int tableHeight =
                table.getRowCount() * table.getRowHeight();

        table.setPreferredSize(
                new Dimension(820, tableHeight));

        table.setMinimumSize(
                new Dimension(0, tableHeight));

        JPanel tablePanel = new JPanel(
                new BorderLayout());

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

    private JPanel createBillingPanel() {

        JPanel card = createCompactCard();

        card.add(
                UIComponents.createHeading(
                        "Billing Summary"),
                BorderLayout.NORTH);

        JPanel amountsPanel = new JPanel(
                new GridLayout(2, 2, 24, 6));

        amountsPanel.setOpaque(false);

        amountsPanel.add(createAmountRow(
                "Product Total",
                formatMoney(invoice.getProductTotal()),
                GUITheme.TEXT));

        amountsPanel.add(createAmountRow(
                "Discount",
                "- " + formatMoney(invoice.getDiscount()),
                GUITheme.SUCCESS));

        amountsPanel.add(createAmountRow(
                "Delivery Fee",
                formatMoney(invoice.getDeliveryFee()),
                GUITheme.TEXT));

        amountsPanel.add(createAmountRow(
                "Tax",
                formatMoney(invoice.getTax()),
                GUITheme.TEXT));

        card.add(amountsPanel, BorderLayout.CENTER);

        JPanel finalPanel = new JPanel(
                new BorderLayout(10, 0));

        finalPanel.setBackground(
                GUITheme.PRIMARY_LIGHT);

        finalPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 12));

        JLabel finalLabel = new JLabel(
                "Final Payable Amount");

        finalLabel.setFont(GUITheme.BUTTON_FONT);

        finalLabel.setForeground(
                GUITheme.PRIMARY_DARK);

        JLabel finalAmount = new JLabel(
                formatMoney(invoice.getFinalAmount()));

        finalAmount.setFont(
                GUITheme.HEADING_FONT);

        finalAmount.setForeground(
                GUITheme.PRIMARY_DARK);

        finalPanel.add(finalLabel, BorderLayout.WEST);

        finalPanel.add(finalAmount, BorderLayout.EAST);

        card.add(finalPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createAmountRow(
            String label,
            String amount,
            Color color) {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JLabel amountLabel = new JLabel(amount);

        amountLabel.setFont(GUITheme.BUTTON_FONT);

        amountLabel.setForeground(color);

        panel.add(
                UIComponents.createLabel(label),
                BorderLayout.WEST);

        panel.add(amountLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createFooter() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JLabel message = UIComponents.createMutedLabel(
                "Thank you for choosing FreshMart.");

        if ("CANCELLED".equals(
                invoice.getOrder().getStatus().name())) {

            message.setText(
                    "Cancelled order - invoice retained for reference.");

            message.setForeground(GUITheme.DANGER);
        }

        JButton closeButton =
                UIComponents.createPrimaryButton("Close");

        closeButton.addActionListener(
                event -> dispose());

        panel.add(message, BorderLayout.WEST);

        panel.add(closeButton, BorderLayout.EAST);

        return panel;
    }

    private String formatMoney(BigDecimal amount) {

        return "LKR " + moneyFormat.format(amount);
    }

    private String formatText(String value) {

        String[] words = value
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

    private void configureWindow(Window owner) {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        pack();

        GraphicsConfiguration configuration =
                owner == null
                        ? getGraphicsConfiguration()
                        : owner.getGraphicsConfiguration();

        Rectangle bounds = configuration.getBounds();

        Insets insets = Toolkit.getDefaultToolkit()
                .getScreenInsets(configuration);

        int availableWidth = bounds.width
                - insets.left - insets.right - 20;

        int availableHeight = bounds.height
                - insets.top - insets.bottom - 20;

        setSize(
                Math.min(
                        Math.max(getWidth(), 1060),
                        availableWidth),
                Math.min(
                        Math.max(getHeight(), 580),
                        availableHeight));

        setMinimumSize(new Dimension(
                Math.min(900, availableWidth),
                Math.min(520, availableHeight)));

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        setLocationRelativeTo(owner);
    }
}
