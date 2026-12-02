package com.freshmart;

import com.freshmart.view.GUITheme;
import com.freshmart.view.MainFrame;

import javax.swing.SwingUtilities;

public class FreshMartApplication {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GUITheme.apply();

            MainFrame mainFrame = new MainFrame();

            mainFrame.setVisible(true);
        });
    }
}