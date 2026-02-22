package com.clinic.ui;

import com.clinic.dao.AppointmentDAO;
import com.clinic.dao.InvoiceDAO;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class InvoiceForm extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private InvoiceDAO invoiceDAO;
    private AppointmentDAO appointmentDAO;

    public InvoiceForm() {
        invoiceDAO = new InvoiceDAO();
        appointmentDAO = new AppointmentDAO();
        initUI();
        refreshTable();
        // Force RTL
        setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    private void initUI() {
        setLayout(new MigLayout("fill, insets 20, rtl", "fill", "[][fill][]"));
        putClientProperty(FlatClientProperties.STYLE, "background: @background;");

        JLabel lblTitle = new JLabel("الفواتير والمحاسبة");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +5;");

        String[] columns = { "رقم الفاتورة", "رقم الموعد", "المريض", "المبلغ", "التاريخ" };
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
        JPanel actionBar = new JPanel(new MigLayout("insets 10 0 0 0, rtl", "[]10[]push[]"));
        actionBar.setOpaque(false);

        JButton btnNewInvoice = createActionButton("إصدار فاتورة جديدة", "#1a73e8", "#ffffff");
        JButton btnPrint = createActionButton("طباعة الفاتورة", null, null);

        btnNewInvoice.addActionListener(e -> showInvoiceDialog());
        btnPrint.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "سيتم تنفيذ وظيفة الطباعة لاحقاً باستخدام أدوات تقارير متقدمة."));

        actionBar.add(btnNewInvoice, "h 40!");
        actionBar.add(btnPrint, "h 40!");

        add(lblTitle, "wrap, gapbottom 10");
        add(scrollPane, "grow, wrap");
        add(actionBar, "growx");
    }

    private void refreshTable() {
        try {
            List<InvoiceDAO.Invoice> list = invoiceDAO.getAllInvoices();
            model.setRowCount(0);
            for (InvoiceDAO.Invoice i : list) {
                model.addRow(new Object[] { i.id, i.appointmentId, i.patientName, i.amount, i.date });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showInvoiceDialog() {
        try {
            List<AppointmentDAO.Appointment> appts = appointmentDAO.getAllAppointments();
            // Filter only Completed appointments
            JComboBox<AppointmentDAO.Appointment> apptCombo = new JComboBox<>();
            for (AppointmentDAO.Appointment a : appts) {
                if ("Completed".equalsIgnoreCase(a.status)) {
                    apptCombo.addItem(a);
                }
            }

            if (apptCombo.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "لا يوجد مواعيد مكتملة حالياً لإصدار فواتير لها.");
                return;
            }

            // Renderer for appointment combo
            apptCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof AppointmentDAO.Appointment) {
                        AppointmentDAO.Appointment a = (AppointmentDAO.Appointment) value;
                        setText("موعد #" + a.id + " - " + a.patientName);
                    }
                    return this;
                }
            });

            JTextField amountField = new JTextField("50.0");

            JPanel panel = new JPanel(new MigLayout("wrap 2, fillx, insets 10, rtl", "[right][fill, grow]"));
            panel.add(new JLabel("الموعد المكتمل:"));
            panel.add(apptCombo, "h 35!");
            panel.add(new JLabel("المبلغ:"));
            panel.add(amountField, "h 35!");

            panel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            panel.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

            int result = JOptionPane.showConfirmDialog(this, panel, "إصدار فاتورة", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                AppointmentDAO.Appointment selected = (AppointmentDAO.Appointment) apptCombo.getSelectedItem();
                double amount = Double.parseDouble(amountField.getText());
                if (invoiceDAO.createInvoice(selected.id, amount)) {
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
