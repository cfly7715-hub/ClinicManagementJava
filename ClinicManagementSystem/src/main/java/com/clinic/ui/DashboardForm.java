package com.clinic.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class DashboardForm extends JFrame {

    private JPanel contentArea;

    public DashboardForm() {
        initUI();
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private void initUI() {
        setTitle("نظام إدارة العيادة - لوحة التحكّم");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen
        setMinimumSize(new Dimension(1000, 700));

        // Main Layout: [Sidebar | [Header / Content]]
        // Note: With RTL, the first column [250!] will be on the right.
        JPanel mainLayout = new JPanel(new MigLayout("fill, insets 0, rtl", "[250!]0[fill]", "[fill]"));

        // 1. Sidebar
        JPanel sidebar = createSidebar();

        // 2. Right Side (Header + Content) - Will be on the left in RTL
        JPanel rightSide = new JPanel(new MigLayout("wrap, fill, insets 0, rtl", "fill", "[60!]0[fill]"));

        JPanel header = createHeader();
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UIManager.getColor("Panel.background"));

        // Default Content
        contentArea.add(new JLabel("مرحباً بك في لوحة تحكم العيادة", SwingConstants.CENTER));

        rightSide.add(header);
        rightSide.add(contentArea);

        mainLayout.add(sidebar);
        mainLayout.add(rightSide);

        add(mainLayout);
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel(new MigLayout("wrap, fillx, insets 20 15 20 15, rtl", "fill"));
        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "background: darken(@background, 5%);");

        // Clinic Logo/Name
        JLabel logoLabel = new JLabel("د. عيادة");
        logoLabel.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +12;" +
                "foreground: #1a73e8;");
        panel.add(logoLabel, "center, gapbottom 30");

        // RBAC Navigation Buttons
        panel.add(createMenuButton("لوحة التحكم", "Dashboard", true), "h 45!");

        // Permissions Check
        if (com.clinic.util.UserSession.isAdmin() || com.clinic.util.UserSession.isDoctor()
                || com.clinic.util.UserSession.isReceptionist()) {
            panel.add(createMenuButton("المرضى", "Patients", false), "h 45!, gaptop 10");
        }

        if (com.clinic.util.UserSession.isAdmin()) {
            panel.add(createMenuButton("الأطباء", "Doctors", false), "h 45!, gaptop 10");
        }

        if (com.clinic.util.UserSession.isAdmin() || com.clinic.util.UserSession.isDoctor()
                || com.clinic.util.UserSession.isReceptionist()) {
            panel.add(createMenuButton("المواعيد", "Appointments", false), "h 45!, gaptop 10");
        }

        if (com.clinic.util.UserSession.isAdmin() || com.clinic.util.UserSession.isAccountant()) {
            panel.add(createMenuButton("المحاسبة", "Billing", false), "h 45!, gaptop 10");
        }

        panel.add(new Box.Filler(new Dimension(0, 0), new Dimension(0, 0), new Dimension(0, 32767)), "push");

        // Logout
        JButton btnLogout = createMenuButton("تسجيل الخروج", "Logout", false);
        btnLogout.putClientProperty(FlatClientProperties.STYLE, "foreground: #d32f2f;");
        btnLogout.addActionListener(e -> {
            com.clinic.util.UserSession.logout();
            LoginForm login = new LoginForm();
            login.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            login.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            login.setVisible(true);
            this.dispose();
        });
        panel.add(btnLogout, "h 45!");

        return panel;
    }

    private JButton createMenuButton(String arabicText, String menuKey, boolean active) {
        JButton btn = new JButton(arabicText);
        btn.setHorizontalAlignment(SwingConstants.LEADING);

        String style = "arc: 12; borderWidth: 0; focusWidth: 0; margin: 0 15 0 15;";
        if (active) {
            style += "background: #e8f0fe; foreground: #1a73e8; font: bold;";
        } else {
            style += "background: null; foreground: mix(@foreground, @background, 70%);";
        }

        btn.putClientProperty(FlatClientProperties.STYLE, style);

        // Add action logic for menu buttons
        btn.addActionListener(e -> handleMenuNavigation(arabicText, menuKey));

        return btn;
    }

    private void handleMenuNavigation(String arabicTitle, String menu) {
        contentArea.removeAll();
        lblTitle.setText(arabicTitle);

        switch (menu) {
            case "Dashboard":
                contentArea.add(new JLabel("مرحباً بك مجدداً، " + com.clinic.util.UserSession.getCurrentUser().username,
                        SwingConstants.CENTER));
                break;
            case "Patients":
                contentArea.add(new PatientForm());
                break;
            case "Doctors":
                contentArea.add(new DoctorForm());
                break;
            case "Appointments":
                contentArea.add(new AppointmentForm());
                break;
            case "Billing":
                contentArea.add(new InvoiceForm());
                break;
        }

        contentArea.revalidate();
        contentArea.repaint();
        // Ensure new form is also RTL
        contentArea.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private JLabel lblTitle;

    private JPanel createHeader() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 0 20 0 20, rtl", "[fill]push[right]"));
        panel.putClientProperty(FlatClientProperties.STYLE, "background: @background; border: 0,0,1,0, @border;");

        lblTitle = new JLabel("نظرة عامة على النظام");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +2;");

        JPanel userPanel = new JPanel(new MigLayout("insets 0, rtl", "[]10[]"));
        userPanel.setOpaque(false);

        JLabel userAvatar = new JLabel("👤");

        String role = com.clinic.util.UserSession.getUserRole();
        String arRole = role;
        if ("Admin".equals(role))
            arRole = "مدير";
        else if ("Doctor".equals(role))
            arRole = "طبيب";
        else if ("Receptionist".equals(role))
            arRole = "استقبال";
        else if ("Accountant".equals(role))
            arRole = "محاسب";

        String displayName = com.clinic.util.UserSession.getCurrentUser() != null
                ? com.clinic.util.UserSession.getCurrentUser().username + " (" + arRole + ")"
                : "مستخدم";
        JLabel userNameArr = new JLabel(displayName);
        userNameArr.putClientProperty(FlatClientProperties.STYLE, "font: bold;");

        userPanel.add(userAvatar);
        userPanel.add(userNameArr);

        panel.add(lblTitle);
        panel.add(userPanel);

        return panel;
    }
}
