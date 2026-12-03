package com.freshmart.view;

import com.freshmart.controller.ProductController;
import com.freshmart.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

public class StockUpdateDialog extends JDialog {

    private final ProductController productController;
    private final Product product;

    private JTextField quantityField;
    private JLabel statusLabel;
    private JButton updateButton;
    private JButton cancelButton;

    private boolean saved;
    private boolean saving;

    public StockUpdateDialog(
            Window owner,
            ProductController productController,
            Product product) {

        super(owner, "Update Stock",
                ModalityType.APPLICATION_MODAL);

        this.productController = productController;
        this.product = product;

        initializeComponents();
        updateStockPreview();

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

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 20));

        mainPanel.setBackground(GUITheme.WHITE);

        mainPanel.setBorder(
                new EmptyBorder(24, 28, 24, 28));

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
                new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        headerPanel.setOpaque(false);

        headerPanel.add(
                UIComponents.createTitle("Update Stock"));

        headerPanel.add(Box.createVerticalStrut(6));

        headerPanel.add(
                UIComponents.createMutedLabel(
                        "Update the available product quantity."));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setOpaque(false);

        addField(formPanel, "Product ID",
                createReadOnlyField(product.getProductId()), 0);

        addField(formPanel, "Product Name",
                createReadOnlyField(product.getProductName()), 1);

        addField(formPanel, "Current Quantity",
                createReadOnlyField(
                        String.valueOf(product.getStockQuantity())), 2);

        quantityField = UIComponents.createTextField();

        quantityField.setText(
                String.valueOf(product.getStockQuantity()));

        addField(formPanel, "New Stock Quantity",
                quantityField, 3);

        statusLabel = UIComponents.createLabel("");

        statusLabel.setOpaque(true);
        statusLabel.setFont(GUITheme.BUTTON_FONT);

        statusLabel.setBorder(
                new EmptyBorder(8, 12, 8, 12));

        addField(formPanel, "New Stock Status",
                statusLabel, 4);

        quantityField.getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        updateStockPreview();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        updateStockPreview();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        updateStockPreview();
                    }
                });

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        updateButton =
                UIComponents.createPrimaryButton("Update Stock");

        cancelButton.addActionListener(
                event -> closeDialog());

        updateButton.addActionListener(
                event -> saveStock());

        buttonPanel.add(cancelButton);
        buttonPanel.add(updateButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        getRootPane().setDefaultButton(updateButton);

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JTextField createReadOnlyField(String value) {

        JTextField field = UIComponents.createTextField();

        field.setText(value);
        field.setEditable(false);
        field.setBackground(GUITheme.BACKGROUND);
        field.setCaretPosition(0);

        return field;
    }

    private void addField(
            JPanel panel,
            String title,
            JComponent component,
            int row) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row * 2;
        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets = new Insets(4, 0, 5, 0);

        panel.add(
                UIComponents.createMutedLabel(title),
                constraints);

        constraints.gridy = row * 2 + 1;

        constraints.insets = new Insets(0, 0, 10, 0);

        component.setPreferredSize(
                new Dimension(350, 40));

        panel.add(component, constraints);
    }

    private int readQuantity() {

        String value = quantityField.getText().trim();

        if (!value.matches("[0-9]+")) {

            throw new IllegalArgumentException(
                    "Enter a valid non-negative whole number.");
        }

        try {

            return Integer.parseInt(value);

        } catch (NumberFormatException exception) {

            throw new IllegalArgumentException(
                    "Stock quantity is too large.");
        }
    }

    // Preview the stock status before saving.
    private void updateStockPreview() {

        try {

            int quantity = readQuantity();

            if (quantity == 0) {

                statusLabel.setText("Out of Stock");
                statusLabel.setForeground(GUITheme.DANGER);
                statusLabel.setBackground(
                        new Color(254, 226, 226));

            } else if (quantity <= 5) {

                statusLabel.setText("Low Stock");
                statusLabel.setForeground(
                        new Color(180, 83, 9));

                statusLabel.setBackground(
                        new Color(254, 243, 199));

            } else {

                statusLabel.setText("In Stock");
                statusLabel.setForeground(GUITheme.SUCCESS);
                statusLabel.setBackground(GUITheme.PRIMARY_LIGHT);
            }

        } catch (IllegalArgumentException exception) {

            statusLabel.setText("Invalid Quantity");
            statusLabel.setForeground(GUITheme.DANGER);
            statusLabel.setBackground(GUITheme.BACKGROUND);
        }
    }

    private void saveStock() {

        if (saving) {
            return;
        }

        int quantity;

        try {

            quantity = readQuantity();

        } catch (IllegalArgumentException exception) {

            UIComponents.showWarning(
                    this, exception.getMessage());

            quantityField.requestFocusInWindow();

            return;
        }

        if (quantity == product.getStockQuantity()) {

            UIComponents.showWarning(
                    this, "Please enter a different stock quantity.");

            return;
        }

        setSaving(true);

        SwingWorker<Product, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Product doInBackground()
                            throws Exception {

                        Product latestProduct =
                                productController.findProductById(
                                        product.getProductId());

                        if (latestProduct == null) {

                            throw new IllegalStateException(
                                    "This product is no longer available.");
                        }

                        if (latestProduct.getStockQuantity()
                                != product.getStockQuantity()) {

                            throw new IllegalStateException(
                                    "Stock has changed. Close this dialog "
                                            + "and refresh the inventory.");
                        }

                        return productController.updateStock(
                                product.getProductId(), quantity);
                    }

                    @Override
                    protected void done() {

                        try {

                            get();

                            saved = true;

                            UIComponents.showSuccess(
                                    StockUpdateDialog.this,
                                    "Stock updated successfully.");

                            dispose();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    StockUpdateDialog.this,
                                    "Stock update was interrupted.");

                        } catch (ExecutionException exception) {

                            Throwable cause = exception.getCause();

                            String message;

                            if (cause instanceof IllegalArgumentException
                                    || cause instanceof IllegalStateException) {

                                message = cause.getMessage();

                            } else if (cause instanceof SQLException) {

                                message = "Unable to update stock. "
                                        + "Please check the database connection.";

                            } else {

                                message = "An unexpected error occurred.";
                            }

                            UIComponents.showError(
                                    StockUpdateDialog.this, message);

                        } finally {

                            setSaving(false);
                        }
                    }
                };

        worker.execute();
    }

    private void setSaving(boolean saving) {

        this.saving = saving;

        quantityField.setEnabled(!saving);
        updateButton.setEnabled(!saving);
        cancelButton.setEnabled(!saving);

        setCursor(Cursor.getPredefinedCursor(
                saving
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));
    }

    private void closeDialog() {

        if (!saving) {
            dispose();
        }
    }

    public boolean isSaved() {

        return saved;
    }
}
