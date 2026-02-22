package com.clinic.dao;

import com.clinic.db.DatabaseConnection;
import com.clinic.util.PasswordHasher;
import java.sql.*;

public class UserDAO {

    public static class User {
        public int userId;
        public String username;
        public String roleName;

        public User(int userId, String username, String roleName) {
            this.userId = userId;
            this.username = username;
            this.roleName = roleName;
        }
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT u.UserID, u.Username, u.PasswordHash, r.RoleName " +
                "FROM Users u " +
                "JOIN Roles r ON u.RoleID = r.RoleID " +
                "WHERE u.Username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("PasswordHash");
                    if (PasswordHasher.checkPassword(password, storedHash)) {
                        return new User(
                                rs.getInt("UserID"),
                                rs.getString("Username"),
                                rs.getString("RoleName"));
                    }
                }
            }
        }
        return null; // Login failed
    }

    public boolean createUser(String username, String password, int roleId) throws SQLException {
        String sql = "INSERT INTO Users (Username, PasswordHash, RoleID) VALUES (?, ?, ?)";
        String hashedPassword = PasswordHasher.hashPassword(password);

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setInt(3, roleId);

            return pstmt.executeUpdate() > 0;
        }
    }
}
