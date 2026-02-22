package com.clinic.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Standard SQL Server Authentication (Most reliable way)
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=ClinicDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "YourPassword123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQL Server JDBC Driver not found. Please ensure mssql-jdbc is in the classpath.",
                    e);
        } catch (SQLException e) {
            // Provide more specific context
            if (e.getMessage().contains("database") && e.getMessage().contains("not exist")) {
                throw new SQLException("The database 'ClinicDB' does not exist. Please create it first in SSMS.", e);
            }
            throw e;
        }
    }
}
