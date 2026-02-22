package com.clinic.ui;

import com.clinic.dao.PatientDAO;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PatientForm extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private PatientDAO patientDAO;

    public PatientForm() {
        patientDAO = new PatientDAO();
        initUI();
        refreshTable();
        // Force RTL
        setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private void initUI() {
        setLayout(new MigLayout("fill, insets 20, rtl", "fill", "[][fill][]"));
        putClientProperty(FlatClientProperties.STYLE, "background: @background;");

        // 1. Top Bar (Search and Title)
        JPanel topBar = new JPanel(new MigLayout("fill, insets 0, rtl", "[fill]push[]"));
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("إدارة المرضى");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +5;");

        JTextField txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ابحث عن المرضى...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12; showClearButton: true;");
        txtSearch.addActionListener(e -> searchPatients(txtSearch.getText()));

        topBar.add(lblTitle);
        topBar.add(txtSearch, "w 250!");

        // 2. Table Area
        String[] columns = { "المعرف", "الاسم", "رقم الهاتف", "تاريخ الميلاد", "الجنس" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold; height: 40;");
        // Align table text to the right
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // 3. Action Buttons
        JPanel actionBar = new JPanel(new MigLayout("insets 10 0 0 0, rtl", "[]10[]10[]push[]"));
        actionBar.setOpaque(false);

        JButton btnAdd = createActionButton("إضافة مريض", "#1a73e8", "#ffffff");
        JButton btnEdit = createActionButton("تعديل", null, null);
        JButton btnDelete = createActionButton("حذف", "#d32f2f", "#ffffff");

        btnAdd.addActionListener(e -> showPatientDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(model.getValueAt(row, 0).toString());
                String name = model.getValueAt(row, 1).toString();
                String phone = model.getValueAt(row, 2).toString();
                String dob = model.getValueAt(row, 3).toString();
                String gender = model.getValueAt(row, 4).toString();
                showPatientDialog(new PatientDAO.Patient(id, name, phone, dob, gender));
            } else {
                JOptionPane.showMessageDialog(this, "يرجى اختيار مريض لتعديله.");
            }
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(model.getValueAt(row, 0).toString());
                if (JOptionPane.showConfirmDialog(this, "هل أنت متأكد من حذف هذا المريض؟", "تأكيد",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try {
                        if (patientDAO.deletePatient(id))
                            refreshTable();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "خطأ في حذف المريض: " + ex.getMessage());
                    }
                }
            }
        });

        actionBar.add(btnAdd, "h 40!");
        actionBar.add(btnEdit, "h 40!");
        actionBar.add(btnDelete, "h 40!");

        add(topBar, "wrap");
        add(scrollPane, "grow, wrap");
        add(actionBar, "growx");
    }

    private void refreshTable() {
        try {
            List<PatientDAO.Patient> patients = patientDAO.getAllPatients();
            model.setRowCount(0);
            for (PatientDAO.Patient p : patients) {
                String gender = "Male".equalsIgnoreCase(p.gender) ? "ذكر" : "أنثى";
                model.addRow(new Object[] { p.patientId, p.name, p.phone, p.dob, gender });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void searchPatients(String query) {
        try {
            List<PatientDAO.Patient> patients = patientDAO.searchPatients(query);
            model.setRowCount(0);
            for (PatientDAO.Patient p : patients) {
                String gender = "Male".equalsIgnoreCase(p.gender) ? "ذكر" : "أنثى";
                model.addRow(new Object[] { p.patientId, p.name, p.phone, p.dob, gender });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showPatientDialog(PatientDAO.Patient patient) {
        JTextField nameField = new JTextField(patient != null ? patient.name : "");
        JTextField phoneField = new JTextField(patient != null ? patient.phone : "");
        JTextField dobField = new JTextField(patient != null ? patient.dob : "YYYY-MM-DD");

        String[] genderOptions = { "ذكر", "أنثى" };
        JComboBox<String> genderBox = new JComboBox<>(genderOptions);
        if (patient != null) {
            genderBox.setSelectedItem("Male".equalsIgnoreCase(patient.gender) ? "ذكر" : "أنثى");
        }

        JPanel panel = new JPanel(new MigLayout("wrap 2, fillx, insets 10, rtl", "[right][fill, grow]"));
        panel.add(new JLabel("الاسم:"));
        panel.add(nameField, "h 35!");
        panel.add(new JLabel("رقم الهاتف:"));
        panel.add(phoneField, "h 35!");
        panel.add(new JLabel("تاريخ الميلاد:"));
        panel.add(dobField, "h 35!");
        panel.add(new JLabel("الجنس:"));
        panel.add(genderBox, "h 35!");

        panel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        panel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        int result = JOptionPane.showConfirmDialog(this, panel, patient == null ? "إضافة مريض" : "تعديل مريض",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String gender = "ذكر".equals(genderBox.getSelectedItem()) ? "Male" : "Female";
                if (patient == null) {
                    patientDAO.addPatient(nameField.getText(), phoneField.getText(), dobField.getText(), gender);
                } else {
                    patientDAO.updatePatient(patient.patientId, nameField.getText(), phoneField.getText(),
                            dobField.getText(), gender);
                }
                refreshTable();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "خطأ في حفظ بيانات المريض: " + ex.getMessage());
            }
        }
    }

    private JButton createActionButton(String text, String bg, String fg) {
        JButton btn = new JButton(text);
        String style = "arc: 10; font: bold;";
        if (bg != null)
            style += "background: " + bg + ";";
        if (fg != null)
            style += "foreground: " + fg + ";";

        btn.putClientProperty(FlatClientProperties.STYLE, style);
        return btn;
    }
}
