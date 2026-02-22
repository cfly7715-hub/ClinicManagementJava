package com.clinic.ui;

import com.clinic.dao.DoctorDAO;
import com.clinic.util.UserSession;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DoctorForm extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private DoctorDAO doctorDAO;

    public DoctorForm() {
        doctorDAO = new DoctorDAO();
        initUI();
        refreshTable();
        // Force RTL
        setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private void initUI() {
        setLayout(new MigLayout("fill, insets 20, rtl", "fill", "[][fill][]"));
        putClientProperty(FlatClientProperties.STYLE, "background: @background;");

        JLabel lblTitle = new JLabel("إدارة الأطباء");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +5;");

        // Table
        String[] columns = { "المعرف", "الاسم", "التخصص", "الراتب" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(35);
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold; height: 40;");

        // Align table text to the right
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Actions
        JPanel actionBar = new JPanel(new MigLayout("insets 10 0 0 0, rtl", "[]10[]10[]push[]"));
        actionBar.setOpaque(false);

        JButton btnAdd = createActionButton("إضافة طبيب", "#1a73e8", "#ffffff");
        JButton btnEdit = createActionButton("تعديل", null, null);
        JButton btnDelete = createActionButton("حذف", "#d32f2f", "#ffffff");

        // RBAC: Only Admin can add/edit/delete doctors
        boolean isAdmin = UserSession.isAdmin();
        btnAdd.setEnabled(isAdmin);
        btnEdit.setEnabled(isAdmin);
        btnDelete.setEnabled(isAdmin);

        btnAdd.addActionListener(e -> showDoctorDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) model.getValueAt(row, 0);
                String name = (String) model.getValueAt(row, 1);
                String spec = (String) model.getValueAt(row, 2);
                double salary = (double) model.getValueAt(row, 3);
                showDoctorDialog(new DoctorDAO.Doctor(id, name, spec, salary));
            }
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) model.getValueAt(row, 0);
                if (JOptionPane.showConfirmDialog(this, "هل تريد حذف هذا الطبيب؟", "تأكيد",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try {
                        if (doctorDAO.deleteDoctor(id))
                            refreshTable();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
                    }
                }
            }
        });

        actionBar.add(btnAdd, "h 40!");
        actionBar.add(btnEdit, "h 40!");
        actionBar.add(btnDelete, "h 40!");

        add(lblTitle, "wrap, gapbottom 10");
        add(scrollPane, "grow, wrap");
        add(actionBar, "growx");
    }

    private void refreshTable() {
        try {
            List<DoctorDAO.Doctor> doctors = doctorDAO.getAllDoctors();
            model.setRowCount(0);
            for (DoctorDAO.Doctor d : doctors) {
                model.addRow(new Object[] { d.doctorId, d.name, d.specialization, d.salary });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showDoctorDialog(DoctorDAO.Doctor doctor) {
        JTextField nameField = new JTextField(doctor != null ? doctor.name : "");
        JTextField specField = new JTextField(doctor != null ? doctor.specialization : "");
        JTextField salaryField = new JTextField(doctor != null ? String.valueOf(doctor.salary) : "0.0");

        JPanel panel = new JPanel(new MigLayout("wrap 2, fillx, insets 10, rtl", "[right][fill, grow]"));
        panel.add(new JLabel("الاسم:"));
        panel.add(nameField, "h 35!");
        panel.add(new JLabel("التخصص:"));
        panel.add(specField, "h 35!");
        panel.add(new JLabel("الراتب:"));
        panel.add(salaryField, "h 35!");

        panel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        panel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        int result = JOptionPane.showConfirmDialog(this, panel, doctor == null ? "إضافة طبيب" : "تعديل طبيب",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double salary = Double.parseDouble(salaryField.getText());
                if (doctor == null) {
                    doctorDAO.addDoctor(nameField.getText(), specField.getText(), salary);
                } else {
                    doctorDAO.updateDoctor(doctor.doctorId, nameField.getText(), specField.getText(), salary);
                }
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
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
