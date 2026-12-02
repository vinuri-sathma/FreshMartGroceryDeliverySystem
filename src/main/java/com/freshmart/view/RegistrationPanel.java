package com.freshmart.view;

import com.freshmart.model.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class RegistrationPanel extends JPanel {

    private final MainFrame mainFrame;

    private JTextField nicField;
    private JTextField fullNameField;
    private JTextField contactField;
    private JTextField emailField;

    private JTextArea addressField;

    private JPasswordField passwordField;
    private JPasswordField confirmationField;

    private JButton registerButton;
    private JButton loginButton;
    private JButton backButton;

    private JCheckBox showPassword;

    public RegistrationPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(GUITheme.BACKGROUND);

        initializeComponents();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g2 = (Graphics2D) graphics.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            if (width <= 0 || height <= 0) {
                return;
            }

            // Create a soft green gradient background.
            LinearGradientPaint gradient =
                    new LinearGradientPaint(
                            0, 0,
                            width, height,
                            new float[]{0.0f, 0.5f, 1.0f},
                            new Color[]{
                                    new Color(182, 230, 198),
                                    new Color(240, 250, 242),
                                    new Color(197, 232, 207)
                            }
                    );

            g2.setPaint(gradient);

            g2.fillRect(0, 0, width, height);

            // Add subtle decorative circles.
            int circleSize = (int) (
                    Math.min(width, height) * 0.8);

            g2.setColor(new Color(21, 128, 61, 15));

            g2.fillOval(
                    -circleSize / 2,
                    height - circleSize / 2,
                    circleSize,
                    circleSize
            );

            g2.fillOval(
                    width - circleSize / 2,
                    -circleSize / 2,
                    circleSize,
                    circleSize
            );

            g2.setColor(new Color(21, 128, 61, 10));

            int smallCircle = circleSize * 3 / 4;

            g2.fillOval(
                    -smallCircle / 2,
                    height - smallCircle / 2,
                    smallCircle,
                    smallCircle
            );

            g2.fillOval(
                    width - smallCircle / 2,
                    -smallCircle / 2,
                    smallCircle,
                    smallCircle
            );

        } finally {

            g2.dispose();
        }
    }

    private void initializeComponents() {

        setLayout(new GridBagLayout());

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new BorderLayout(0, 12));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(GUITheme.BORDER),
                        new EmptyBorder(18, 30, 18, 30)
                )
        );

        card.add(createHeader(), BorderLayout.NORTH);
        card.add(createForm(), BorderLayout.CENTER);
        card.add(createActions(), BorderLayout.SOUTH);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;

        constraints.anchor = GridBagConstraints.CENTER;

        constraints.insets = new Insets(10, 10, 10, 10);

        add(card, constraints);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new GridBagLayout());

        header.setOpaque(false);

        JLabel brand = UIComponents.createTitle("FreshMart");

        brand.setForeground(GUITheme.PRIMARY);

        brand.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel title = UIComponents.createHeading(
                "Create Your Account");

        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = UIComponents.createMutedLabel(
                "Register to start shopping with FreshMart.");

        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1;

        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 5, 0);

        header.add(brand, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 4, 0);

        header.add(title, constraints);

        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 0, 0);

        header.add(subtitle, constraints);

        return header;
    }

    private JPanel createForm() {

        JPanel form = new JPanel(new GridBagLayout());

        form.setOpaque(false);

        nicField = UIComponents.createTextField();
        fullNameField = UIComponents.createTextField();
        contactField = UIComponents.createTextField();
        emailField = UIComponents.createTextField();

        passwordField = UIComponents.createPasswordField();
        confirmationField = UIComponents.createPasswordField();

        nicField.putClientProperty(
                "JTextField.placeholderText", "Enter NIC number");

        fullNameField.putClientProperty(
                "JTextField.placeholderText", "Enter full name");

        contactField.putClientProperty(
                "JTextField.placeholderText", "Enter contact number");

        emailField.putClientProperty(
                "JTextField.placeholderText", "Enter email address");

        passwordField.putClientProperty(
                "JTextField.placeholderText", "Enter password");

        confirmationField.putClientProperty(
                "JTextField.placeholderText", "Confirm password");

        Dimension fieldSize = new Dimension(300, 34);

        nicField.setPreferredSize(fieldSize);
        fullNameField.setPreferredSize(fieldSize);
        contactField.setPreferredSize(fieldSize);
        emailField.setPreferredSize(fieldSize);
        passwordField.setPreferredSize(fieldSize);
        confirmationField.setPreferredSize(fieldSize);

        addressField = UIComponents.createTextArea(2, 30);

        JScrollPane addressScroll = new JScrollPane(addressField);

        addressScroll.setPreferredSize(new Dimension(620, 48));

        addressScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        addressScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        addFormField(form, "NIC Number *", nicField, 0, 0, 1);

        addFormField(form, "Full Name *", fullNameField, 1, 0, 1);

        addFormField(form, "Contact Number *", contactField, 0, 1, 1);

        addFormField(form, "Email Address *", emailField, 1, 1, 1);

        addFormField(form, "Delivery Address *", addressScroll, 0, 2, 2);

        addFormField(form, "Password *", passwordField, 0, 3, 1);

        addFormField(form, "Confirm Password *", confirmationField, 1, 3, 1);

        showPassword = new JCheckBox("Show passwords");

        showPassword.setOpaque(false);

        char passwordEchoChar = passwordField.getEchoChar();

        char confirmationEchoChar = confirmationField.getEchoChar();

        showPassword.addActionListener(e -> {

            boolean visible = showPassword.isSelected();

            passwordField.setEchoChar(
                    visible ? (char) 0 : passwordEchoChar);

            confirmationField.setEchoChar(
                    visible ? (char) 0 : confirmationEchoChar);
        });

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 4;
        constraints.gridwidth = 2;
        constraints.weightx = 1;

        constraints.anchor = GridBagConstraints.WEST;

        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.insets = new Insets(0, 0, 4, 0);

        form.add(showPassword, constraints);

        JLabel passwordHint = UIComponents.createMutedLabel(
                "<html>Use at least 8 characters, including uppercase, "
                        + "lowercase, a number<br>"
                        + "and a special character.</html>");

        constraints.gridy = 5;

        form.add(passwordHint, constraints);

        return form;
    }

    // Add a labeled field to the registration form.
    private void addFormField(
            JPanel form,
            String labelText,
            JComponent component,
            int column,
            int row,
            int width) {

        JPanel fieldPanel = new JPanel(
                new BorderLayout(0, 4));

        fieldPanel.setOpaque(false);

        JLabel label = UIComponents.createLabel(labelText);

        if (component instanceof JScrollPane) {

            label.setLabelFor(addressField);

        } else {

            label.setLabelFor(component);
        }

        fieldPanel.add(label, BorderLayout.NORTH);

        fieldPanel.add(component, BorderLayout.CENTER);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = width;
        constraints.weightx = 1;

        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.anchor = GridBagConstraints.NORTHWEST;

        constraints.insets = new Insets(
                0,
                column == 0 ? 0 : 10,
                8,
                column == 0 && width == 1 ? 10 : 0
        );

        form.add(fieldPanel, constraints);
    }

    private JPanel createActions() {

        JPanel actions = new JPanel(new BorderLayout(0, 8));

        actions.setOpaque(false);

        registerButton = UIComponents.createPrimaryButton(
                "Create Account");

        loginButton = UIComponents.createSecondaryButton(
                "Already registered? Login");

        backButton = UIComponents.createSecondaryButton(
                "Back to Welcome");

        registerButton.setPreferredSize(new Dimension(620, 38));

        loginButton.setPreferredSize(new Dimension(300, 36));

        backButton.setPreferredSize(new Dimension(300, 36));

        registerButton.addActionListener(
                e -> handleRegistration());

        loginButton.addActionListener(
                e -> mainFrame.showLogin());

        backButton.addActionListener(
                e -> mainFrame.showWelcome());

        confirmationField.addActionListener(
                e -> handleRegistration());

        JPanel navigation = new JPanel(
                new GridLayout(1, 2, 12, 0));

        navigation.setOpaque(false);

        navigation.add(backButton);
        navigation.add(loginButton);

        actions.add(registerButton, BorderLayout.NORTH);

        actions.add(navigation, BorderLayout.CENTER);

        return actions;
    }

    private void handleRegistration() {

        if (!registerButton.isEnabled()) {
            return;
        }

        String nic =
                nicField.getText().trim();

        String fullName =
                fullNameField.getText().trim();

        String contact =
                contactField.getText().trim();

        String email =
                emailField.getText().trim();

        String address =
                addressField.getText().trim();

        char[] passwordCharacters =
                passwordField.getPassword();

        char[] confirmationCharacters =
                confirmationField.getPassword();

        // Check that all required fields are completed.
        if (nic.isBlank()
                || fullName.isBlank()
                || contact.isBlank()
                || email.isBlank()
                || address.isBlank()
                || passwordCharacters.length == 0
                || confirmationCharacters.length == 0) {

            Arrays.fill(passwordCharacters, '\0');

            Arrays.fill(confirmationCharacters, '\0');

            UIComponents.showWarning(
                    this,
                    "Please complete all required fields.");

            return;
        }

        String password =
                new String(passwordCharacters);

        String confirmation =
                new String(confirmationCharacters);

        Arrays.fill(passwordCharacters, '\0');

        Arrays.fill(confirmationCharacters, '\0');

        setFormEnabled(false);

        // Register the customer without blocking the GUI.
        SwingWorker<Customer, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Customer doInBackground()
                            throws SQLException {

                        return mainFrame
                                .getAuthenticationController()
                                .registerCustomer(
                                        nic,
                                        fullName,
                                        contact,
                                        address,
                                        email,
                                        password,
                                        confirmation
                                );
                    }

                    @Override
                    protected void done() {

                        try {

                            Customer customer = get();

                            passwordField.setText("");

                            confirmationField.setText("");

                            UIComponents.showSuccess(
                                    RegistrationPanel.this,
                                    "Account created successfully!\n"
                                            + "Customer ID: "
                                            + customer.getUserId()
                                            + "\nPlease log in to continue.");

                            mainFrame.showLogin();

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    RegistrationPanel.this,
                                    "Registration was interrupted.");

                        } catch (ExecutionException exception) {

                            Throwable cause =
                                    exception.getCause();

                            if (cause instanceof IllegalArgumentException
                                    || cause instanceof IllegalStateException) {

                                UIComponents.showError(
                                        RegistrationPanel.this,
                                        cause.getMessage());

                            } else if (cause instanceof SQLException) {

                                UIComponents.showError(
                                        RegistrationPanel.this,
                                        "Unable to complete registration. "
                                                + "Please check the database "
                                                + "connection and try again.");

                            } else {

                                UIComponents.showError(
                                        RegistrationPanel.this,
                                        "Registration could not be completed.");
                            }

                        } finally {

                            setFormEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    // Disable the form while registration is in progress.
    private void setFormEnabled(boolean enabled) {

        nicField.setEnabled(enabled);

        fullNameField.setEnabled(enabled);

        contactField.setEnabled(enabled);

        emailField.setEnabled(enabled);

        addressField.setEnabled(enabled);

        passwordField.setEnabled(enabled);

        confirmationField.setEnabled(enabled);

        showPassword.setEnabled(enabled);

        registerButton.setEnabled(enabled);

        loginButton.setEnabled(enabled);

        backButton.setEnabled(enabled);

        registerButton.setText(
                enabled
                        ? "Create Account"
                        : "Creating account...");
    }
}