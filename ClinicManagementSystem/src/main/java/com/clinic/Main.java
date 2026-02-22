package com.clinic;

import com.formdev.flatlaf.FlatIntelliJLaf;
import com.clinic.ui.LoginForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JComponent; // Added import
import java.awt.ComponentOrientation; // Added import

public class Main {
    public static void main(String[] args) {
        // Initialize Look and Feel (Professional Modern Theme)
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatIntelliJLaf());

                // Set Default Orientation to RTL for Arabic
                UIManager.put("Component.defaultAllowStringFormat", true);
                JComponent.setDefaultLocale(java.util.Locale.forLanguageTag("ar-SA"));

            } catch (Exception ex) {
                System.err.println("Failed to initialize FlatLaf");
                ex.printStackTrace(); // Added printStackTrace for more detail
            }

            // Show Login Form
            LoginForm loginForm = new LoginForm();
            loginForm.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT); // Added
            loginForm.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT); // Added
            loginForm.setVisible(true);
        });
    }
}
