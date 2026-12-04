
package com.freshmart.view;

import com.freshmart.controller.AuthenticationController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Arrays;

public class ChangePasswordDialog extends JDialog {

    private final AuthenticationController authenticationController;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmationField;

    private boolean passwordChanged;

    public ChangePasswordDialog(
            Window owner,
            AuthenticationController authenticationController) {

        super(owner, "Change Password",
                ModalityType.APPLICATION_MODAL);

        this.authenticationController = authenticationController;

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
                () -> currentPasswordField.requestFocusInWindow());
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
                UIComponents.createTitle("Change Password"));

        heading.add(Box.createVerticalStrut(4));

        heading.add(UIComponents.createMutedLabel(
                "Update your password to keep your account secure."));

        page.add(heading, BorderLayout.NORTH);

        JPanel form = UIComponents.createCardPanel();

        form.setLayout(
                new BoxLayout(form, BoxLayout.Y_AXIS));

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        BorderFactory.createEmptyBorder(
                                14, 16, 14, 16)));

        currentPasswordField =
                createCompactPasswordField();

        newPasswordField =
                createCompactPasswordField();

        confirmationField =
                createCompactPasswordField();

        addPasswordField(
                form,
                "Current Password",
                currentPasswordField);

        addPasswordField(
                form,
                "New Password",
                newPasswordField);

        addPasswordField(
                form,
                "Confirm New Password",
                confirmationField);

        char echoCharacter =
                currentPasswordField.getEchoChar();

        JCheckBox showPasswords =
                new JCheckBox("Show passwords");

        showPasswords.setOpaque(false);

        showPasswords.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        showPasswords.addActionListener(event -> {

            char echo = showPasswords.isSelected()
                    ? (char) 0
                    : echoCharacter;

            currentPasswordField.setEchoChar(echo);

            newPasswordField.setEchoChar(echo);

            confirmationField.setEchoChar(echo);
        });

        form.add(showPasswords);

        form.add(Box.createVerticalStrut(8));

        JSeparator separator = new JSeparator();

        separator.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1));

        form.add(separator);

        form.add(Box.createVerticalStrut(8));

        JLabel requirements = new JLabel(
                "<html><b>Password requirements:</b><br>"
                        + "8-128 characters, uppercase and lowercase letters,"
                        + "<br>a number and a special character.</html>");

        requirements.setFont(GUITheme.SMALL_FONT);

        requirements.setForeground(GUITheme.MUTED_TEXT);

        requirements.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        form.add(requirements);

        form.add(Box.createVerticalStrut(8));

        JLabel notice = new JLabel(
                "<html>You will need to log in again after "
                        + "changing your password.</html>");

        notice.setFont(GUITheme.SMALL_FONT);

        notice.setForeground(GUITheme.PRIMARY_DARK);

        notice.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        form.add(notice);

        page.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        actions.setOpaque(false);

        JButton cancelButton =
                UIComponents.createSecondaryButton("Cancel");

        JButton changeButton =
                UIComponents.createPrimaryButton(
                        "Change Password");

        cancelButton.addActionListener(
                event -> dispose());

        changeButton.addActionListener(
                event -> changePassword());

        actions.add(cancelButton);

        actions.add(changeButton);

        page.add(actions, BorderLayout.SOUTH);

        setContentPane(page);

        getRootPane().setDefaultButton(changeButton);
    }

    private JPasswordField createCompactPasswordField() {

        JPasswordField field =
                UIComponents.createPasswordField();

        field.setPreferredSize(
                new Dimension(450, 36));

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));

        return field;
    }

    private void addPasswordField(
            JPanel panel,
            String label,
            JPasswordField field) {

        JLabel fieldLabel =
                UIComponents.createLabel(label);

        fieldLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        field.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        panel.add(fieldLabel);

        panel.add(Box.createVerticalStrut(4));

        panel.add(field);

        panel.add(Box.createVerticalStrut(8));
    }

    private void changePassword() {

        char[] currentPassword =
                currentPasswordField.getPassword();

        char[] newPassword =
                newPasswordField.getPassword();

        char[] confirmation =
                confirmationField.getPassword();

        try {

            if (currentPassword.length == 0
                    || newPassword.length == 0
                    || confirmation.length == 0) {

                UIComponents.showWarning(
                        this,
                        "Please complete all password fields.");

                return;
            }

            if (!Arrays.equals(newPassword, confirmation)) {

                UIComponents.showWarning(
                        this,
                        "New password and confirmation do not match.");

                return;
            }

            if (Arrays.equals(currentPassword, newPassword)) {

                UIComponents.showWarning(
                        this,
                        "The new password must be different "
                                + "from the current password.");

                return;
            }

            boolean confirmed = UIComponents.confirm(
                    this,
                    "Are you sure you want to change your password?"
                            + "\n\nYou will need to log in again.",
                    "Change Password");

            if (!confirmed) {

                return;
            }

            // Change the password and clear the current session.
            authenticationController.changeCustomerPassword(
                    new String(currentPassword),
                    new String(newPassword),
                    new String(confirmation));

            passwordChanged = true;

            UIComponents.showSuccess(
                    this,
                    "Password changed successfully. "
                            + "Please log in again.");

            dispose();

        } catch (IllegalArgumentException
                 | IllegalStateException exception) {

            UIComponents.showWarning(
                    this, exception.getMessage());

        } catch (SQLException exception) {

            UIComponents.showError(
                    this,
                    "Unable to change your password. Please try again.");

        } finally {

            Arrays.fill(currentPassword, '\0');

            Arrays.fill(newPassword, '\0');

            Arrays.fill(confirmation, '\0');
        }
    }

    @Override
    public void dispose() {

        if (currentPasswordField != null) {

            currentPasswordField.setText("");
        }

        if (newPasswordField != null) {

            newPasswordField.setText("");
        }

        if (confirmationField != null) {

            confirmationField.setText("");
        }

        super.dispose();
    }

    public boolean isPasswordChanged() {

        return passwordChanged;
    }
}
