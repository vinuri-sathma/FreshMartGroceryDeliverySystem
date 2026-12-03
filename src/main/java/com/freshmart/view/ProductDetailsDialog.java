package com.freshmart.view;

import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.DecimalFormat;

public class ProductDetailsDialog extends JDialog {

    private final Product product;

    private final DecimalFormat priceFormat =
            new DecimalFormat("#,##0.00");

    public ProductDetailsDialog(
            Window owner,
            Product product) {

        super(owner, "Product Details",
                ModalityType.APPLICATION_MODAL);

        if (product == null) {

            throw new IllegalArgumentException(
                    "Product details are required.");
        }

        this.product = product;

        initializeComponents();

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initializeComponents() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 20));

        mainPanel.setBackground(GUITheme.WHITE);

        mainPanel.setBorder(
                new EmptyBorder(24, 28, 24, 28));

        mainPanel.add(createHeaderPanel(),
                BorderLayout.NORTH);

        mainPanel.add(createDetailsPanel(),
                BorderLayout.CENTER);

        mainPanel.add(createButtonPanel(),
                BorderLayout.SOUTH);

        setContentPane(mainPanel);

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        panel.add(UIComponents.createTitle(
                "Product Details"));

        panel.add(Box.createVerticalStrut(8));

        panel.add(UIComponents.createMutedLabel(
                "View information about the selected product."));

        return panel;
    }

    private JPanel createDetailsPanel() {

        JPanel panel = new JPanel(
                new GridBagLayout());

        panel.setOpaque(false);

        addDetailRow(panel, "Product ID",
                product.getProductId(), 0);

        addDetailRow(panel, "Product Name",
                product.getProductName(), 1);

        addDetailRow(panel, "Category",
                formatCategory(product.getCategory()), 2);

        addDetailRow(panel, "Unit Price",
                "LKR " + priceFormat.format(
                        product.getUnitPrice()), 3);

        addDetailRow(panel, "Stock Quantity",
                String.valueOf(
                        product.getStockQuantity()), 4);

        addDetailRow(panel, "Stock Status",
                createStockStatusLabel(), 5);

        return panel;
    }

    private void addDetailRow(
            JPanel panel,
            String title,
            String value,
            int row) {

        JTextField valueField =
                UIComponents.createTextField();

        valueField.setText(value);
        valueField.setEditable(false);
        valueField.setBackground(GUITheme.BACKGROUND);
        valueField.setToolTipText(value);
        valueField.setCaretPosition(0);

        addDetailRow(panel, title, valueField, row);
    }

    private void addDetailRow(
            JPanel panel,
            String title,
            JComponent valueComponent,
            int row) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(5, 0, 5, 0);

        panel.add(
                UIComponents.createMutedLabel(title),
                constraints);

        constraints.gridy = row * 2 + 1;

        constraints.insets =
                new Insets(0, 0, 10, 0);

        valueComponent.setPreferredSize(
                new Dimension(380, 40));

        panel.add(valueComponent, constraints);
    }

    // Display the calculated stock status.
    private JLabel createStockStatusLabel() {

        JLabel label = UIComponents.createLabel("");

        label.setOpaque(true);

        label.setFont(GUITheme.BUTTON_FONT);

        label.setBorder(
                new EmptyBorder(10, 12, 10, 12));

        switch (product.getStockStatus()) {

            case IN_STOCK -> {

                label.setText("In Stock");

                label.setForeground(GUITheme.SUCCESS);

                label.setBackground(
                        GUITheme.PRIMARY_LIGHT);
            }

            case LOW_STOCK -> {

                label.setText("Low Stock");

                label.setForeground(
                        new Color(180, 83, 9));

                label.setBackground(
                        new Color(254, 243, 199));
            }

            case OUT_OF_STOCK -> {

                label.setText("Out of Stock");

                label.setForeground(GUITheme.DANGER);

                label.setBackground(
                        new Color(254, 226, 226));
            }
        }

        return label;
    }

    private JPanel createButtonPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        panel.setOpaque(false);

        JButton closeButton =
                UIComponents.createPrimaryButton("Close");

        closeButton.addActionListener(
                event -> dispose());

        panel.add(closeButton);

        getRootPane().setDefaultButton(closeButton);

        return panel;
    }

    private String formatCategory(
            ProductCategory category) {

        return switch (category) {

            case VEGETABLES -> "Vegetables";
            case FRUITS -> "Fruits";
            case DAIRY -> "Dairy";
            case HOUSEHOLD_ESSENTIALS -> "Household Essentials";
        };
    }
}
