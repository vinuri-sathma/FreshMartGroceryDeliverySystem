
package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;
import com.freshmart.model.Customer;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class CustomerProfilePanel extends JPanel {

    private final AuthenticationController authenticationController;
    private final Runnable profileChanged;
    private final Runnable passwordChanged;

    private Customer customer;

    private JLabel customerNameLabel;
    private JLabel customerIdLabel;
    private JLabel avatarLabel;

    private JTextField idField;
    private JTextField nicField;
    private JTextField nameField;
    private JTextField contactField;
    private JTextField emailField;
    private JTextArea addressField;

    private JButton editButton;
    private JButton passwordButton;

    public CustomerProfilePanel(
            AuthenticationController authenticationController,
            Runnable profileChanged,
            Runnable passwordChanged) {

        this.authenticationController = authenticationController;
        this.profileChanged = profileChanged;
        this.passwordChanged = passwordChanged;

        initializeComponents();
    }

    private void initializeComponents() {

        setLayout(new BorderLayout());

        setBackground(GUITheme.BACKGROUND);

        JPanel page = UIComponents.createPagePanel();

        page.setLayout(new BorderLayout(8, 8));

        page.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 16, 10, 16));

        JPanel heading = new JPanel();

        heading.setOpaque(false);

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(UIComponents.createTitle("My Profile"));

        heading.add(Box.createVerticalStrut(3));

        heading.add(UIComponents.createMutedLabel(
                "View and manage your personal account information."));

        page.add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(8, 8));

        content.setOpaque(false);

        content.add(createAccountCard(), BorderLayout.NORTH);

        content.add(createInformationCard(), BorderLayout.CENTER);

        content.add(createSecurityCard(), BorderLayout.SOUTH);

        page.add(content, BorderLayout.CENTER);

        add(page, BorderLayout.CENTER);

        editButton.setEnabled(false);

        passwordButton.setEnabled(false);
    }

    private JPanel createCompactCard() {

        JPanel card = UIComponents.createCardPanel();

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                10, 14, 10, 14)));

        return card;
    }

    private JPanel createAccountCard() {

        JPanel card = createCompactCard();

        card.setLayout(new BorderLayout(12, 0));

        avatarLabel = new JLabel(
                "C", SwingConstants.CENTER);

        avatarLabel.setFont(
                new Font("SansSerif", Font.BOLD, 26));

        avatarLabel.setForeground(GUITheme.PRIMARY_DARK);

        avatarLabel.setBackground(GUITheme.PRIMARY_LIGHT);

        avatarLabel.setOpaque(true);

        avatarLabel.setPreferredSize(
                new Dimension(52, 52));

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS));

        customerNameLabel =
                UIComponents.createHeading("Customer");

        customerIdLabel =
                UIComponents.createMutedLabel(
                        "Customer Account");

        details.add(customerNameLabel);

        details.add(Box.createVerticalStrut(4));

        details.add(customerIdLabel);

        JButton refreshButton =
                UIComponents.createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                event -> loadProfile());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 4));

        actions.setOpaque(false);

        actions.add(refreshButton);

        card.add(avatarLabel, BorderLayout.WEST);

        card.add(details, BorderLayout.CENTER);

        card.add(actions, BorderLayout.EAST);

        return card;
    }

    private JPanel createInformationCard() {

        JPanel card = createCompactCard();

        card.setLayout(new BorderLayout(8, 8));

        card.add(
                UIComponents.createHeading(
                        "Personal Information"),
                BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridLayout(3, 2, 16, 8));

        fields.setOpaque(false);

        idField = createReadOnlyField();

        nicField = createReadOnlyField();

        nameField = createReadOnlyField();

        contactField = createReadOnlyField();

        emailField = createReadOnlyField();

        addressField = UIComponents.createTextArea(2, 20);

        addressField.setEditable(false);

        addressField.setBackground(GUITheme.BACKGROUND);

        JScrollPane addressScroll =
                new JScrollPane(addressField);

        addressScroll.setPreferredSize(
                new Dimension(240, 34));

        addressScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        addressScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        fields.add(createFieldPanel(
                "Customer ID", idField));

        fields.add(createFieldPanel(
                "NIC", nicField));

        fields.add(createFieldPanel(
                "Full Name", nameField));

        fields.add(createFieldPanel(
                "Contact Number", contactField));

        fields.add(createFieldPanel(
                "Email Address", emailField));

        fields.add(createFieldPanel(
                "Delivery Address", addressScroll));

        JPanel fieldsContainer = new JPanel(
                new BorderLayout());

        fieldsContainer.setOpaque(false);

        fieldsContainer.add(fields, BorderLayout.NORTH);

        card.add(fieldsContainer, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        actions.setOpaque(false);

        editButton =
                UIComponents.createPrimaryButton(
                        "Edit Profile");

        editButton.addActionListener(
                event -> openEditProfile());

        actions.add(editButton);

        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JTextField createReadOnlyField() {

        JTextField field =
                UIComponents.createTextField();

        field.setEditable(false);

        field.setBackground(GUITheme.BACKGROUND);

        field.setPreferredSize(
                new Dimension(240, 34));

        return field;
    }

    private JPanel createFieldPanel(
            String label,
            JComponent field) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 4));

        panel.setOpaque(false);

        panel.add(
                UIComponents.createLabel(label),
                BorderLayout.NORTH);

        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSecurityCard() {

        JPanel card = createCompactCard();

        card.setLayout(new BorderLayout(12, 0));

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS));

        details.add(
                UIComponents.createHeading(
                        "Account Security"));

        details.add(Box.createVerticalStrut(4));

        details.add(UIComponents.createMutedLabel(
                "Keep your account secure by updating your password."));

        passwordButton =
                UIComponents.createSecondaryButton(
                        "Change Password");

        passwordButton.addActionListener(
                event -> openChangePassword());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        actions.setOpaque(false);

        actions.add(passwordButton);

        card.add(details, BorderLayout.CENTER);

        card.add(actions, BorderLayout.EAST);

        return card;
    }

    public void loadProfile() {

        editButton.setEnabled(false);

        passwordButton.setEnabled(false);

        try {

            customer = authenticationController
                    .getCustomerProfile();

            displayProfile(customer);

            editButton.setEnabled(true);

            passwordButton.setEnabled(true);

        } catch (SQLException exception) {

            clearProfile();

            UIComponents.showError(
                    this,
                    "Unable to load your profile. Please try again.");

        } catch (IllegalStateException exception) {

            clearProfile();

            UIComponents.showWarning(
                    this, exception.getMessage());

            if (!authenticationController.isCustomer()) {

                passwordChanged.run();
            }
        }
    }

    private void displayProfile(Customer customer) {

        customerNameLabel.setText(
                customer.getFullName());

        customerIdLabel.setText(
                "Customer Account | "
                        + customer.getUserId());

        String fullName = customer.getFullName();

        avatarLabel.setText(
                fullName.isBlank()
                        ? "C"
                        : fullName.substring(0, 1).toUpperCase());

        idField.setText(customer.getUserId());

        nicField.setText(customer.getNic());

        nameField.setText(customer.getFullName());

        contactField.setText(customer.getContactNumber());

        emailField.setText(customer.getEmail());

        addressField.setText(customer.getDeliveryAddress());

        addressField.setCaretPosition(0);
    }

    private void clearProfile() {

        customer = null;

        avatarLabel.setText("C");

        customerNameLabel.setText("Customer");

        customerIdLabel.setText("Customer Account");

        idField.setText("");

        nicField.setText("");

        nameField.setText("");

        contactField.setText("");

        emailField.setText("");

        addressField.setText("");
    }

    private void openEditProfile() {

        if (customer == null
                || !authenticationController.isCustomer()) {

            return;
        }

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        EditProfileDialog dialog =
                new EditProfileDialog(
                        owner,
                        authenticationController,
                        customer);

        dialog.setVisible(true);

        if (dialog.isSaved()) {

            profileChanged.run();
        }
    }

    private void openChangePassword() {

        if (!authenticationController.isCustomer()) {

            return;
        }

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        ChangePasswordDialog dialog =
                new ChangePasswordDialog(
                        owner,
                        authenticationController);

        dialog.setVisible(true);

        if (dialog.isPasswordChanged()) {

            passwordChanged.run();
        }
    }
}
