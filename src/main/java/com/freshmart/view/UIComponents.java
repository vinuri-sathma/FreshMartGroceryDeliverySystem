package com.freshmart.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class UIComponents {

    private UIComponents() {
    }

    public static JLabel createTitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(GUITheme.TITLE_FONT);
        label.setForeground(GUITheme.TEXT);

        return label;
    }

    public static JLabel createHeading(String text) {

        JLabel label = new JLabel(text);

        label.setFont(GUITheme.HEADING_FONT);
        label.setForeground(GUITheme.TEXT);

        return label;
    }

    public static JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(GUITheme.BODY_FONT);
        label.setForeground(GUITheme.TEXT);

        return label;
    }

    public static JLabel createMutedLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(GUITheme.SMALL_FONT);
        label.setForeground(GUITheme.MUTED_TEXT);

        return label;
    }

    public static JButton createPrimaryButton(String text) {

        return createButton(
                text,
                GUITheme.PRIMARY,
                GUITheme.WHITE
        );
    }

    public static JButton createSecondaryButton(String text) {

        return createButton(
                text,
                GUITheme.PRIMARY_LIGHT,
                GUITheme.PRIMARY_DARK
        );
    }

    public static JButton createDangerButton(String text) {

        return createButton(
                text,
                GUITheme.DANGER,
                GUITheme.WHITE
        );
    }

    private static JButton createButton(
            String text,
            Color background,
            Color foreground) {

        JButton button = new JButton(text);

        button.setFont(GUITheme.BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(foreground);

        button.setMargin(new Insets(10, 18, 10, 18));

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        return button;
    }

    public static JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(GUITheme.BODY_FONT);
        field.setPreferredSize(new Dimension(240, 40));

        return field;
    }

    public static JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();

        field.setFont(GUITheme.BODY_FONT);
        field.setPreferredSize(new Dimension(240, 40));

        return field;
    }

    public static JTextArea createTextArea(
            int rows, int columns) {

        JTextArea area = new JTextArea(rows, columns);

        area.setFont(GUITheme.BODY_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setMargin(new Insets(8, 10, 8, 10));

        return area;
    }

    public static <T> JComboBox<T> createComboBox(
            T[] values) {

        JComboBox<T> comboBox = new JComboBox<>(values);

        comboBox.setFont(GUITheme.BODY_FONT);
        comboBox.setPreferredSize(
                new Dimension(240, 40));

        return comboBox;
    }

    public static JPanel createPagePanel() {

        JPanel panel = new JPanel(new BorderLayout(20, 20));

        panel.setBackground(GUITheme.BACKGROUND);

        panel.setBorder(
                new EmptyBorder(24, 24, 24, 24));

        return panel;
    }

    public static JPanel createCardPanel() {

        JPanel panel = new JPanel();

        panel.setBackground(GUITheme.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(20, 20, 20, 20)
                )
        );

        return panel;
    }

    // Create a table that cannot be edited directly.
    public static DefaultTableModel createTableModel(
            String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };
    }

    public static JTable createTable(
            DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setFont(GUITheme.BODY_FONT);
        table.setRowHeight(38);
        table.setFillsViewportHeight(true);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader()
                .setReorderingAllowed(false);

        table.getTableHeader()
                .setFont(GUITheme.BUTTON_FONT);

        return table;
    }

    public static void showSuccess(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void showError(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void showWarning(
            Component parent, String message) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Warning",
                JOptionPane.WARNING_MESSAGE
        );
    }

    public static boolean confirm(
            Component parent,
            String message,
            String title) {

        return JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }
}