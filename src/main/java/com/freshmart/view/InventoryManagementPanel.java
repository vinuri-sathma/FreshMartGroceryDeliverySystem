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
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class InventoryManagementPanel extends JPanel {

    private final ProductController productController;

    private final List<Product> allProducts =
            new ArrayList<>();

    private final List<Product> displayedProducts =
            new ArrayList<>();

    private JLabel totalValue;
    private JLabel inStockValue;
    private JLabel lowStockValue;
    private JLabel outOfStockValue;

    private JLabel statusLabel;
    private JLabel countLabel;

    private JTextField searchField;

    private JComboBox<String> categoryComboBox;
    private JComboBox<String> statusComboBox;

    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    private JButton refreshButton;
    private JButton clearButton;
    private JButton updateButton;
    private JButton viewButton;

    private boolean busy;

    public InventoryManagementPanel(
            ProductController productController) {

        this.productController = productController;

        initializeComponents();
        updateActionButtons();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout(0, 14));

        setBackground(GUITheme.BACKGROUND);

        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setOpaque(false);

        JPanel headerPanel = createHeaderPanel();
        JPanel statisticsPanel = createStatisticsPanel();
        JPanel filterPanel = createFilterPanel();

        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statisticsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(statisticsPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(filterPanel);

        add(topPanel, BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JPanel headingPanel = new JPanel();

        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createTitle("Inventory Overview"));

        headingPanel.add(Box.createVerticalStrut(5));

        headingPanel.add(
                UIComponents.createMutedLabel(
                        "Monitor product availability and stock quantities."));

        statusLabel = UIComponents.createMutedLabel(
                "Ready to load inventory.");

        headingPanel.add(Box.createVerticalStrut(4));
        headingPanel.add(statusLabel);

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                event -> loadInventory());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);

        panel.add(headingPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 4, 12, 0));

        panel.setOpaque(false);

        totalValue = createStatisticValue(GUITheme.PRIMARY);
        inStockValue = createStatisticValue(GUITheme.SUCCESS);

        lowStockValue = createStatisticValue(
                new Color(180, 83, 9));

        outOfStockValue = createStatisticValue(GUITheme.DANGER);

        panel.add(createStatisticCard(
                "Total Products", totalValue));

        panel.add(createStatisticCard(
                "In Stock", inStockValue));

        panel.add(createStatisticCard(
                "Low Stock", lowStockValue));

        panel.add(createStatisticCard(
                "Out of Stock", outOfStockValue));

        panel.setPreferredSize(new Dimension(650, 95));

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 95));

        return panel;
    }

    private JLabel createStatisticValue(Color color) {

        JLabel label = new JLabel("--");

        label.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        label.setForeground(color);

        return label;
    }

    private JPanel createStatisticCard(
            String title,
            JLabel value) {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 8));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(12, 16, 12, 16)));

        panel.add(
                UIComponents.createMutedLabel(title),
                BorderLayout.NORTH);

        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFilterPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new GridBagLayout());

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(12, 14, 12, 14)));

        searchField = UIComponents.createTextField();

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search by name or ID...");

        categoryComboBox = UIComponents.createComboBox(
                new String[]{
                        "All Categories",
                        "Vegetables",
                        "Fruits",
                        "Dairy",
                        "Household Essentials"
                });

        statusComboBox = UIComponents.createComboBox(
                new String[]{
                        "All Stock Statuses",
                        "In Stock",
                        "Low Stock",
                        "Out of Stock"
                });

        categoryComboBox.setPreferredSize(
                new Dimension(190, 40));

        statusComboBox.setPreferredSize(
                new Dimension(165, 40));

        clearButton =
                UIComponents.createSecondaryButton("Clear");

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = 0;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets = new Insets(0, 0, 0, 10);

        constraints.gridx = 0;
        constraints.weightx = 1;

        panel.add(createFilterField(
                "Search Products", searchField), constraints);

        constraints.gridx = 1;
        constraints.weightx = 0;

        panel.add(createFilterField(
                "Category", categoryComboBox), constraints);

        constraints.gridx = 2;

        panel.add(createFilterField(
                "Stock Status", statusComboBox), constraints);

        constraints.gridx = 3;

        constraints.anchor = GridBagConstraints.SOUTH;

        constraints.insets = new Insets(0, 0, 0, 0);

        panel.add(clearButton, constraints);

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

        statusComboBox.addActionListener(
                event -> applyFilters());

        clearButton.addActionListener(
                event -> clearFilters());

        return panel;
    }

    private JPanel createFilterField(
            String title,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setOpaque(false);

        panel.add(UIComponents.createLabel(title),
                BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 12));

        JPanel headingPanel = new JPanel(new BorderLayout());

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createHeading("Inventory Records"),
                BorderLayout.WEST);

        countLabel = UIComponents.createMutedLabel(
                "0 products found");

        headingPanel.add(countLabel, BorderLayout.EAST);

        tableModel = UIComponents.createTableModel(
                new String[]{
                        "Product ID",
                        "Product Name",
                        "Category",
                        "Stock Quantity",
                        "Stock Status"
                });

        inventoryTable = UIComponents.createTable(tableModel);

        inventoryTable.setRowHeight(40);

        int[] widths = {110, 200, 190, 110, 130};

        for (int i = 0; i < widths.length; i++) {

            inventoryTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        configureTableRenderers();

        inventoryTable.getSelectionModel()
                .addListSelectionListener(event -> {

                    if (!event.getValueIsAdjusting()) {
                        updateActionButtons();
                    }
                });

        inventoryTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent event) {

                        if (event.getClickCount() == 2
                                && SwingUtilities.isLeftMouseButton(event)
                                && inventoryTable.rowAtPoint(
                                event.getPoint()) >= 0
                                && !busy) {

                            openProductDialog(false);
                        }
                    }
                });

        JScrollPane scrollPane =
                new JScrollPane(inventoryTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(GUITheme.BORDER));

        scrollPane.setPreferredSize(new Dimension(650, 230));

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        actionPanel.setOpaque(false);

        updateButton =
                UIComponents.createPrimaryButton("Update Stock");

        viewButton =
                UIComponents.createSecondaryButton("View Details");

        updateButton.addActionListener(
                event -> openProductDialog(true));

        viewButton.addActionListener(
                event -> openProductDialog(false));

        actionPanel.add(updateButton);
        actionPanel.add(viewButton);

        panel.add(headingPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void configureTableRenderers() {

        DefaultTableCellRenderer quantityRenderer =
                new DefaultTableCellRenderer();

        quantityRenderer.setHorizontalAlignment(
                SwingConstants.CENTER);

        inventoryTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(quantityRenderer);

        inventoryTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {

                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table,
                                    Object value,
                                    boolean selected,
                                    boolean focused,
                                    int row,
                                    int column) {

                                super.getTableCellRendererComponent(
                                        table, value, selected,
                                        focused, row, column);

                                setHorizontalAlignment(
                                        SwingConstants.CENTER);

                                setFont(GUITheme.BUTTON_FONT);

                                if (value instanceof StockStatus status) {

                                    switch (status) {

                                        case IN_STOCK -> {

                                            setText("In Stock");

                                            setForeground(
                                                    GUITheme.SUCCESS);
                                        }

                                        case LOW_STOCK -> {

                                            setText("Low Stock");

                                            setForeground(
                                                    new Color(180, 83, 9));
                                        }

                                        case OUT_OF_STOCK -> {

                                            setText("Out of Stock");

                                            setForeground(
                                                    GUITheme.DANGER);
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

    // Retrieve inventory records in a background thread.
    public void loadInventory() {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText("Loading inventory...");
        statusLabel.setForeground(GUITheme.MUTED_TEXT);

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

                            updateStatistics();
                            applyFilters();

                            statusLabel.setText(
                                    "Inventory loaded successfully.");

                            statusLabel.setForeground(
                                    GUITheme.SUCCESS);

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            clearInventoryData();

                            showError(
                                    "Inventory loading was interrupted.");

                        } catch (ExecutionException exception) {

                            clearInventoryData();

                            handleError(exception.getCause());

                        } finally {

                            setBusy(false);
                        }
                    }
                };

        worker.execute();
    }

    // Calculate statistics using all active products.
    private void updateStatistics() {

        int inStock = 0;
        int lowStock = 0;
        int outOfStock = 0;

        for (Product product : allProducts) {

            switch (product.getStockStatus()) {

                case IN_STOCK -> inStock++;
                case LOW_STOCK -> lowStock++;
                case OUT_OF_STOCK -> outOfStock++;
            }
        }

        totalValue.setText(
                String.valueOf(allProducts.size()));

        inStockValue.setText(String.valueOf(inStock));
        lowStockValue.setText(String.valueOf(lowStock));
        outOfStockValue.setText(String.valueOf(outOfStock));
    }

    // Combine keyword, category and stock status filters.
    private void applyFilters() {

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        ProductCategory category =
                getSelectedCategory();

        StockStatus status =
                getSelectedStatus();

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
                    category == null
                            || product.getCategory() == category;

            boolean matchesStatus =
                    status == null
                            || product.getStockStatus() == status;

            if (matchesKeyword
                    && matchesCategory
                    && matchesStatus) {

                displayedProducts.add(product);

                tableModel.addRow(
                        new Object[]{
                                product.getProductId(),
                                product.getProductName(),
                                formatCategory(
                                        product.getCategory()),
                                product.getStockQuantity(),
                                product.getStockStatus()
                        });
            }
        }

        countLabel.setText(
                displayedProducts.size()
                        + (displayedProducts.size() == 1
                        ? " product found"
                        : " products found"));

        inventoryTable.clearSelection();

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

    private StockStatus getSelectedStatus() {

        return switch (statusComboBox.getSelectedIndex()) {

            case 1 -> StockStatus.IN_STOCK;
            case 2 -> StockStatus.LOW_STOCK;
            case 3 -> StockStatus.OUT_OF_STOCK;
            default -> null;
        };
    }

    private void clearFilters() {

        searchField.setText("");

        categoryComboBox.setSelectedIndex(0);

        statusComboBox.setSelectedIndex(0);

        applyFilters();
    }

    private Product getSelectedProduct() {

        int row = inventoryTable.getSelectedRow();

        if (row < 0) {
            return null;
        }

        int modelRow =
                inventoryTable.convertRowIndexToModel(row);

        if (modelRow >= displayedProducts.size()) {
            return null;
        }

        return displayedProducts.get(modelRow);
    }

    private void openProductDialog(boolean updateMode) {

        if (busy) {
            return;
        }

        Product selectedProduct = getSelectedProduct();

        if (selectedProduct == null) {

            UIComponents.showWarning(
                    this, "Please select a product.");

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

                            showError(
                                    "The operation was interrupted.");

                            return;

                        } catch (ExecutionException exception) {

                            handleError(exception.getCause());

                            return;

                        } finally {

                            setBusy(false);
                        }

                        if (!InventoryManagementPanel.this.isShowing()) {
                            return;
                        }

                        if (latestProduct == null) {

                            UIComponents.showWarning(
                                    InventoryManagementPanel.this,
                                    "This product is no longer available.");

                            loadInventory();

                            return;
                        }

                        Window owner =
                                SwingUtilities.getWindowAncestor(
                                        InventoryManagementPanel.this);

                        if (updateMode) {

                            StockUpdateDialog dialog =
                                    new StockUpdateDialog(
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

                        loadInventory();
                    }
                };

        worker.execute();
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        searchField.setEnabled(!busy);
        categoryComboBox.setEnabled(!busy);
        statusComboBox.setEnabled(!busy);

        refreshButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);

        inventoryTable.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        updateActionButtons();
    }

    private void updateActionButtons() {

        boolean selected =
                inventoryTable.getSelectedRow() >= 0;

        updateButton.setEnabled(!busy && selected);
        viewButton.setEnabled(!busy && selected);
    }

    private void clearInventoryData() {

        allProducts.clear();

        totalValue.setText("--");
        inStockValue.setText("--");
        lowStockValue.setText("--");
        outOfStockValue.setText("--");

        applyFilters();
    }

    private void handleError(Throwable cause) {

        if (cause instanceof IllegalArgumentException
                || cause instanceof IllegalStateException) {

            showError(cause.getMessage());

        } else if (cause instanceof SQLException) {

            showError(
                    "Unable to access inventory. "
                            + "Please check the database connection.");

        } else {

            showError("An unexpected error occurred.");
        }
    }

    private void showError(String message) {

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
