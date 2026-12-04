package com.freshmart.view;

import com.freshmart.controller.ShoppingCartController;
import com.freshmart.model.CartItem;
import com.freshmart.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.concurrent.ExecutionException;

public class CartQuantityDialog extends JDialog {

    private final ShoppingCartController cartController;
    private final CartItem cartItem;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private JSpinner quantitySpinner;
    private JLabel subtotalLabel;
    private JButton updateButton;
    private JButton cancelButton;

    private boolean saved;
    private boolean busy;

    public CartQuantityDialog(
            Window owner,
            ShoppingCartController cartController,
            CartItem cartItem) {

        super(owner, "Update Quantity",
                ModalityType.APPLICATION_MODAL);

        this.cartController = cartController;
        this.cartItem = cartItem;

        initializeComponents();

        setSize(460, 410);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initializeComponents() {

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel panel = UIComponents.createPagePanel();

        panel.add(
                UIComponents.createTitle("Update Quantity"),
                BorderLayout.NORTH);

        Product product = cartItem.getProduct();

        JPanel details = UIComponents.createCardPanel();

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS));

        details.add(UIComponents.createHeading(
                product.getProductName()));

        details.add(Box.createVerticalStrut(10));

        details.add(UIComponents.createLabel(
                "Unit price: LKR " +
                        moneyFormat.format(product.getUnitPrice())));

        details.add(Box.createVerticalStrut(6));

        details.add(UIComponents.createLabel(
                "Available stock: " +
                        product.getStockQuantity()));

        details.add(Box.createVerticalStrut(6));

        details.add(UIComponents.createLabel(
                "Current quantity: " + cartItem.getQuantity()));

        details.add(Box.createVerticalStrut(14));

        details.add(UIComponents.createLabel("New quantity"));

        int maximum = Math.max(
                cartItem.getQuantity(),
                product.getStockQuantity());

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(
                        cartItem.getQuantity(),
                        1,
                        maximum,
                        1));

        quantitySpinner.setFont(GUITheme.BODY_FONT);

        quantitySpinner.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38));

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor)
                        quantitySpinner.getEditor();

        editor.getTextField().setFocusLostBehavior(
                JFormattedTextField.PERSIST);

        details.add(Box.createVerticalStrut(5));
        details.add(quantitySpinner);

        details.add(Box.createVerticalStrut(14));

        subtotalLabel = UIComponents.createHeading("");

        subtotalLabel.setForeground(GUITheme.PRIMARY);

        details.add(subtotalLabel);

        editor.getTextField().getDocument()
                .addDocumentListener(new DocumentListener() {

                    public void insertUpdate(DocumentEvent event) {
                        updateSubtotal();
                    }

                    public void removeUpdate(DocumentEvent event) {
                        updateSubtotal();
                    }

                    public void changedUpdate(DocumentEvent event) {
                        updateSubtotal();
                    }
                });

        panel.add(details, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttons.setOpaque(false);

        cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        updateButton =
                UIComponents.createPrimaryButton("Update");

        cancelButton.addActionListener(event -> closeDialog());

        updateButton.addActionListener(event -> saveQuantity());

        buttons.add(cancelButton);
        buttons.add(updateButton);

        panel.add(buttons, BorderLayout.SOUTH);

        setContentPane(panel);

        getRootPane().setDefaultButton(updateButton);

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        addWindowListener(new java.awt.event.WindowAdapter() {

            public void windowClosing(
                    java.awt.event.WindowEvent event) {

                closeDialog();
            }
        });

        updateSubtotal();
    }

    private int readQuantity() {

        JSpinner.DefaultEditor editor =
                (JSpinner.DefaultEditor)
                        quantitySpinner.getEditor();

        String text =
                editor.getTextField().getText().trim();

        if (!text.matches("[0-9]+")) {

            throw new IllegalArgumentException(
                    "Please enter a valid whole number.");
        }

        int quantity;

        try {

            quantity = Integer.parseInt(text);

        } catch (NumberFormatException exception) {

            throw new IllegalArgumentException(
                    "Quantity is too large.");
        }

        int maximum =
                cartItem.getProduct().getStockQuantity();

        if (quantity < 1 || quantity > maximum) {

            throw new IllegalArgumentException(
                    "Quantity must be between 1 and "
                            + maximum + ".");
        }

        return quantity;
    }

    private void updateSubtotal() {

        try {

            int quantity = readQuantity();

            BigDecimal subtotal =
                    cartItem.getProduct().getUnitPrice()
                            .multiply(BigDecimal.valueOf(quantity));

            subtotalLabel.setText(
                    "Subtotal: LKR " +
                            moneyFormat.format(subtotal));

        } catch (IllegalArgumentException exception) {

            subtotalLabel.setText("Subtotal: --");
        }
    }

    private void saveQuantity() {

        if (busy) {
            return;
        }

        final int quantity;

        try {

            quantity = readQuantity();

        } catch (IllegalArgumentException exception) {

            UIComponents.showWarning(
                    this, exception.getMessage());

            return;
        }

        setBusy(true);

        // Recheck current database stock before updating the cart.
        new SwingWorker<Void, Void>() {

            protected Void doInBackground() throws Exception {

                cartController.updateQuantity(
                        cartItem.getProduct().getProductId(),
                        quantity);

                return null;
            }

            protected void done() {

                try {

                    get();

                    saved = true;

                    dispose();

                } catch (InterruptedException exception) {

                    Thread.currentThread().interrupt();

                    UIComponents.showError(
                            CartQuantityDialog.this,
                            "Quantity update was interrupted.");

                } catch (ExecutionException exception) {

                    Throwable cause = exception.getCause();

                    String message =
                            cause instanceof java.sql.SQLException
                                    ? "Unable to update the quantity."
                                    : cause.getMessage();

                    UIComponents.showError(
                            CartQuantityDialog.this, message);

                } finally {

                    setBusy(false);
                }
            }

        }.execute();
    }

    private void setBusy(boolean busy) {

        this.busy = busy;

        quantitySpinner.setEnabled(!busy);
        updateButton.setEnabled(!busy);
        cancelButton.setEnabled(!busy);

        setCursor(Cursor.getPredefinedCursor(
                busy ? Cursor.WAIT_CURSOR
                        : Cursor.DEFAULT_CURSOR));
    }

    private void closeDialog() {

        if (!busy) {
            dispose();
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
