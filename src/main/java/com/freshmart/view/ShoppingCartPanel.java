
package com.freshmart.view;

import com.freshmart.controller.ShoppingCartController;
import com.freshmart.model.CartItem;
import com.freshmart.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCartPanel extends JPanel {

    private final ShoppingCartController cartController;

    private final Runnable cartChanged;
    private final Runnable continueShopping;
    private final Runnable checkoutAction;

    private final List<CartItem> cartItems =
            new ArrayList<>();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private JTable cartTable;
    private JPanel cartTableContainer;
    private JPanel contentPanel;
    private DefaultTableModel tableModel;

    private JLabel productCountLabel;
    private JLabel quantityCountLabel;
    private JLabel subtotalLabel;
    private JLabel statusLabel;

    private JButton updateButton;
    private JButton removeButton;
    private JButton clearButton;
    private JButton refreshButton;
    private JButton checkoutButton;

    public ShoppingCartPanel(
            ShoppingCartController cartController,
            Runnable cartChanged,
            Runnable continueShopping,
            Runnable checkoutAction) {

        this.cartController = cartController;
        this.cartChanged = cartChanged;
        this.continueShopping = continueShopping;
        this.checkoutAction = checkoutAction;

        initializeComponents();

        updateTableHeight();
        updateButtonStates();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());

        setBackground(GUITheme.BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
                10, 24, 10, 24));

        JPanel topPanel = new JPanel();

        topPanel.setOpaque(false);

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel =
                UIComponents.createTitle("My Shopping Cart");

        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(titleLabel);

        topPanel.add(Box.createVerticalStrut(4));

        JLabel descriptionLabel =
                UIComponents.createMutedLabel(
                        "Review and manage your selected products.");

        descriptionLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        topPanel.add(descriptionLabel);

        topPanel.add(Box.createVerticalStrut(10));

        JPanel summaryPanel = createSummaryPanel();

        summaryPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        summaryPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 80));

        topPanel.add(summaryPanel);

        contentPanel = new JPanel(
                new GridBagLayout());

        contentPanel.setBackground(GUITheme.BACKGROUND);

        JPanel tablePanel = createTablePanel();

        JPanel bottomPanel = createBottomPanel();

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 10, 0);

        contentPanel.add(topPanel, constraints);

        constraints.gridy = 1;

        contentPanel.add(tablePanel, constraints);

        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 0, 0);

        contentPanel.add(bottomPanel, constraints);

        constraints.gridy = 3;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;

        JPanel spacer = new JPanel();

        spacer.setOpaque(false);

        contentPanel.add(spacer, constraints);

        JScrollPane pageScrollPane =
                new JScrollPane(contentPanel);

        pageScrollPane.setBorder(null);

        pageScrollPane.getViewport().setBackground(
                GUITheme.BACKGROUND);

        pageScrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        pageScrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        pageScrollPane.getVerticalScrollBar()
                .setUnitIncrement(20);

        add(pageScrollPane, BorderLayout.CENTER);
    }

    private JPanel createSummaryPanel() {

        JPanel panel = new JPanel(
                new GridLayout(1, 3, 16, 0));

        panel.setOpaque(false);

        productCountLabel = createSummaryValue("0");

        quantityCountLabel = createSummaryValue("0");

        subtotalLabel = createSummaryValue("LKR 0.00");

        panel.add(createSummaryCard(
                "Different Products", productCountLabel));

        panel.add(createSummaryCard(
                "Total Quantity", quantityCountLabel));

        panel.add(createSummaryCard(
                "Product Subtotal", subtotalLabel));

        return panel;
    }

    private JLabel createSummaryValue(String text) {

        JLabel label = new JLabel(text);

        label.setFont(GUITheme.TITLE_FONT);
        label.setForeground(GUITheme.PRIMARY);

        return label;
    }

    private JPanel createSummaryCard(
            String title, JLabel value) {

        JPanel card = UIComponents.createCardPanel();

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 16, 8, 16)));

        card.setPreferredSize(new Dimension(250, 80));

        card.setLayout(new BorderLayout(0, 4));

        card.add(UIComponents.createMutedLabel(title),
                BorderLayout.NORTH);

        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private JPanel createTablePanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(0, 8));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                10, 16, 10, 16)));

        JPanel headingPanel = new JPanel(
                new BorderLayout());

        headingPanel.setOpaque(false);

        headingPanel.add(
                UIComponents.createHeading("Cart Items"),
                BorderLayout.WEST);

        refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                event -> refreshCart());

        headingPanel.add(refreshButton, BorderLayout.EAST);

        panel.add(headingPanel, BorderLayout.NORTH);

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price (LKR)",
                "Quantity",
                "Subtotal (LKR)"
        };

        tableModel =
                UIComponents.createTableModel(columns);

        cartTable =
                UIComponents.createTable(tableModel);

        cartTable.setRowHeight(30);

        cartTable.setFillsViewportHeight(false);

        cartTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        cartTable.getColumnModel().getColumn(0)
                .setPreferredWidth(110);

        cartTable.getColumnModel().getColumn(1)
                .setPreferredWidth(200);

        cartTable.getColumnModel().getColumn(2)
                .setPreferredWidth(180);

        cartTable.getColumnModel().getColumn(3)
                .setPreferredWidth(130);

        cartTable.getColumnModel().getColumn(4)
                .setPreferredWidth(80);

        cartTable.getColumnModel().getColumn(5)
                .setPreferredWidth(140);

        cartTable.getSelectionModel()
                .addListSelectionListener(
                        event -> updateButtonStates());

        cartTableContainer = new JPanel(
                new BorderLayout());

        cartTableContainer.setBackground(GUITheme.WHITE);

        cartTableContainer.setBorder(
                BorderFactory.createLineBorder(
                        GUITheme.BORDER));

        cartTableContainer.add(
                cartTable.getTableHeader(),
                BorderLayout.NORTH);

        cartTableContainer.add(
                cartTable,
                BorderLayout.CENTER);

        panel.add(
                cartTableContainer,
                BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));

        actions.setOpaque(false);

        updateButton =
                UIComponents.createPrimaryButton(
                        "Update Quantity");

        removeButton =
                UIComponents.createDangerButton(
                        "Remove Item");

        clearButton =
                UIComponents.createSecondaryButton(
                        "Clear Cart");

        updateButton.addActionListener(
                event -> updateQuantity());

        removeButton.addActionListener(
                event -> removeItem());

        clearButton.addActionListener(
                event -> clearCart());

        actions.add(updateButton);
        actions.add(removeButton);
        actions.add(clearButton);

        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel panel = UIComponents.createCardPanel();

        panel.setLayout(new BorderLayout(8, 8));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 16, 8, 16)));

        JPanel information = new JPanel();

        information.setOpaque(false);

        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));

        statusLabel =
                UIComponents.createLabel(
                        "Your shopping cart is empty.");

        statusLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        information.add(statusLabel);

        information.add(Box.createVerticalStrut(4));

        JLabel descriptionLabel =
                UIComponents.createMutedLabel(
                        "Discounts, delivery fees and taxes "
                                + "are calculated at checkout.");

        descriptionLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        information.add(descriptionLabel);

        panel.add(information, BorderLayout.NORTH);

        JPanel actions = new JPanel(new BorderLayout());

        actions.setOpaque(false);

        JButton continueButton =
                UIComponents.createSecondaryButton(
                        "Continue Shopping");

        checkoutButton =
                UIComponents.createPrimaryButton(
                        "Proceed to Checkout");

        continueButton.addActionListener(
                event -> continueShopping.run());

        checkoutButton.addActionListener(
                event -> checkoutAction.run());

        actions.add(continueButton, BorderLayout.WEST);

        actions.add(checkoutButton, BorderLayout.EAST);

        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    public void loadCart() {

        cartItems.clear();

        cartItems.addAll(cartController.getCartItems());

        tableModel.setRowCount(0);

        for (CartItem item : cartItems) {

            Product product = item.getProduct();

            tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    formatCategory(product),
                    moneyFormat.format(product.getUnitPrice()),
                    item.getQuantity(),
                    moneyFormat.format(item.getSubtotal())
            });
        }

        productCountLabel.setText(
                String.valueOf(cartController.getItemCount()));

        quantityCountLabel.setText(
                String.valueOf(cartController.getTotalQuantity()));

        subtotalLabel.setText(
                "LKR " + moneyFormat.format(
                        cartController.getProductTotal()));

        statusLabel.setText(
                cartItems.isEmpty()
                        ? "Your shopping cart is empty."
                        : "Review your items before checkout.");

        updateTableHeight();

        updateButtonStates();

        cartChanged.run();
    }

    // Resize the table according to the number of cart items.
    private void updateTableHeight() {

        int rowCount = Math.max(
                1, cartTable.getRowCount());

        int rowsHeight =
                rowCount * cartTable.getRowHeight();

        int headerHeight =
                cartTable.getTableHeader()
                        .getPreferredSize().height;

        Insets insets =
                cartTableContainer.getInsets();

        int totalHeight =
                rowsHeight
                        + headerHeight
                        + insets.top
                        + insets.bottom;

        cartTable.setPreferredSize(
                new Dimension(840, rowsHeight));

        cartTable.setMinimumSize(
                new Dimension(0, rowsHeight));

        cartTableContainer.setPreferredSize(
                new Dimension(840, totalHeight));

        cartTableContainer.setMinimumSize(
                new Dimension(0, totalHeight));

        cartTableContainer.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE, totalHeight));

        cartTableContainer.revalidate();

        Container parent =
                cartTableContainer.getParent();

        if (parent != null) {
            parent.revalidate();
        }

        contentPanel.revalidate();

        revalidate();
        repaint();
    }

    private String formatCategory(Product product) {

        return switch (product.getCategory()) {

            case VEGETABLES -> "Vegetables";

            case FRUITS -> "Fruits";

            case DAIRY -> "Dairy";

            case HOUSEHOLD_ESSENTIALS ->
                    "Household Essentials";
        };
    }

    private CartItem getSelectedItem() {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow =
                cartTable.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= cartItems.size()) {
            return null;
        }

        return cartItems.get(modelRow);
    }

    private void updateButtonStates() {

        if (checkoutButton == null) {
            return;
        }

        boolean hasItems = !cartItems.isEmpty();

        boolean selected = getSelectedItem() != null;

        updateButton.setEnabled(selected);

        removeButton.setEnabled(selected);

        clearButton.setEnabled(hasItems);

        checkoutButton.setEnabled(hasItems);
    }

    private void updateQuantity() {

        CartItem item = getSelectedItem();

        if (item == null) {
            return;
        }

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        CartQuantityDialog dialog =
                new CartQuantityDialog(
                        owner, cartController, item);

        dialog.setVisible(true);

        if (dialog.isSaved()) {

            loadCart();

            UIComponents.showSuccess(
                    this, "Quantity updated successfully.");
        }
    }

    private void removeItem() {

        CartItem item = getSelectedItem();

        if (item == null) {
            return;
        }

        boolean confirmed = UIComponents.confirm(
                this,
                "Remove " + item.getProduct().getProductName()
                        + " from your cart?",
                "Remove Item");

        if (!confirmed) {
            return;
        }

        try {

            cartController.removeProduct(
                    item.getProduct().getProductId());

            loadCart();

        } catch (RuntimeException exception) {

            UIComponents.showError(
                    this, exception.getMessage());
        }
    }

    private void clearCart() {

        if (cartController.isEmpty()) {
            return;
        }

        boolean confirmed = UIComponents.confirm(
                this,
                "Remove all products from your cart?",
                "Clear Cart");

        if (confirmed) {

            cartController.clearCart();

            loadCart();
        }
    }

    private void refreshCart() {

        try {

            boolean changed = cartController.refreshCart();

            loadCart();

            if (changed) {

                UIComponents.showWarning(
                        this,
                        "Product information has changed. "
                                + "Please review your cart.");

            } else {

                statusLabel.setText(
                        "Cart information is up to date.");
            }

        } catch (java.sql.SQLException exception) {

            UIComponents.showError(
                    this, "Unable to refresh cart information.");

        } catch (RuntimeException exception) {

            UIComponents.showWarning(
                    this, exception.getMessage());
        }
    }
}
