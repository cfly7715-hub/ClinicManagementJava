package com.clinic.ui;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

        private JTextField txtUsername;
        private JPasswordField txtPassword;
        private JButton btnLogin;

        public LoginForm() {
                initUI();
                applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        }

        private void initUI() {
                setTitle("نظام إدارة العيادة - تسجيل الدخول");
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setSize(400, 500);
                setLocationRelativeTo(null); // Center on screen

                // Use MigLayout for flexible and clean positioning
                JPanel mainPanel = new JPanel(new MigLayout("fill, insets 20", "[center]", "[center]"));

                // Inner login panel (Glassmorphism look is achieved via FlatLaf properties)
                JPanel loginPanel = new JPanel(new MigLayout("wrap, fillx, insets 35 45 35 45", "fill, 250:280"));

                // Add rounding and styling to the panel
                loginPanel.putClientProperty(FlatClientProperties.STYLE, "" +
                                "arc: 20;" +
                                "[light]background: darken(@background, 3%);" +
                                "[dark]background: lighten(@background, 3%);");

                // Header Title
                JLabel title = new JLabel("مرحباً بك مجدداً");
                title.putClientProperty(FlatClientProperties.STYLE, "" +
                                "font: bold +10;");

                JLabel subtitle = new JLabel("يرجى تسجيل الدخول إلى حسابك");
                subtitle.putClientProperty(FlatClientProperties.STYLE, "" +
                                "font: -2;" +
                                "foreground: mix(@foreground, @background, 50%);");

                // Input Fields
                txtUsername = new JTextField();
                txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "اسم المستخدم");
                txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

                txtPassword = new JPasswordField();
                txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "كلمة المرور");
                txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

                // Login Button
                btnLogin = new JButton("دخول");
                btnLogin.putClientProperty(FlatClientProperties.STYLE, "" +
                                "background: #1a73e8;" +
                                "foreground: #ffffff;" +
                                "arc: 10;" +
                                "borderWidth: 0;" +
                                "focusWidth: 0;");

                // Add components to login panel
                loginPanel.add(title, "center, gapbottom 5");
                loginPanel.add(subtitle, "center, gapbottom 25");

                loginPanel.add(new JLabel("اسم المستخدم"), "gaptop 10");
                loginPanel.add(txtUsername, "h 40!");

                loginPanel.add(new JLabel("كلمة المرور"), "gaptop 10");
                loginPanel.add(txtPassword, "h 40!");

                loginPanel.add(btnLogin, "h 40!, gaptop 25");

                // Footer link
                JButton btnForgot = new JButton("نسيت كلمة المرور؟");
                btnForgot.putClientProperty(FlatClientProperties.STYLE, "" +
                                "borderWidth: 0;" +
                                "focusWidth: 0;" +
                                "background: null;" +
                                "foreground: #1a73e8;");
                loginPanel.add(btnForgot, "center, gaptop 10");

                mainPanel.add(loginPanel);
                add(mainPanel);

                // Action Listener for Login
                btnLogin.addActionListener(e -> handleLogin());

                // Allow Enter key to trigger login
                txtPassword.addActionListener(e -> handleLogin());
        }

        private void handleLogin() {
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "يرجى إدخال اسم المستخدم وكلمة المرور.", "خطأ في الدخول",
                                        JOptionPane.ERROR_MESSAGE);
                        return;
                }

                try {
                        com.clinic.dao.UserDAO userDAO = new com.clinic.dao.UserDAO();
                        com.clinic.dao.UserDAO.User user = userDAO.login(username, password);

                        if (user != null) {
                                com.clinic.util.UserSession.login(user);
                                DashboardForm dashboard = new DashboardForm();
                                dashboard.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                                dashboard.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                                dashboard.setVisible(true);
                                this.dispose();
                        } else {
                                JOptionPane.showMessageDialog(this, "اسم المستخدم أو كلمة المرور غير صحيحة.",
                                                "فشل الدخول",
                                                JOptionPane.ERROR_MESSAGE);
                        }
                } catch (java.sql.SQLException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "خطأ في الاتصال بقاعدة البيانات: " + ex.getMessage(), "خطأ",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }
}
