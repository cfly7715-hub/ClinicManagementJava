package com.clinic.ui;

import com.clinic.dao.AppointmentDAO;
import com.clinic.dao.DoctorDAO;
import com.clinic.dao.PatientDAO;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AppointmentForm extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;

    public AppointmentForm() {
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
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

        JLabel lblTitle = new JLabel("المواعيد");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +5;");

        String[] columns = { "المعرف", "المريض", "الطبيب", "التاريخ/الوقت", "الحالة" };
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
        JPanel actionBar = new JPanel(new MigLayout("insets 10 0 0 0, rtl", "[]10[]10[]"));
        actionBar.setOpaque(false);

        JButton btnBook = createActionButton("حجز موعد", "#1a73e8", "#ffffff");
        JButton btnComplete = createActionButton("تم الإكمال", "#2e7d32", "#ffffff");
        JButton btnCancel = createActionButton("إلغاء", "#d32f2f", "#ffffff");

        btnBook.addActionListener(e -> showBookingDialog());
        btnComplete.addActionListener(e -> updateStatus("Completed"));
        btnCancel.addActionListener(e -> updateStatus("Cancelled"));

        actionBar.add(btnBook, "h 40!");
        actionBar.add(btnComplete, "h 40!");
        actionBar.add(btnCancel, "h 40!");

        add(lblTitle, "wrap, gapbottom 10");
        add(scrollPane, "grow, wrap");
        add(actionBar, "growx");
    }

    private void refreshTable() {
        try {
            List<AppointmentDAO.Appointment> list = appointmentDAO.getAllAppointments();
            model.setRowCount(0);
            for (AppointmentDAO.Appointment a : list) {
                String statusAr = a.status;
                if ("Scheduled".equalsIgnoreCase(a.status))
                    statusAr = "مجدول";
                else if ("Completed".equalsIgnoreCase(a.status))
                    statusAr = "مكتمل";
                else if ("Cancelled".equalsIgnoreCase(a.status))
                    statusAr = "ملغي";

                model.addRow(new Object[] { a.id, a.patientName, a.doctorName, a.dateTime, statusAr });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) model.getValueAt(row, 0);
            try {
                if (appointmentDAO.updateStatus(id, status)) {
                    refreshTable();
                    if ("Completed".equals(status)) {
                        JOptionPane.showMessageDialog(this,
                                "تم إكمال الموعد. يرجى إصدار فاتورة من قسم المحاسبة.");
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
            }
        }
    }

    private void showBookingDialog() {
        try {
            List<PatientDAO.Patient> patients = patientDAO.getAllPatients();
            List<DoctorDAO.Doctor> doctors = doctorDAO.getAllDoctors();

            JComboBox<PatientDAO.Patient> patientCombo = new JComboBox<>(patients.toArray(new PatientDAO.Patient[0]));
            JComboBox<DoctorDAO.Doctor> doctorCombo = new JComboBox<>(doctors.toArray(new DoctorDAO.Doctor[0]));
            JTextField dateTimeField = new JTextField("2026-02-22 10:00:00");

            // Custom renderer for Patient combo to show Name
            patientCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof PatientDAO.Patient)
                        setText(((PatientDAO.Patient) value).name);
                    return this;
                }
            });

            JPanel panel = new JPanel(new MigLayout("wrap 2, fillx, insets 10, rtl", "[right][fill, grow]"));
            panel.add(new JLabel("المريض:"));
            panel.add(patientCombo, "h 35!");
            panel.add(new JLabel("الطبيب:"));
            panel.add(doctorCombo, "h 35!");
            panel.add(new JLabel("التاريخ والوقت:"));
            panel.add(dateTimeField, "h 35!");

            panel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            panel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

            int result = JOptionPane.showConfirmDialog(this, panel, "حجز موعد جديد", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                PatientDAO.Patient p = (PatientDAO.Patient) patientCombo.getSelectedItem();
                DoctorDAO.Doctor d = (DoctorDAO.Doctor) doctorCombo.getSelectedItem();
                if (appointmentDAO.bookAppointment(p.patientId, d.doctorId, dateTimeField.getText())) {
                    refreshTable();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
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
