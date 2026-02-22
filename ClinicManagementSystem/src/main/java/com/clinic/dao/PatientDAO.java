package com.clinic.dao;

import com.clinic.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public static class Patient {
        public int patientId;
        public String name;
        public String phone;
        public String dob;
        public String gender;

        public Patient(int patientId, String name, String phone, String dob, String gender) {
            this.patientId = patientId;
            this.name = name;
            this.phone = phone;
            this.dob = dob;
            this.gender = gender;
        }
    }

    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM Patients";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                patients.add(new Patient(
                        rs.getInt("PatientID"),
                        rs.getString("Name"),
                        rs.getString("Phone"),
                        rs.getString("DateOfBirth"),
                        rs.getString("Gender")));
            }
        }
        return patients;
    }

    public boolean addPatient(String name, String phone, String dob, String gender) throws SQLException {
        String sql = "INSERT INTO Patients (Name, Phone, DateOfBirth, Gender) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, dob);
            pstmt.setString(4, gender);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updatePatient(int id, String name, String phone, String dob, String gender) throws SQLException {
        String sql = "UPDATE Patients SET Name=?, Phone=?, DateOfBirth=?, Gender=? WHERE PatientID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, dob);
            pstmt.setString(4, gender);
            pstmt.setInt(5, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deletePatient(int id) throws SQLException {
        String sql = "DELETE FROM Patients WHERE PatientID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Patient> searchPatients(String query) throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM Patients WHERE Name LIKE ? OR Phone LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + query + "%");
            pstmt.setString(2, "%" + query + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    patients.add(new Patient(
                            rs.getInt("PatientID"),
                            rs.getString("Name"),
                            rs.getString("Phone"),
                            rs.getString("DateOfBirth"),
                            rs.getString("Gender")));
                }
            }
        }
        return patients;
    }
}
