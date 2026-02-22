package com.clinic.dao;

import com.clinic.db.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public static class Doctor {
        public int doctorId;
        public String name;
        public String specialization;
        public double salary;

        public Doctor(int doctorId, String name, String specialization, double salary) {
            this.doctorId = doctorId;
            this.name = name;
            this.specialization = specialization;
            this.salary = salary;
        }

        @Override
        public String toString() {
            return name + " (" + specialization + ")";
        }
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM Doctors";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                doctors.add(new Doctor(
                        rs.getInt("DoctorID"),
                        rs.getString("Name"),
                        rs.getString("Specialization"),
                        rs.getDouble("Salary")));
            }
        }
        return doctors;
    }

    public boolean addDoctor(String name, String specialization, double salary) throws SQLException {
        String sql = "INSERT INTO Doctors (Name, Specialization, Salary) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, specialization);
            pstmt.setDouble(3, salary);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateDoctor(int id, String name, String specialization, double salary) throws SQLException {
        String sql = "UPDATE Doctors SET Name=?, Specialization=?, Salary=? WHERE DoctorID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, specialization);
            pstmt.setDouble(3, salary);
            pstmt.setInt(4, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteDoctor(int id) throws SQLException {
        String sql = "DELETE FROM Doctors WHERE DoctorID=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }
}
