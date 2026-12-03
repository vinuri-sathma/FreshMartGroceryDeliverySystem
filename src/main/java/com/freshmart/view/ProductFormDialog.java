package com.freshmart.view;

import com.freshmart.controller.ProductController;
import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;
import com.freshmart.model.StockStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;

public class ProductFormDialog extends JDialog {

    private final ProductController productController;
    private final Product existingProduct;

    private JTextField productIdField;
    private JTextField productNameField;
    private JComboBox<ProductCategory> categoryComboBox;
    private JTextField unitPriceField;
    private JTextField stockQuantityField;
    private JLabel stockStatusLabel;

    private JButton saveButton;
    private JButton cancelButton;

    private boolean saved;
    private boolean saving;

    public ProductFormDialog(
            Window owner,
            ProductController productController,
            Product existingProduct) {

        super(owner, existingProduct == null
                        ? "Add Product"
                        : "Edit Product",
                ModalityType.APPLICATION_MODAL);

        this.productController = productController;
        this.existingProduct = existingProduct;

        initializeComponents();
        populateProductDetails();
        updateStockStatus();

        pack();
        setMinimumSize(getSize());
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

        mainPanel.add(createHeaderPanel(),
                BorderLayout.NORTH);

        mainPanel.add(createFormPanel(),
                BorderLayout.CENTER);

        mainPanel.add(createButtonPanel(),
                BorderLayout.SOUTH);

        setContentPane(mainPanel);

        getRootPane().setDefaultButton(saveButton);

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        JLabel titleLabel = UIComponents.createTitle(
                existingProduct == null
                        ? "Add New Product"
                        : "Edit Product");

        JLabel descriptionLabel =
                UIComponents.createMutedLabel(
                        existingProduct == null
                                ? "Enter the new grocery product details."
                                : "Update the selected product details.");

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(descriptionLabel);

        return panel;
    }

    private JPanel createFormPanel() {

        JPanel panel = new JPanel(
                new GridBagLayout());

        panel.setOpaque(false);

        productIdField = UIComponents.createTextField();
        productIdField.setEditable(false);
        productIdField.setBackground(GUITheme.BACKGROUND);

        productNameField =
                UIComponents.createTextField();

        categoryComboBox =
                UIComponents.createComboBox(
                        ProductCategory.values());

        categoryComboBox.setSelectedIndex(-1);

        categoryComboBox.setRenderer(
                new DefaultListCellRenderer() {

                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean isSelected,
                            boolean cellHasFocus) {

                        super.getListCellRendererComponent(
                                list,
                                value,
                                index,
                                isSelected,
                                cellHasFocus);

                        if (value instanceof ProductCategory category) {

                            setText(formatCategory(category));

                        } else {

                            setText("Select category");
                        }

                        return this;
                    }
                });

        unitPriceField =
                UIComponents.createTextField();

        stockQuantityField =
                UIComponents.createTextField();

        stockStatusLabel =
                UIComponents.createLabel("Not available");

        stockStatusLabel.setOpaque(true);
        stockStatusLabel.setBackground(GUITheme.BACKGROUND);
        stockStatusLabel.setBorder(
                new EmptyBorder(10, 12, 10, 12));

        stockStatusLabel.setPreferredSize(
                new Dimension(350, 40));

        addFormField(panel, "Product ID",
                productIdField, 0);

        addFormField(panel, "Product Name *",
                productNameField, 1);

        addFormField(panel, "Category *",
                categoryComboBox, 2);

        addFormField(panel, "Unit Price (LKR) *",
                unitPriceField, 3);

        addFormField(panel, "Stock Quantity *",
                stockQuantityField, 4);

        addFormField(panel, "Stock Status",
                stockStatusLabel, 5);

        stockQuantityField.getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        updateStockStatus();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        updateStockStatus();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        updateStockStatus();
                    }
                });

        return panel;
    }

    private void addFormField(
            JPanel panel,
            String label,
            JComponent component,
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
                UIComponents.createLabel(label),
                constraints);

        constraints.gridy = row * 2 + 1;

        constraints.insets =
                new Insets(0, 0, 10, 0);

        component.setPreferredSize(
                new Dimension(350, 40));

        panel.add(component, constraints);
    }

    private JPanel createButtonPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        panel.setOpaque(false);

        cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        saveButton =
                UIComponents.createPrimaryButton(
                        existingProduct == null
                                ? "Save Product"
                                : "Update Product");

        cancelButton.addActionListener(
                event -> closeDialog());

        saveButton.addActionListener(
                event -> saveProduct());

        panel.add(cancelButton);
        panel.add(saveButton);

        return panel;
    }

    private void populateProductDetails() {

        if (existingProduct == null) {

            productIdField.setText(
                    "Automatically generated");

            stockQuantityField.setText("0");

            return;
        }

        productIdField.setText(
                existingProduct.getProductId());

        productNameField.setText(
                existingProduct.getProductName());

        categoryComboBox.setSelectedItem(
                existingProduct.getCategory());

        unitPriceField.setText(
                existingProduct.getUnitPrice()
                        .toPlainString());

        stockQuantityField.setText(
                String.valueOf(
                        existingProduct.getStockQuantity()));
    }

    // Display stock status when the quantity changes.
    private void updateStockStatus() {

        String quantityText =
                stockQuantityField.getText().trim();

        try {

            int quantity =
                    Integer.parseInt(quantityText);

            if (quantity < 0) {

                throw new NumberFormatException();
            }

            StockStatus status;

            if (quantity == 0) {

                status = StockStatus.OUT_OF_STOCK;

            } else if (quantity <= 5) {

                status = StockStatus.LOW_STOCK;

            } else {

                status = StockStatus.IN_STOCK;
            }

            switch (status) {

                case IN_STOCK -> {

                    stockStatusLabel.setText("In Stock");

                    stockStatusLabel.setForeground(
                            GUITheme.SUCCESS);

                    stockStatusLabel.setBackground(
                            GUITheme.PRIMARY_LIGHT);
                }

                case LOW_STOCK -> {

                    stockStatusLabel.setText("Low Stock");

                    stockStatusLabel.setForeground(
                            new Color(180, 83, 9));

                    stockStatusLabel.setBackground(
                            new Color(254, 243, 199));
                }

                case OUT_OF_STOCK -> {

                    stockStatusLabel.setText("Out of Stock");

                    stockStatusLabel.setForeground(
                            GUITheme.DANGER);

                    stockStatusLabel.setBackground(
                            new Color(254, 226, 226));
                }
            }

        } catch (NumberFormatException exception) {

            stockStatusLabel.setText(
                    "Enter a valid stock quantity");

            stockStatusLabel.setForeground(
                    GUITheme.MUTED_TEXT);

            stockStatusLabel.setBackground(
                    GUITheme.BACKGROUND);
        }
    }

    private void saveProduct() {

        if (saving) {

            return;
        }

        String productName =
                productNameField.getText().trim();

        ProductCategory category =
                (ProductCategory)
                        categoryComboBox.getSelectedItem();

        String priceText =
                unitPriceField.getText().trim();

        String quantityText =
                stockQuantityField.getText().trim();

        if (productName.length() < 2
                || productName.length() > 100) {

            UIComponents.showWarning(this,
                    "Product name must contain 2 to 100 characters.");

            productNameField.requestFocusInWindow();

            return;
        }

        if (category == null) {

            UIComponents.showWarning(this,
                    "Please select a product category.");

            categoryComboBox.requestFocusInWindow();

            return;
        }

        BigDecimal unitPrice;

        try {

            if (!priceText.matches(
                    "[0-9]+(\\.[0-9]{1,2})?")) {

                throw new NumberFormatException();
            }

            unitPrice = new BigDecimal(priceText);

            if (unitPrice.signum() <= 0
                    || unitPrice.compareTo(
                    new BigDecimal("9999999999.99")) > 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException exception) {

            UIComponents.showWarning(this,
                    "Enter a valid positive unit price "
                            + "with up to two decimal places.");

            unitPriceField.requestFocusInWindow();

            return;
        }

        int stockQuantity;

        try {

            if (!quantityText.matches("[0-9]+")) {

                throw new NumberFormatException();
            }

            stockQuantity =
                    Integer.parseInt(quantityText);

        } catch (NumberFormatException exception) {

            UIComponents.showWarning(this,
                    "Enter a valid non-negative whole number "
                            + "for stock quantity.");

            stockQuantityField.requestFocusInWindow();

            return;
        }

        setSavingState(true);

        // Perform database operations outside the Swing event thread.
        SwingWorker<Product, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Product doInBackground()
                            throws Exception {

                        if (existingProduct == null) {

                            return productController.addProduct(
                                    productName,
                                    category,
                                    unitPrice,
                                    stockQuantity);
                        }

                        Product latestProduct =
                                productController.findProductById(
                                        existingProduct.getProductId());

                        if (latestProduct == null) {

                            throw new IllegalStateException(
                                    "This product is no longer available.");
                        }

                        if (hasProductChanged(latestProduct)) {

                            throw new IllegalStateException(
                                    "Product details have changed. "
                                            + "Close this dialog, refresh "
                                            + "the product list and try again.");
                        }

                        return productController.updateProduct(
                                existingProduct.getProductId(),
                                productName,
                                category,
                                unitPrice,
                                stockQuantity);
                    }

                    @Override
                    protected void done() {

                        try {

                            get();

                            saved = true;

                            UIComponents.showSuccess(
                                    ProductFormDialog.this,
                                    existingProduct == null
                                            ? "Product added successfully."
                                            : "Product updated successfully.");

                            dispose();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    ProductFormDialog.this,
                                    "The operation was interrupted.");

                        } catch (ExecutionException exception) {

                            handleSaveError(
                                    exception.getCause());

                        } finally {

                            setSavingState(false);
                        }
                    }
                };

        worker.execute();
    }

    private boolean hasProductChanged(Product latestProduct) {

        return !existingProduct.getProductName().equals(
                latestProduct.getProductName())

                || existingProduct.getCategory()
                != latestProduct.getCategory()

                || existingProduct.getUnitPrice().compareTo(
                latestProduct.getUnitPrice()) != 0

                || existingProduct.getStockQuantity()
                != latestProduct.getStockQuantity();
    }

    private void handleSaveError(Throwable cause) {

        if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            UIComponents.showWarning(
                    this, cause.getMessage());

        } else if (cause instanceof SQLException) {

            UIComponents.showError(this,
                    "Unable to save the product. "
                            + "Please check the database connection.");

        } else {

            UIComponents.showError(this,
                    "An unexpected error occurred "
                            + "while saving the product.");
        }
    }

    private void setSavingState(boolean saving) {

        this.saving = saving;

        saveButton.setEnabled(!saving);
        cancelButton.setEnabled(!saving);

        productNameField.setEnabled(!saving);
        categoryComboBox.setEnabled(!saving);
        unitPriceField.setEnabled(!saving);
        stockQuantityField.setEnabled(!saving);

        saveButton.setText(
                saving
                        ? "Saving..."
                        : existingProduct == null
                        ? "Save Product"
                        : "Update Product");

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

    private String formatCategory(ProductCategory category) {

        return switch (category) {

            case VEGETABLES -> "Vegetables";
            case FRUITS -> "Fruits";
            case DAIRY -> "Dairy";
            case HOUSEHOLD_ESSENTIALS -> "Household Essentials";
        };
    }

    public boolean isSaved() {

        return saved;
    }
}
