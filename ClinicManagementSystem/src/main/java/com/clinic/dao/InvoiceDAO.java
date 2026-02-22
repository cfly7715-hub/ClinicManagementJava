package com.clinic.dao;

import com.clinic.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public static class Invoice {
        public int id;
        public int appointmentId;
        public String patientName;
        public double amount;
        public String date;

        public Invoice(int id, int appointmentId, String patientName, double amount, String date) {
            this.id = id;
            this.appointmentId = appointmentId;
            this.patientName = patientName;
            this.amount = amount;
            this.date = date;
        }
    }

    public List<Invoice> getAllInvoices() throws SQLException {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.*, p.Name as PatientName " +
                "FROM Invoices i " +
                "JOIN Appointments a ON i.AppointmentID = a.AppointmentID " +
                "JOIN Patients p ON a.PatientID = p.PatientID";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Invoice(
                        rs.getInt("InvoiceID"),
                        rs.getInt("AppointmentID"),
                        rs.getString("PatientName"),
                        rs.getDouble("Amount"),
                        rs.getString("InvoiceDate")));
            }
        }
        return list;
    }

    public boolean createInvoice(int appointmentId, double amount) throws SQLException {
        String sql = "INSERT INTO Invoices (AppointmentID, Amount) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            pstmt.setDouble(2, amount);
            return pstmt.executeUpdate() > 0;
        }
    }
}
