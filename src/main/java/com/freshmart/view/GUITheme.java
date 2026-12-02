package com.freshmart.view;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public final class GUITheme {

    public static final Color PRIMARY =
            new Color(21, 128, 61);

    public static final Color PRIMARY_DARK =
            new Color(20, 83, 45);

    public static final Color PRIMARY_LIGHT =
            new Color(220, 252, 231);

    public static final Color BACKGROUND =
            new Color(245, 247, 244);

    public static final Color WHITE =
            Color.WHITE;

    public static final Color TEXT =
            new Color(31, 41, 55);

    public static final Color MUTED_TEXT =
            new Color(107, 114, 128);

    public static final Color BORDER =
            new Color(221, 228, 221);

    public static final Color SUCCESS =
            new Color(22, 163, 74);

    public static final Color WARNING =
            new Color(245, 158, 11);

    public static final Color DANGER =
            new Color(220, 38, 38);

    public static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 28);

    public static final Font HEADING_FONT =
            new Font("SansSerif", Font.BOLD, 20);

    public static final Font BODY_FONT =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font BUTTON_FONT =
            new Font("SansSerif", Font.BOLD, 14);

    public static final Font SMALL_FONT =
            new Font("SansSerif", Font.PLAIN, 12);

    private GUITheme() {
    }

    // Apply a consistent theme to the application.
    public static void apply() {

        FlatLightLaf.setup();

        UIManager.put("defaultFont", BODY_FONT);

        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);

        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", PRIMARY);

        UIManager.put("Panel.background", BACKGROUND);

        UIManager.put("Button.background", WHITE);
        UIManager.put("Button.foreground", TEXT);

        UIManager.put("TextField.background", WHITE);
        UIManager.put("PasswordField.background", WHITE);

        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", PRIMARY_DARK);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("TableHeader.background", PRIMARY_LIGHT);
        UIManager.put("TableHeader.foreground", PRIMARY_DARK);
        UIManager.put("TableHeader.height", 40);

        UIManager.put("ScrollBar.width", 10);
    }
}