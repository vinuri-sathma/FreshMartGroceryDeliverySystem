package com.freshmart.view;

import com.freshmart.controller.OrderController;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class OrderStatusUpdateDialog extends JDialog {

    private final OrderController orderController;
    private final Order order;
    private final OrderStatus nextStatus;

    private JButton updateButton;
    private JButton cancelButton;

    private boolean saving;
    private boolean saved;

    public OrderStatusUpdateDialog(
            Window owner,
            OrderController orderController,
            Order order) {

        super(owner, "Update Order Status",
                ModalityType.APPLICATION_MODAL);

        this.orderController = orderController;
        this.order = order;

        nextStatus = getNextStatus(order.getStatus());

        initializeComponents();

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // Only the next valid delivery status is allowed.
    public static OrderStatus getNextStatus(
            OrderStatus currentStatus) {

        return switch (currentStatus) {

            case PENDING -> OrderStatus.CONFIRMED;

            case CONFIRMED -> OrderStatus.PREPARING;

            case PREPARING -> OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY -> OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> null;
        };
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
                UIComponents.createTitle(
                        "Update Order Status"));

        headerPanel.add(Box.createVerticalStrut(6));

        headerPanel.add(
                UIComponents.createMutedLabel(
                        "Manage the delivery progress of this order."));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();

        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        formPanel.setOpaque(false);

        addField(formPanel, "Order ID",
                order.getOrderId());

        addField(formPanel, "Customer Name",
                order.getCustomerDetails().getFullName());

        addField(formPanel, "Current Status",
                formatStatus(order.getStatus()));

        addField(formPanel, "Next Available Status",
                nextStatus == null
                        ? "No further updates"
                        : formatStatus(nextStatus));

        JTextArea notice = new JTextArea();

        notice.setEditable(false);
        notice.setLineWrap(true);
        notice.setWrapStyleWord(true);
        notice.setRows(3);
        notice.setColumns(32);
        notice.setFont(GUITheme.SMALL_FONT);

        notice.setBackground(GUITheme.PRIMARY_LIGHT);

        notice.setForeground(GUITheme.PRIMARY_DARK);

        notice.setBorder(
                new EmptyBorder(10, 12, 10, 12));

        notice.setText(
                nextStatus == null
                        ? "This order has reached its final status."
                        : "Order statuses must follow the delivery "
                        + "workflow. Previous statuses cannot be restored.");

        notice.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(notice);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        buttonPanel.setOpaque(false);

        cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        updateButton =
                UIComponents.createPrimaryButton("Update Status");

        updateButton.setEnabled(nextStatus != null);

        cancelButton.addActionListener(
                event -> closeDialog());

        updateButton.addActionListener(
                event -> updateStatus());

        buttonPanel.add(cancelButton);
        buttonPanel.add(updateButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        getRootPane().registerKeyboardAction(
                event -> closeDialog(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void addField(
            JPanel panel,
            String label,
            String value) {

        JLabel title = UIComponents.createMutedLabel(label);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(5));

        JTextField field = UIComponents.createTextField();

        field.setText(value);
        field.setEditable(false);
        field.setCaretPosition(0);
        field.setBackground(GUITheme.BACKGROUND);

        field.setPreferredSize(new Dimension(360, 40));

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void updateStatus() {

        if (saving || nextStatus == null) {
            return;
        }

        boolean confirmed = UIComponents.confirm(
                this,
                "Change order " + order.getOrderId()
                        + " to " + formatStatus(nextStatus) + "?",
                "Confirm Status Update");

        if (!confirmed) {
            return;
        }

        setSaving(true);

        SwingWorker<Void, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Void doInBackground()
                            throws Exception {

                        Order latestOrder =
                                orderController.getOrderDetails(
                                        order.getOrderId());

                        if (latestOrder.getStatus()
                                != order.getStatus()) {

                            throw new IllegalStateException(
                                    "The order status has changed. "
                                            + "Close this dialog and refresh.");
                        }

                        orderController.updateOrderStatus(
                                order.getOrderId(), nextStatus);

                        return null;
                    }

                    @Override
                    protected void done() {

                        try {

                            get();

                            saved = true;

                            UIComponents.showSuccess(
                                    OrderStatusUpdateDialog.this,
                                    "Order status updated successfully.");

                            dispose();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    OrderStatusUpdateDialog.this,
                                    "Status update was interrupted.");

                        } catch (ExecutionException exception) {

                            Throwable cause = exception.getCause();

                            String message;

                            if (cause instanceof IllegalArgumentException
                                    || cause instanceof IllegalStateException) {

                                message = cause.getMessage();

                            } else if (cause instanceof SQLException) {

                                message = "Unable to update order status. "
                                        + "Check the database connection.";

                            } else {

                                message = "An unexpected error occurred.";
                            }

                            UIComponents.showError(
                                    OrderStatusUpdateDialog.this,
                                    message);

                        } finally {

                            setSaving(false);
                        }
                    }
                };

        worker.execute();
    }

    private void setSaving(boolean saving) {

        this.saving = saving;

        updateButton.setEnabled(
                !saving && nextStatus != null);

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

    private String formatStatus(OrderStatus status) {

        StringBuilder result = new StringBuilder();

        for (String word : status.name()
                .toLowerCase(Locale.ROOT).split("_")) {

            if (!result.isEmpty()) {
                result.append(" ");
            }

            result.append(
                    Character.toUpperCase(word.charAt(0)));

            result.append(word.substring(1));
        }

        return result.toString();
    }
}
