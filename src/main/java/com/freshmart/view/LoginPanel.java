package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginPanel extends JPanel {

    private final MainFrame mainFrame;

    private JTextField identifierField;
    private JPasswordField passwordField;

    private JButton loginButton;
    private JButton registerButton;
    private JButton backButton;

    private JCheckBox showPassword;

    public LoginPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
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

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new GridBagLayout());

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(25, 35, 25, 35)
                )
        );

        JLabel brand =
                UIComponents.createTitle("FreshMart");

        brand.setForeground(GUITheme.PRIMARY);

        brand.setHorizontalAlignment(
                SwingConstants.CENTER);

        JLabel title =
                UIComponents.createHeading("Welcome Back");

        title.setHorizontalAlignment(
                SwingConstants.CENTER);

        JLabel subtitle = UIComponents.createMutedLabel(
                "Sign in to your account");

        subtitle.setHorizontalAlignment(
                SwingConstants.CENTER);

        identifierField = UIComponents.createTextField();

        identifierField.putClientProperty(
                "JTextField.placeholderText",
                "Enter email or username");

        passwordField =
                UIComponents.createPasswordField();

        passwordField.putClientProperty(
                "JTextField.placeholderText",
                "Enter your password");

        identifierField.setPreferredSize(
                new Dimension(360, 40));

        passwordField.setPreferredSize(
                new Dimension(360, 40));

        JLabel identifierLabel = UIComponents.createLabel(
                "Email Address or Username");

        identifierLabel.setLabelFor(identifierField);

        JLabel passwordLabel =
                UIComponents.createLabel("Password");

        passwordLabel.setLabelFor(passwordField);

        showPassword = new JCheckBox("Show password");

        showPassword.setOpaque(false);

        char defaultEchoChar =
                passwordField.getEchoChar();

        showPassword.addActionListener(e ->
                passwordField.setEchoChar(
                        showPassword.isSelected()
                                ? (char) 0
                                : defaultEchoChar));

        loginButton =
                UIComponents.createPrimaryButton("Login");

        registerButton =
                UIComponents.createSecondaryButton(
                        "Create an Account");

        backButton =
                UIComponents.createSecondaryButton(
                        "Back to Welcome");

        loginButton.setPreferredSize(
                new Dimension(360, 42));

        registerButton.setPreferredSize(
                new Dimension(360, 42));

        backButton.setPreferredSize(
                new Dimension(360, 42));

        JLabel registerLabel =
                UIComponents.createMutedLabel(
                        "Don't have an account?");

        registerLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        loginButton.addActionListener(
                e -> handleLogin());

        passwordField.addActionListener(
                e -> handleLogin());

        identifierField.addActionListener(
                e -> passwordField.requestFocusInWindow());

        registerButton.addActionListener(
                e -> mainFrame.showRegistration());

        backButton.addActionListener(
                e -> mainFrame.showWelcome());

        // Arrange all components in one aligned column.
        addFormComponent(card, brand, 0, 0, 12);

        addFormComponent(card, title, 1, 0, 5);

        addFormComponent(card, subtitle, 2, 0, 22);

        addFormComponent(card, identifierLabel, 3, 0, 6);

        addFormComponent(card, identifierField, 4, 0, 14);

        addFormComponent(card, passwordLabel, 5, 0, 6);

        addFormComponent(card, passwordField, 6, 0, 8);

        addFormComponent(card, showPassword, 7, 0, 16);

        addFormComponent(card, loginButton, 8, 0, 14);

        addFormComponent(card, registerLabel, 9, 0, 8);

        addFormComponent(card, registerButton, 10, 0, 10);

        addFormComponent(card, backButton, 11, 0, 0);

        GridBagConstraints cardConstraints =
                new GridBagConstraints();

        cardConstraints.gridx = 0;
        cardConstraints.gridy = 0;

        cardConstraints.anchor =
                GridBagConstraints.CENTER;

        cardConstraints.insets =
                new Insets(12, 12, 12, 12);

        add(card, cardConstraints);
    }

    private void addFormComponent(
            JPanel panel,
            JComponent component,
            int row,
            int topSpacing,
            int bottomSpacing) {

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row;

        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.anchor =
                GridBagConstraints.CENTER;

        constraints.insets =
                new Insets(
                        topSpacing,
                        0,
                        bottomSpacing,
                        0
                );

        panel.add(component, constraints);
    }

    private void handleLogin() {

        if (!loginButton.isEnabled()) {
            return;
        }

        String identifier =
                identifierField.getText().trim();

        char[] passwordCharacters =
                passwordField.getPassword();

        if (identifier.isBlank()
                || passwordCharacters.length == 0) {

            Arrays.fill(passwordCharacters, '\0');

            UIComponents.showWarning(
                    this,
                    "Please enter your login details.");

            return;
        }

        String password =
                new String(passwordCharacters);

        Arrays.fill(passwordCharacters, '\0');

        setFormEnabled(false);

        AuthenticationController authentication =
                mainFrame.getAuthenticationController();

        // Authenticate without blocking the GUI.
        SwingWorker<Boolean, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Boolean doInBackground()
                            throws SQLException {

                        return authentication.login(
                                identifier,
                                password
                        );
                    }

                    @Override
                    protected void done() {

                        boolean loginSuccessful = false;

                        try {

                            loginSuccessful = get();

                            if (loginSuccessful) {

                                mainFrame.showDashboard();

                            } else {

                                UIComponents.showError(
                                        LoginPanel.this,
                                        "Invalid login credentials.");
                            }

                        } catch (InterruptedException exception) {

                            Thread.currentThread().interrupt();

                            UIComponents.showError(
                                    LoginPanel.this,
                                    "Login was interrupted.");

                        } catch (ExecutionException exception) {

                            Throwable cause =
                                    exception.getCause();

                            if (cause instanceof SQLException) {

                                UIComponents.showError(
                                        LoginPanel.this,
                                        "Unable to connect to the database. "
                                                + "Please try again.");

                            } else if (
                                    cause instanceof IllegalArgumentException
                                            || cause instanceof IllegalStateException) {

                                UIComponents.showError(
                                        LoginPanel.this,
                                        cause.getMessage());

                            } else {

                                UIComponents.showError(
                                        LoginPanel.this,
                                        "Login could not be completed.");
                            }

                        } finally {

                            passwordField.setText("");

                            setFormEnabled(true);

                            if (!loginSuccessful) {

                                passwordField.requestFocusInWindow();
                            }
                        }
                    }
                };

        worker.execute();
    }

    private void setFormEnabled(boolean enabled) {

        identifierField.setEnabled(enabled);

        passwordField.setEnabled(enabled);

        showPassword.setEnabled(enabled);

        loginButton.setEnabled(enabled);

        registerButton.setEnabled(enabled);

        backButton.setEnabled(enabled);

        loginButton.setText(
                enabled ? "Login" : "Signing in...");
    }
}