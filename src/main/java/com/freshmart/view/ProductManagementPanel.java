package com.freshmart.view;

import com.freshmart.controller.ProductController;
import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;
import com.freshmart.model.StockStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class ProductManagementPanel extends JPanel {

    private final ProductController productController;

    private final List<Product> allProducts =
            new ArrayList<>();

    private final List<Product> displayedProducts =
            new ArrayList<>();

    private final DecimalFormat priceFormat =
            new DecimalFormat("#,##0.00");

    private JTextField searchField;
    private JComboBox<String> categoryComboBox;

    private JTable productTable;
    private DefaultTableModel tableModel;

    private JLabel productCountLabel;
    private JLabel statusLabel;

    private JButton addButton;
    private JButton viewButton;
    private JButton editButton;
    private JButton removeButton;
    private JButton refreshButton;
    private JButton clearButton;

    private boolean busy;

    public ProductManagementPanel(
            ProductController productController) {

        if (productController == null) {

            throw new IllegalArgumentException(
                    "Product controller is required.");
        }

        this.productController = productController;

        initializeComponents();
        updateActionButtons();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout(0, 16));

        setBackground(GUITheme.BACKGROUND);

        setBorder(new EmptyBorder(
                18, 20, 18, 20));

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setOpaque(false);

        JPanel headerPanel = createHeaderPanel();
        JPanel filterPanel = createFilterPanel();

        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(16));
        topPanel.add(filterPanel);

        add(topPanel, BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(15, 10));

        panel.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new BoxLayout(
                        headingPanel, BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createTitle(
                        "Product Management"));

        headingPanel.add(
                Box.createVerticalStrut(6));

        headingPanel.add(
                UIComponents.createMutedLabel(
                        "Add, update and manage grocery products."));

        statusLabel =
                UIComponents.createMutedLabel(
                        "Ready to load products.");

        headingPanel.add(
                Box.createVerticalStrut(5));

        headingPanel.add(statusLabel);

        addButton =
                UIComponents.createPrimaryButton(
                        "+ Add Product");

        addButton.addActionListener(
                event -> openAddProductDialog());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);

        panel.add(headingPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createFilterPanel() {

        JPanel panel =
                UIComponents.createCardPanel();

        panel.setLayout(new GridBagLayout());

        searchField =
                UIComponents.createTextField();

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search by product name or ID...");

        categoryComboBox =
                UIComponents.createComboBox(
                        new String[]{
                                "All Categories",
                                "Vegetables",
                                "Fruits",
                                "Dairy",
                                "Household Essentials"
                        });

        clearButton =
                UIComponents.createSecondaryButton("Clear");

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(0, 0, 0, 12);

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;

        panel.add(createFilterField(
                        "Search Products", searchField),
                constraints);

        constraints.gridx = 1;
        constraints.weightx = 0;

        panel.add(createFilterField(
                        "Category", categoryComboBox),
                constraints);

        constraints.gridx = 2;
        constraints.anchor =
                GridBagConstraints.SOUTH;

        panel.add(clearButton, constraints);

        constraints.gridx = 3;

        constraints.insets =
                new Insets(0, 0, 0, 0);

        panel.add(refreshButton, constraints);

        searchField.getDocument()
                .addDocumentListener(new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        applyFilters();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        applyFilters();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        applyFilters();
                    }
                });

        categoryComboBox.addActionListener(
                event -> applyFilters());

        clearButton.addActionListener(
                event -> clearFilters());

        refreshButton.addActionListener(
                event -> loadProducts());

        return panel;
    }

    private JPanel createFilterField(
            String title,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 6));

        panel.setOpaque(false);

        panel.add(UIComponents.createLabel(title),
                BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel =
                UIComponents.createCardPanel();

        panel.setLayout(
                new BorderLayout(0, 14));

        JPanel headerPanel = new JPanel(
                new BorderLayout());

        headerPanel.setOpaque(false);

        headerPanel.add(
                UIComponents.createHeading("All Products"),
                BorderLayout.WEST);

        productCountLabel =
                UIComponents.createMutedLabel(
                        "0 products found");

        headerPanel.add(
                productCountLabel,
                BorderLayout.EAST);

        tableModel =
                UIComponents.createTableModel(
                        new String[]{
                                "Product ID",
                                "Product Name",
                                "Category",
                                "Price (LKR)",
                                "Quantity",
                                "Stock Status"
                        });

        productTable =
                UIComponents.createTable(tableModel);

        productTable.setRowHeight(42);

        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        productTable.getColumnModel()
                .getColumn(0).setPreferredWidth(100);

        productTable.getColumnModel()
                .getColumn(1).setPreferredWidth(190);

        productTable.getColumnModel()
                .getColumn(2).setPreferredWidth(170);

        productTable.getColumnModel()
                .getColumn(3).setPreferredWidth(115);

        productTable.getColumnModel()
                .getColumn(4).setPreferredWidth(80);

        productTable.getColumnModel()
                .getColumn(5).setPreferredWidth(120);

        configureTableRenderers();

        productTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {

                        updateActionButtons();
                    }
                });

        productTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent event) {

                        if (event.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(event)
                                && productTable.rowAtPoint(
                                event.getPoint()) >= 0
                                && !busy) {

                            viewSelectedProduct();
                        }
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(productTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        scrollPane.setPreferredSize(
                new Dimension(650, 320));

        scrollPane.getViewport()
                .setBackground(GUITheme.WHITE);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(createActionPanel(), BorderLayout.SOUTH);

        return panel;
    }

    private void configureTableRenderers() {

        DefaultTableCellRenderer priceRenderer =
                new DefaultTableCellRenderer() {

                    @Override
                    protected void setValue(Object value) {

                        setText(value instanceof BigDecimal price
                                ? priceFormat.format(price)
                                : "");
                    }
                };

        priceRenderer.setHorizontalAlignment(
                SwingConstants.RIGHT);

        productTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(priceRenderer);

        DefaultTableCellRenderer quantityRenderer =
                new DefaultTableCellRenderer();

        quantityRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        productTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(quantityRenderer);

        productTable.getColumnModel()
                .getColumn(5)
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
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column);

                                setHorizontalAlignment(
                                        SwingConstants.CENTER);

                                setFont(GUITheme.BUTTON_FONT);

                                if (value instanceof StockStatus status) {

                                    switch (status) {

                                        case IN_STOCK -> {

                                            setText("In Stock");
                                            setForeground(GUITheme.SUCCESS);
                                        }

                                        case LOW_STOCK -> {

                                            setText("Low Stock");
                                            setForeground(
                                                    new Color(180, 83, 9));
                                        }

                                        case OUT_OF_STOCK -> {

                                            setText("Out of Stock");
                                            setForeground(GUITheme.DANGER);
                                        }
                                    }

                                } else {

                                    setText("");
                                    setForeground(GUITheme.TEXT);
                                }

                                return this;
                            }
                        });
    }

    private JPanel createActionPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        panel.setOpaque(false);

        viewButton =
                UIComponents.createSecondaryButton(
                        "View Details");

        editButton =
                UIComponents.createSecondaryButton(
                        "Edit Product");

        removeButton =
                UIComponents.createDangerButton(
                        "Remove Product");

        viewButton.addActionListener(
                event -> viewSelectedProduct());

        editButton.addActionListener(
                event -> editSelectedProduct());

        removeButton.addActionListener(
                event -> removeSelectedProduct());

        panel.add(viewButton);
        panel.add(editButton);
        panel.add(removeButton);

        return panel;
    }

    // Load current product data without blocking the GUI.
    public void loadProducts() {

        if (busy) {

            return;
        }

        setBusy(true);

        statusLabel.setText("Loading products...");

        statusLabel.setForeground(
                GUITheme.MUTED_TEXT);

        SwingWorker<List<Product>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<Product> doInBackground()
                            throws Exception {

                        return productController.getAllProducts();
                    }

                    @Override
                    protected void done() {

                        try {

                            List<Product> products = get();

                            allProducts.clear();
                            allProducts.addAll(products);

                            applyFilters();

                            statusLabel.setText(
                                    "Products loaded successfully.");

                            statusLabel.setForeground(
                                    GUITheme.SUCCESS);

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            clearProductData();

                            showOperationError(
                                    "Product loading was interrupted.");

                        } catch (ExecutionException exception) {

                            clearProductData();

                            handleOperationError(
                                    exception.getCause(),
                                    "load products");

                        } finally {

                            setBusy(false);
                        }
                    }
                };

        worker.execute();
    }

    // Apply name, ID and category filters together.
    private void applyFilters() {

        String keyword =
                searchField.getText()
                        .trim()
                        .toLowerCase(Locale.ROOT);

        ProductCategory selectedCategory =
                getSelectedCategory();

        displayedProducts.clear();

        tableModel.setRowCount(0);

        for (Product product : allProducts) {

            boolean matchesKeyword =
                    product.getProductName()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword)

                            || product.getProductId()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            boolean matchesCategory =
                    selectedCategory == null

                            || product.getCategory()
                            == selectedCategory;

            if (matchesKeyword && matchesCategory) {

                displayedProducts.add(product);

                tableModel.addRow(
                        new Object[]{
                                product.getProductId(),
                                product.getProductName(),
                                formatCategory(
                                        product.getCategory()),
                                product.getUnitPrice(),
                                product.getStockQuantity(),
                                product.getStockStatus()
                        });
            }
        }

        productCountLabel.setText(
                displayedProducts.size()
                        + (displayedProducts.size() == 1
                        ? " product found"
                        : " products found"));

        productTable.clearSelection();

        updateActionButtons();
    }

    private ProductCategory getSelectedCategory() {

        return switch (categoryComboBox.getSelectedIndex()) {

            case 1 -> ProductCategory.VEGETABLES;
            case 2 -> ProductCategory.FRUITS;
            case 3 -> ProductCategory.DAIRY;
            case 4 -> ProductCategory.HOUSEHOLD_ESSENTIALS;
            default -> null;
        };
    }

    private void clearFilters() {

        searchField.setText("");

        categoryComboBox.setSelectedIndex(0);

        applyFilters();
    }

    private Product getSelectedProduct() {

        int selectedRow =
                productTable.getSelectedRow();

        if (selectedRow < 0) {

            return null;
        }

        int modelRow =
                productTable.convertRowIndexToModel(
                        selectedRow);

        if (modelRow < 0
                || modelRow >= displayedProducts.size()) {

            return null;
        }

        return displayedProducts.get(modelRow);
    }

    public void openAddProductDialog() {

        if (busy) {

            return;
        }

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        ProductFormDialog dialog =
                new ProductFormDialog(
                        owner,
                        productController,
                        null);

        dialog.setVisible(true);

        if (dialog.isSaved()) {

            clearFilters();
            loadProducts();
        }
    }

    private void viewSelectedProduct() {

        openSelectedProduct(false);
    }

    private void editSelectedProduct() {

        openSelectedProduct(true);
    }

    // Retrieve the latest product before opening its dialog.
    private void openSelectedProduct(boolean editMode) {

        if (busy) {

            return;
        }

        Product selectedProduct =
                getSelectedProduct();

        if (selectedProduct == null) {

            UIComponents.showWarning(
                    this,
                    "Please select a product.");

            return;
        }

        setBusy(true);

        SwingWorker<Product, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Product doInBackground()
                            throws Exception {

                        return productController.findProductById(
                                selectedProduct.getProductId());
                    }

                    @Override
                    protected void done() {

                        Product latestProduct;

                        try {

                            latestProduct = get();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            showOperationError(
                                    "The operation was interrupted.");

                            return;

                        } catch (ExecutionException exception) {

                            handleOperationError(
                                    exception.getCause(),
                                    "retrieve product details");

                            return;

                        } finally {

                            setBusy(false);
                        }

                        if (latestProduct == null) {

                            UIComponents.showWarning(
                                    ProductManagementPanel.this,
                                    "This product is no longer available.");

                            loadProducts();

                            return;
                        }

                        Window owner =
                                SwingUtilities.getWindowAncestor(
                                        ProductManagementPanel.this);

                        if (editMode) {

                            ProductFormDialog dialog =
                                    new ProductFormDialog(
                                            owner,
                                            productController,
                                            latestProduct);

                            dialog.setVisible(true);

                        } else {

                            ProductDetailsDialog dialog =
                                    new ProductDetailsDialog(
                                            owner,
                                            latestProduct);

                            dialog.setVisible(true);
                        }

                        loadProducts();
                    }
                };

        worker.execute();
    }

    private void removeSelectedProduct() {

        if (busy) {

            return;
        }

        Product selectedProduct =
                getSelectedProduct();

        if (selectedProduct == null) {

            UIComponents.showWarning(
                    this,
                    "Please select a product to remove.");

            return;
        }

        boolean confirmed =
                UIComponents.confirm(
                        this,
                        "Are you sure you want to remove "
                                + selectedProduct.getProductName()
                                + " ("
                                + selectedProduct.getProductId()
                                + ")?\n\n"
                                + "Previous order records will be retained.",
                        "Confirm Product Removal");

        if (!confirmed) {

            return;
        }

        setBusy(true);

        statusLabel.setText("Removing product...");

        statusLabel.setForeground(
                GUITheme.MUTED_TEXT);

        SwingWorker<Void, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Void doInBackground()
                            throws Exception {

                        productController.removeProduct(
                                selectedProduct.getProductId());

                        return null;
                    }

                    @Override
                    protected void done() {

                        boolean removed = false;

                        try {

                            get();

                            removed = true;

                            UIComponents.showSuccess(
                                    ProductManagementPanel.this,
                                    "Product removed successfully.");

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            showOperationError(
                                    "The operation was interrupted.");

                        } catch (ExecutionException exception) {

                            handleOperationError(
                                    exception.getCause(),
                                    "remove the product");

                        } finally {

                            setBusy(false);
                        }

                        if (removed) {

                            loadProducts();
                        }
                    }
                };

        worker.execute();
    }

    private void clearProductData() {

        allProducts.clear();

        applyFilters();
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        addButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        searchField.setEnabled(!busy);
        categoryComboBox.setEnabled(!busy);
        productTable.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        updateActionButtons();
    }

    private void updateActionButtons() {

        boolean selected =
                productTable.getSelectedRow() >= 0;

        viewButton.setEnabled(!busy && selected);
        editButton.setEnabled(!busy && selected);
        removeButton.setEnabled(!busy && selected);
    }

    private void handleOperationError(
            Throwable cause,
            String operation) {

        if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            showOperationError(cause.getMessage());

        } else if (cause instanceof SQLException) {

            showOperationError(
                    "Unable to " + operation
                            + ". Please check the database connection.");

        } else {

            showOperationError(
                    "An unexpected error occurred.");
        }
    }

    private void showOperationError(String message) {

        statusLabel.setText(message);

        statusLabel.setForeground(GUITheme.DANGER);

        UIComponents.showError(this, message);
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
