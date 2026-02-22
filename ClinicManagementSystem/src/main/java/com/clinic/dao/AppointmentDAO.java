package com.clinic.dao;

import com.clinic.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    public static class Appointment {
        public int id;
        public int patientId;
        public String patientName;
        public int doctorId;
        public String doctorName;
        public String dateTime;
        public String status;

        public Appointment(int id, int patientId, String patientName, int doctorId, String doctorName, String dateTime,
                String status) {
            this.id = id;
            this.patientId = patientId;
            this.patientName = patientName;
            this.doctorId = doctorId;
            this.doctorName = doctorName;
            this.dateTime = dateTime;
            this.status = status;
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.Name as PatientName, d.Name as DoctorName " +
                "FROM Appointments a " +
                "JOIN Patients p ON a.PatientID = p.PatientID " +
                "JOIN Doctors d ON a.DoctorID = d.DoctorID";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Appointment(
                        rs.getInt("AppointmentID"),
                        rs.getInt("PatientID"),
                        rs.getString("PatientName"),
                        rs.getInt("DoctorID"),
                        rs.getString("DoctorName"),
                        rs.getString("AppointmentDateTime"),
                        rs.getString("Status")));
            }
        }
        return list;
    }

    public boolean bookAppointment(int patientId, int doctorId, String dateTime) throws SQLException {
        // SQL Server/MySQL unique constraint will prevent double booking automatically
        // but we can check here for a better user experience if needed.
        String sql = "INSERT INTO Appointments (PatientID, DoctorID, AppointmentDateTime, Status) VALUES (?, ?, ?, 'Booked')";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);
            pstmt.setString(3, dateTime);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE Appointments SET Status=? WHERE AppointmentID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        }
    }
}
