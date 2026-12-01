package com.freshmart.model;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public final class AdminSetup {

    private AdminSetup() {
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                AdminSetup::createInitialAdmin);
    }

    // Create the initial administrator account.
    private static void createInitialAdmin() {

        AdminModel adminModel = new AdminModel();

        try {
            if (adminModel.hasAdmin()) {

                JOptionPane.showMessageDialog(
                        null,
                        "An administrator account already exists.",
                        "Administrator Setup",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            JTextField usernameField =
                    new JTextField("admin");

            JTextField nameField =
                    new JTextField("FreshMart Administrator");

            JPasswordField passwordField =
                    new JPasswordField();

            JPasswordField confirmationField =
                    new JPasswordField();

            JPanel panel = new JPanel(
                    new GridLayout(0, 2, 10, 10));

            panel.add(new JLabel("Username:"));
            panel.add(usernameField);

            panel.add(new JLabel("Full Name:"));
            panel.add(nameField);

            panel.add(new JLabel("Password:"));
            panel.add(passwordField);

            panel.add(new JLabel("Confirm Password:"));
            panel.add(confirmationField);

            int option = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Create Administrator Account",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            char[] passwordChars =
                    passwordField.getPassword();

            char[] confirmationChars =
                    confirmationField.getPassword();

            try {
                String password =
                        new String(passwordChars);

                String confirmation =
                        new String(confirmationChars);

                PasswordValidator.validateConfirmation(
                        password, confirmation);

                Admin admin = adminModel.createAdmin(
                        usernameField.getText(),
                        nameField.getText(),
                        password
                );

                JOptionPane.showMessageDialog(
                        null,
                        "Administrator account created successfully."
                                + "\nAdmin ID: " + admin.getUserId()
                                + "\nUsername: " + admin.getUsername(),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } finally {

                Arrays.fill(passwordChars, '\0');
                Arrays.fill(confirmationChars, '\0');

                passwordField.setText("");
                confirmationField.setText("");
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    null,
                    e.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Unable to create administrator account.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
