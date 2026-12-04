
package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;
import com.freshmart.model.Customer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;

public class EditProfileDialog extends JDialog {

    private final AuthenticationController authenticationController;
    private final Customer customer;

    private JTextField nameField;
    private JTextField contactField;
    private JTextField emailField;
    private JTextArea addressField;

    private boolean saved;

    public EditProfileDialog(
            Window owner,
            AuthenticationController authenticationController,
            Customer customer) {

        super(owner, "Edit Profile",
                ModalityType.APPLICATION_MODAL);

        this.authenticationController = authenticationController;
        this.customer = customer;

        initializeComponents();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        pack();

        setMinimumSize(getSize());

        setLocationRelativeTo(owner);

        getRootPane().registerKeyboardAction(
                event -> dispose(),
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        SwingUtilities.invokeLater(
                () -> nameField.requestFocusInWindow());
    }

    private void initializeComponents() {

        JPanel page = UIComponents.createPagePanel();

        page.setLayout(new BorderLayout(10, 10));

        page.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 20, 16, 20));

        JPanel heading = new JPanel();

        heading.setOpaque(false);

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(
                UIComponents.createTitle("Edit Profile"));

        heading.add(Box.createVerticalStrut(4));

        heading.add(UIComponents.createMutedLabel(
                "Update your personal and contact information."));

        page.add(heading, BorderLayout.NORTH);

        JPanel form = UIComponents.createCardPanel();

        form.setLayout(new BorderLayout(10, 10));

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                14, 16, 14, 16)));

        JTextField idField = createCompactTextField();

        idField.setText(customer.getUserId());

        idField.setEditable(false);

        idField.setBackground(GUITheme.BACKGROUND);

        idField.setFocusable(false);

        JTextField nicField = createCompactTextField();

        nicField.setText(customer.getNic());

        nicField.setEditable(false);

        nicField.setBackground(GUITheme.BACKGROUND);

        nicField.setFocusable(false);

        nameField = createCompactTextField();

        nameField.setText(customer.getFullName());

        contactField = createCompactTextField();

        contactField.setText(customer.getContactNumber());

        emailField = createCompactTextField();

        emailField.setText(customer.getEmail());

        addressField = UIComponents.createTextArea(3, 30);

        addressField.setText(customer.getDeliveryAddress());

        JScrollPane addressScroll =
                new JScrollPane(addressField);

        addressScroll.setPreferredSize(
                new Dimension(560, 65));

        addressScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        addressScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel twoColumnFields = new JPanel(
                new GridLayout(2, 2, 14, 10));

        twoColumnFields.setOpaque(false);

        twoColumnFields.add(
                createFieldPanel("Customer ID", idField));

        twoColumnFields.add(
                createFieldPanel("NIC", nicField));

        twoColumnFields.add(
                createFieldPanel("Full Name", nameField));

        twoColumnFields.add(
                createFieldPanel(
                        "Contact Number", contactField));

        JPanel remainingFields = new JPanel();

        remainingFields.setOpaque(false);

        remainingFields.setLayout(
                new BoxLayout(
                        remainingFields,
                        BoxLayout.Y_AXIS));

        JPanel emailPanel = createFieldPanel(
                "Email Address", emailField);

        emailPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel addressPanel = createFieldPanel(
                "Delivery Address", addressScroll);

        addressPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        remainingFields.add(emailPanel);

        remainingFields.add(Box.createVerticalStrut(10));

        remainingFields.add(addressPanel);

        form.add(twoColumnFields, BorderLayout.NORTH);

        form.add(remainingFields, BorderLayout.CENTER);

        page.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setOpaque(false);

        JButton cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        JButton saveButton =
                UIComponents.createPrimaryButton(
                        "Save Changes");

        cancelButton.addActionListener(
                event -> dispose());

        saveButton.addActionListener(
                event -> saveProfile());

        actions.add(cancelButton);

        actions.add(saveButton);

        page.add(actions, BorderLayout.SOUTH);

        setContentPane(page);

        getRootPane().setDefaultButton(saveButton);
    }

    private JTextField createCompactTextField() {

        JTextField field =
                UIComponents.createTextField();

        field.setPreferredSize(
                new Dimension(270, 36));

        return field;
    }

    private JPanel createFieldPanel(
            String label,
            JComponent field) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 5));

        panel.setOpaque(false);

        panel.add(
                UIComponents.createLabel(label),
                BorderLayout.NORTH);

        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private void saveProfile() {

        String fullName = nameField.getText().trim();

        String contactNumber = contactField.getText().trim();

        String email = emailField.getText().trim();

        String address = addressField.getText().trim();

        if (fullName.isEmpty()
                || contactNumber.isEmpty()
                || email.isEmpty()
                || address.isEmpty()) {

            UIComponents.showWarning(
                    this,
                    "Please complete all required fields.");

            return;
        }

        if (fullName.equals(customer.getFullName())
                && contactNumber.equals(customer.getContactNumber())
                && email.equals(customer.getEmail())
                && address.equals(customer.getDeliveryAddress())) {

            UIComponents.showWarning(
                    this,
                    "No changes have been made.");

            return;
        }

        try {

            // Validate and save the updated customer information.
            authenticationController.updateCustomerProfile(
                    fullName,
                    contactNumber,
                    address,
                    email);

            saved = true;

            UIComponents.showSuccess(
                    this,
                    "Your profile has been updated successfully.");

            dispose();

        } catch (IllegalArgumentException
                 | IllegalStateException exception) {

            UIComponents.showWarning(
                    this, exception.getMessage());

        } catch (SQLException exception) {

            UIComponents.showError(
                    this,
                    "Unable to update your profile. Please try again.");
        }
    }

    public boolean isSaved() {

        return saved;
    }
}
