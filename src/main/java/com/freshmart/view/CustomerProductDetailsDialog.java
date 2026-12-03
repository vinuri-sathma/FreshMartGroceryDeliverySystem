package com.freshmart.view;

import com.freshmart.controller.ShoppingCartController;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.concurrent.ExecutionException;

public class CustomerProductDetailsDialog extends JDialog {

    private final Product product;
    private final ShoppingCartController cartController;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private JSpinner quantitySpinner;
    private JLabel subtotalLabel;
    private JButton addButton;
    private JButton closeButton;

    private boolean busy;
    private boolean added;

    public CustomerProductDetailsDialog(
            Window owner,
            Product product,
            ShoppingCartController cartController) {

        super(owner, "Product Details",
                ModalityType.APPLICATION_MODAL);

        this.product = product;
        this.cartController = cartController;

        initializeComponents();

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initializeComponents() {

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent event) {

                closeDialog();
            }
        });

        JPanel panel = new JPanel(new BorderLayout(0, 18));

        panel.setBackground(GUITheme.WHITE);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel();

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS));

        header.setOpaque(false);

        header.add(UIComponents.createTitle(
                product.getProductName()));

        header.add(Box.createVerticalStrut(6));

        header.add(UIComponents.createMutedLabel(
                "Product ID: " + product.getProductId()));

        panel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS));

        content.setOpaque(false);

        addInformation(content, "Category",
                formatCategory());

        addInformation(content, "Unit Price",
                formatMoney(product.getUnitPrice()));

        addInformation(content, "Available Quantity",
                String.valueOf(product.getStockQuantity()));

        addInformation(content, "Stock Status",
                formatStatus());

        int existingQuantity = cartController.getCartItems()
                .stream()
                .filter(item -> item.getProduct().getProductId()
                        .equals(product.getProductId()))
                .mapToInt(item -> item.getQuantity())
                .findFirst()
                .orElse(0);

        int remainingQuantity = Math.max(
                0, product.getStockQuantity() - existingQuantity);

        boolean available =
                product.getStockStatus() == StockStatus.IN_STOCK
                        && remainingQuantity > 0;

        addInformation(content, "Quantity Already in Cart",
                String.valueOf(existingQuantity));

        JLabel quantityLabel =
                UIComponents.createLabel("Select Quantity");

        quantityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(quantityLabel);
        content.add(Box.createVerticalStrut(6));

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(
                        available ? 1 : 0,
                        available ? 1 : 0,
                        available ? remainingQuantity : 0,
                        1));

        quantitySpinner.setPreferredSize(
                new Dimension(350, 40));

        quantitySpinner.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));

        quantitySpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        quantitySpinner.setEnabled(available);
        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor) quantitySpinner.getEditor();

        editor.getTextField().setFocusLostBehavior(
                JFormattedTextField.PERSIST);

        content.add(quantitySpinner);
        content.add(Box.createVerticalStrut(14));

        JPanel totalPanel = new JPanel(
                new BorderLayout(10, 0));

        totalPanel.setBackground(GUITheme.PRIMARY_LIGHT);
        totalPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        totalPanel.add(
                UIComponents.createLabel("Subtotal"),
                BorderLayout.WEST);

        subtotalLabel = UIComponents.createHeading("");

        subtotalLabel.setForeground(GUITheme.PRIMARY_DARK);

        totalPanel.add(subtotalLabel, BorderLayout.EAST);

        totalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(totalPanel);

        quantitySpinner.addChangeListener(
                event -> updateSubtotal());

        updateSubtotal();

        if (!available) {

            content.add(Box.createVerticalStrut(10));

            JLabel notice = UIComponents.createMutedLabel(
                    remainingQuantity == 0
                            && product.getStockStatus()
                            == StockStatus.IN_STOCK
                            ? "All available units are already in your cart."
                            : "This product is currently unavailable.");

            notice.setForeground(GUITheme.DANGER);
            notice.setAlignmentX(Component.LEFT_ALIGNMENT);

            content.add(notice);
        }

        panel.add(content, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttons.setOpaque(false);

        closeButton =
                UIComponents.createSecondaryButton("Close");

        addButton =
                UIComponents.createPrimaryButton("Add to Cart");

        addButton.setEnabled(available);

        closeButton.addActionListener(
                event -> closeDialog());

        addButton.addActionListener(
                event -> addToCart());

        buttons.add(closeButton);
        buttons.add(addButton);

        panel.add(buttons, BorderLayout.SOUTH);

        setContentPane(panel);

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void addInformation(
            JPanel panel,
            String label,
            String value) {

        JPanel row = new JPanel(
                new BorderLayout(15, 0));

        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(
                UIComponents.createMutedLabel(label),
                BorderLayout.WEST);

        row.add(
                UIComponents.createLabel(value),
                BorderLayout.EAST);

        panel.add(row);
        panel.add(Box.createVerticalStrut(14));
    }

    // Calculate the subtotal for the selected quantity.
    private void updateSubtotal() {

        int quantity = (Integer) quantitySpinner.getValue();

        BigDecimal subtotal = product.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));

        subtotalLabel.setText(formatMoney(subtotal));
    }

    private void addToCart() {

        if (busy) {
            return;
        }


        int quantity;

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor) quantitySpinner.getEditor();

        String quantityText =
                editor.getTextField().getText().trim();

        SpinnerNumberModel model =
                (SpinnerNumberModel) quantitySpinner.getModel();

        int maximumQuantity =
                ((Number) model.getMaximum()).intValue();

        try {

            if (!quantityText.matches("[0-9]+")) {
                throw new NumberFormatException();
            }

            quantity = Integer.parseInt(quantityText);

        } catch (NumberFormatException exception) {

            UIComponents.showWarning(
                    this, "Please enter a valid whole number.");

            editor.getTextField().requestFocusInWindow();

            return;
        }

        if (quantity < 1 || quantity > maximumQuantity) {

            UIComponents.showWarning(
                    this,
                    "Please enter a quantity between 1 and "
                            + maximumQuantity + ".");

            editor.getTextField().requestFocusInWindow();

            return;
        }

        quantitySpinner.setValue(quantity);


        busy = true;

        addButton.setEnabled(false);
        closeButton.setEnabled(false);
        quantitySpinner.setEnabled(false);

        SwingWorker<Void, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Void doInBackground()
                            throws Exception {

                        cartController.addProduct(
                                product.getProductId(),
                                quantity);

                        return null;
                    }

                    @Override
                    protected void done() {

                        try {

                            get();

                            added = true;

                            UIComponents.showSuccess(
                                    CustomerProductDetailsDialog.this,
                                    "Product added to your cart.");

                            dispose();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    CustomerProductDetailsDialog.this,
                                    "The operation was interrupted.");

                        } catch (ExecutionException exception) {

                            Throwable cause = exception.getCause();

                            String message =
                                    cause instanceof IllegalArgumentException
                                            || cause instanceof IllegalStateException
                                            ? cause.getMessage()
                                            : "Unable to add the product. "
                                            + "Please refresh and try again.";

                            UIComponents.showError(
                                    CustomerProductDetailsDialog.this,
                                    message);

                        } finally {

                            busy = false;

                            addButton.setEnabled(true);
                            closeButton.setEnabled(true);
                            quantitySpinner.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void closeDialog() {

        if (!busy) {
            dispose();
        }
    }

    private String formatMoney(BigDecimal amount) {

        return "LKR " + moneyFormat.format(amount);
    }

    private String formatCategory() {

        return switch (product.getCategory()) {

            case VEGETABLES -> "Vegetables";
            case FRUITS -> "Fruits";
            case DAIRY -> "Dairy";
            case HOUSEHOLD_ESSENTIALS -> "Household Essentials";
        };
    }

    private String formatStatus() {

        return switch (product.getStockStatus()) {

            case IN_STOCK -> "In Stock";
            case LOW_STOCK -> "Low Stock";
            case OUT_OF_STOCK -> "Out of Stock";
        };
    }

    public boolean isAdded() {

        return added;
    }
}
