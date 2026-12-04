
package com.freshmart.view;

import com.freshmart.model.Order;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

public class OrderSuccessDialog extends JDialog {

    private final Order order;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public OrderSuccessDialog(
            Window owner, Order order) {

        super(owner, "Order Successful",
                ModalityType.APPLICATION_MODAL);

        this.order = order;

        initializeComponents();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        pack();

        setMinimumSize(new Dimension(520, 560));

        setSize(
                Math.max(getWidth(), 520),
                Math.max(getHeight(), 560));

        setResizable(false);

        setLocationRelativeTo(owner);

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void initializeComponents() {

        JPanel root = UIComponents.createPagePanel();

        root.setLayout(new BorderLayout(16, 16));

        JPanel headingPanel = new JPanel();

        headingPanel.setOpaque(false);

        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        JLabel successIcon = new JLabel("\u2713");

        successIcon.setFont(
                new Font("SansSerif", Font.BOLD, 44));

        successIcon.setForeground(GUITheme.SUCCESS);

        successIcon.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel title =
                UIComponents.createTitle(
                        "Order Placed Successfully!");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 23));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description =
                UIComponents.createMutedLabel(
                        "Thank you for shopping with FreshMart.");

        description.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        headingPanel.add(successIcon);

        headingPanel.add(Box.createVerticalStrut(5));

        headingPanel.add(title);

        headingPanel.add(Box.createVerticalStrut(6));

        headingPanel.add(description);

        root.add(headingPanel, BorderLayout.NORTH);

        JPanel detailsPanel = UIComponents.createCardPanel();

        detailsPanel.setLayout(new GridBagLayout());

        detailsPanel.setMinimumSize(
                new Dimension(420, 250));

        addDetailRow(
                detailsPanel, 0,
                "Order ID", order.getOrderId());

        addDetailRow(
                detailsPanel, 1,
                "Order Status", "Pending");

        addDetailRow(
                detailsPanel, 2,
                "Delivery Date",
                order.getDeliveryDate().format(dateFormat));

        addDetailRow(
                detailsPanel, 3,
                "Delivery Time",
                order.getDeliveryTimeSlot().getDisplayName());

        addDetailRow(
                detailsPanel, 4,
                "Final Amount",
                "LKR " + moneyFormat.format(
                        order.getBillSummary().getFinalAmount()));

        addDetailRow(
                detailsPanel, 5,
                "Invoice", "Generated");

        root.add(detailsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new BorderLayout(0, 10));

        bottomPanel.setOpaque(false);

        JLabel message =
                UIComponents.createMutedLabel(
                        "Your order has been saved successfully.");

        message.setHorizontalAlignment(
                SwingConstants.CENTER);

        JButton continueButton =
                UIComponents.createPrimaryButton(
                        "Continue Shopping");

        continueButton.addActionListener(
                event -> dispose());

        bottomPanel.add(message, BorderLayout.NORTH);

        bottomPanel.add(
                continueButton, BorderLayout.SOUTH);

        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addDetailRow(
            JPanel panel,
            int row,
            String title,
            String value) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(6, 0, 6, 20);

        panel.add(
                UIComponents.createMutedLabel(title),
                constraints);

        JLabel valueLabel =
                UIComponents.createLabel(value);

        if ("Final Amount".equals(title)) {

            valueLabel.setForeground(GUITheme.PRIMARY);

            valueLabel.setFont(GUITheme.BUTTON_FONT);
        }

        constraints.gridx = 1;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(6, 0, 6, 0);

        panel.add(valueLabel, constraints);
    }
}
