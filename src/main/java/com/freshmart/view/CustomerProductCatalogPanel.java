package com.freshmart.view;

import com.freshmart.controller.ProductController;
import com.freshmart.controller.ShoppingCartController;
import com.freshmart.model.Product;
import com.freshmart.model.ProductCategory;
import com.freshmart.model.StockStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class CustomerProductCatalogPanel extends JPanel {

    private final ProductController productController;
    private final ShoppingCartController cartController;
    private final Runnable cartChanged;
    private final String customerName;

    private final List<Product> allProducts =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private JTextField searchField;
    private JComboBox<String> categoryComboBox;

    private JPanel productGrid;

    private JLabel countLabel;
    private JLabel statusLabel;

    private JButton refreshButton;
    private JButton clearButton;

    private boolean busy;

    public CustomerProductCatalogPanel(
            ProductController productController,
            ShoppingCartController cartController,
            String customerName,
            Runnable cartChanged) {

        this.productController = productController;
        this.cartController = cartController;
        this.customerName = customerName;
        this.cartChanged = cartChanged;

        initializeComponents();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout(0, 14));

        setBackground(GUITheme.BACKGROUND);

        setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.setOpaque(false);

        JPanel welcomePanel = createWelcomePanel();
        JPanel filterPanel = createFilterPanel();
        JPanel headingPanel = createHeadingPanel();

        welcomePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(welcomePanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(filterPanel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(headingPanel);

        add(topPanel, BorderLayout.NORTH);

        productGrid = new JPanel(
                new GridLayout(0, 6, 10, 10));

        productGrid.setOpaque(false);

        JPanel gridContainer = new JPanel(new BorderLayout()) {

            @Override
            public Dimension getPreferredSize() {

                Dimension size = super.getPreferredSize();

                if (getParent() instanceof JViewport viewport) {

                    size.width = viewport.getExtentSize().width;
                }

                return size;
            }
        };

        gridContainer.setBackground(GUITheme.BACKGROUND);

        gridContainer.setBorder(
                new EmptyBorder(2, 2, 12, 10));

        gridContainer.add(productGrid, BorderLayout.NORTH);

        JScrollPane scrollPane =
                new JScrollPane(gridContainer);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(20);

        scrollPane.getViewport().addComponentListener(
                new java.awt.event.ComponentAdapter() {

                    @Override
                    public void componentResized(
                            java.awt.event.ComponentEvent event) {

                        int availableWidth =
                                scrollPane.getViewport()
                                        .getExtentSize().width - 12;

                        int columns = Math.max(
                                1,
                                Math.min(6, (availableWidth + 10) / 180));

                        GridLayout layout =
                                (GridLayout) productGrid.getLayout();

                        if (layout.getColumns() != columns) {

                            layout.setColumns(columns);

                            productGrid.revalidate();
                            productGrid.repaint();
                        }
                    }
                });

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createWelcomePanel() {

        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.setBackground(GUITheme.PRIMARY_LIGHT);

        panel.setBorder(
                new EmptyBorder(12, 20, 12, 20));

        JPanel textPanel = new JPanel();

        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.setOpaque(false);

        JLabel title = UIComponents.createTitle(
                "Fresh groceries, delivered to you.");

        title.setForeground(GUITheme.PRIMARY_DARK);

        JLabel welcome = UIComponents.createLabel(
                "Welcome back, " + customerName + "!");

        welcome.setForeground(GUITheme.PRIMARY);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(welcome);
        textPanel.add(Box.createVerticalStrut(5));

        textPanel.add(UIComponents.createMutedLabel(
                "Explore our products and shop for your daily essentials."));

        panel.add(textPanel, BorderLayout.CENTER);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105));

        return panel;
    }

    private JPanel createFilterPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new GridBagLayout());

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(12, 16, 12, 16)));

        searchField = UIComponents.createTextField();

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search by product name or ID...");

        categoryComboBox = UIComponents.createComboBox(
                new String[]{
                        "All Categories",
                        "Vegetables",
                        "Fruits",
                        "Dairy",
                        "Household Essentials"
                });

        categoryComboBox.setPreferredSize(
                new Dimension(220, 40));

        clearButton =
                UIComponents.createSecondaryButton("Clear");

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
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
        constraints.anchor = GridBagConstraints.SOUTH;

        panel.add(clearButton, constraints);

        constraints.gridx = 3;
        constraints.insets = new Insets(0, 0, 0, 0);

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

        clearButton.addActionListener(event -> {

            searchField.setText("");
            categoryComboBox.setSelectedIndex(0);

            applyFilters();
        });

        refreshButton.addActionListener(
                event -> loadProducts());

        return panel;
    }

    private JPanel createFilterField(
            String title,
            JComponent component) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setOpaque(false);

        panel.add(
                UIComponents.createLabel(title),
                BorderLayout.NORTH);

        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHeadingPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 0));

        panel.setOpaque(false);

        JPanel heading = new JPanel();

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.setOpaque(false);

        heading.add(
                UIComponents.createHeading("Our Products"));

        statusLabel = UIComponents.createMutedLabel(
                "Ready to load products.");

        heading.add(Box.createVerticalStrut(4));
        heading.add(statusLabel);

        countLabel = UIComponents.createMutedLabel(
                "0 products found");

        panel.add(heading, BorderLayout.WEST);
        panel.add(countLabel, BorderLayout.EAST);

        return panel;
    }

    // Load the latest products from the database.
    public void loadProducts() {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText("Loading products...");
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

                            statusLabel.setText(
                                    "Browse and select your products.");

                            statusLabel.setForeground(
                                    GUITheme.SUCCESS);

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            allProducts.clear();

                            showError(
                                    "Product loading was interrupted.");

                        } catch (ExecutionException exception) {

                            allProducts.clear();

                            showError(
                                    "Unable to load products. "
                                            + "Please check the database connection.");

                        } finally {

                            setBusy(false);
                            applyFilters();
                        }
                    }
                };

        worker.execute();
    }

    // Search by product name or ID and filter by category.
    private void applyFilters() {

        if (productGrid == null) {
            return;
        }

        String keyword = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        ProductCategory category = getSelectedCategory();

        productGrid.removeAll();

        int count = 0;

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

            if (matchesKeyword && matchesCategory) {

                productGrid.add(createProductCard(product));

                count++;
            }
        }

        countLabel.setText(
                count + (count == 1
                        ? " product found"
                        : " products found"));

        if (count == 0) {

            JPanel emptyPanel = UIComponents.createCardPanel();

            emptyPanel.setLayout(new BorderLayout());

            emptyPanel.add(
                    UIComponents.createLabel(
                            "No matching products found."),
                    BorderLayout.CENTER);

            emptyPanel.setPreferredSize(
                    new Dimension(300, 100));

            productGrid.add(emptyPanel);
        }

        productGrid.revalidate();
        productGrid.repaint();
    }


    private JPanel createProductCard(Product product) {

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 6));

        card.setPreferredSize(new Dimension(170, 230));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(8, 8, 8, 8)));

        JPanel categoryBanner = new JPanel(
                new BorderLayout());

        categoryBanner.setBackground(
                getCategoryColor(product.getCategory()));

        categoryBanner.setPreferredSize(
                new Dimension(150, 32));

        JLabel categoryLabel = new JLabel(
                formatCategory(product.getCategory()),
                SwingConstants.CENTER);

        categoryLabel.setFont(
                new Font("SansSerif", Font.BOLD, 10));

        categoryLabel.setForeground(GUITheme.PRIMARY_DARK);

        categoryLabel.setToolTipText(
                formatCategory(product.getCategory()));

        categoryBanner.add(
                categoryLabel, BorderLayout.CENTER);

        card.add(categoryBanner, BorderLayout.NORTH);

        JPanel information = new JPanel();

        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));

        information.setOpaque(false);

        JLabel name = new JLabel(
                "<html><div style='width:140px;'>"
                        + product.getProductName()
                        .replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        + "</div></html>");

        name.setFont(
                new Font("SansSerif", Font.BOLD, 14));

        name.setForeground(GUITheme.TEXT);

        name.setToolTipText(product.getProductName());

        information.add(name);
        information.add(Box.createVerticalStrut(4));

        JLabel productId = UIComponents.createMutedLabel(
                product.getProductId());

        productId.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        information.add(productId);
        information.add(Box.createVerticalStrut(6));

        JLabel price = new JLabel(
                "LKR " + moneyFormat.format(
                        product.getUnitPrice()));

        price.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        price.setForeground(GUITheme.PRIMARY_DARK);

        information.add(price);
        information.add(Box.createVerticalStrut(4));

        JLabel stock = new JLabel(
                formatStatus(product.getStockStatus())
                        + " | Qty: "
                        + product.getStockQuantity());

        stock.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        stock.setForeground(
                getStatusColor(product.getStockStatus()));

        information.add(stock);

        card.add(information, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new GridLayout(2, 1, 0, 5));

        buttons.setOpaque(false);

        JButton detailsButton =
                UIComponents.createSecondaryButton("View Details");

        JButton addButton =
                UIComponents.createPrimaryButton(
                        product.getStockStatus()
                                == StockStatus.IN_STOCK
                                ? "Add to Cart"
                                : "Unavailable");

        Font buttonFont =
                new Font("SansSerif", Font.BOLD, 11);

        detailsButton.setFont(buttonFont);
        addButton.setFont(buttonFont);

        detailsButton.setMargin(new Insets(4, 5, 4, 5));
        addButton.setMargin(new Insets(4, 5, 4, 5));

        detailsButton.setPreferredSize(
                new Dimension(140, 28));

        addButton.setPreferredSize(
                new Dimension(140, 28));

        detailsButton.setEnabled(!busy);

        addButton.setEnabled(
                !busy && product.getStockStatus()
                        == StockStatus.IN_STOCK);

        detailsButton.addActionListener(
                event -> openProductDetails(product));

        addButton.addActionListener(
                event -> openProductDetails(product));

        buttons.add(detailsButton);
        buttons.add(addButton);

        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }


    private void openProductDetails(Product product) {

        if (busy) {
            return;
        }

        setBusy(true);

        SwingWorker<Product, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Product doInBackground()
                            throws Exception {

                        return productController.findProductById(
                                product.getProductId());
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

                            showError(
                                    "Unable to load product details.");

                            return;

                        } finally {

                            setBusy(false);
                            applyFilters();
                        }

                        if (!CustomerProductCatalogPanel.this.isShowing()) {
                            return;
                        }

                        if (latestProduct == null) {

                            UIComponents.showWarning(
                                    CustomerProductCatalogPanel.this,
                                    "This product is no longer available.");

                            loadProducts();

                            return;
                        }

                        Window owner =
                                SwingUtilities.getWindowAncestor(
                                        CustomerProductCatalogPanel.this);

                        CustomerProductDetailsDialog dialog =
                                new CustomerProductDetailsDialog(
                                        owner,
                                        latestProduct,
                                        cartController);

                        dialog.setVisible(true);

                        if (dialog.isAdded()) {

                            cartChanged.run();
                        }

                        loadProducts();
                    }
                };

        worker.execute();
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

    private String formatCategory(ProductCategory category) {

        return switch (category) {

            case VEGETABLES -> "Vegetables";
            case FRUITS -> "Fruits";
            case DAIRY -> "Dairy";
            case HOUSEHOLD_ESSENTIALS -> "Household Essentials";
        };
    }

    private String formatStatus(StockStatus status) {

        return switch (status) {

            case IN_STOCK -> "In Stock";
            case LOW_STOCK -> "Low Stock";
            case OUT_OF_STOCK -> "Out of Stock";
        };
    }

    private Color getStatusColor(StockStatus status) {

        return switch (status) {

            case IN_STOCK -> GUITheme.SUCCESS;
            case LOW_STOCK -> new Color(180, 83, 9);
            case OUT_OF_STOCK -> GUITheme.DANGER;
        };
    }

    private Color getCategoryColor(ProductCategory category) {

        return switch (category) {

            case VEGETABLES -> new Color(220, 252, 231);
            case FRUITS -> new Color(254, 243, 199);
            case DAIRY -> new Color(219, 234, 254);
            case HOUSEHOLD_ESSENTIALS -> new Color(243, 232, 255);
        };
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        searchField.setEnabled(!busy);
        categoryComboBox.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy
                        ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));

        applyFilters();
    }

    private void showError(String message) {

        statusLabel.setText(message);
        statusLabel.setForeground(GUITheme.DANGER);

        UIComponents.showError(this, message);
    }
}
