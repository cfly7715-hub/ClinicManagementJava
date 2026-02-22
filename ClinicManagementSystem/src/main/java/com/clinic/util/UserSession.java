package com.clinic.util;

import com.clinic.dao.UserDAO.User;

public class UserSession {
    private static User currentUser;

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static String getUserRole() {
        return currentUser != null ? currentUser.roleName : "";
    }

    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(getUserRole());
    }

    public static boolean isDoctor() {
        return "Doctor".equalsIgnoreCase(getUserRole());
    }

    public static boolean isReceptionist() {
        return "Receptionist".equalsIgnoreCase(getUserRole());
    }

    public static boolean isAccountant() {
        return "Accountant".equalsIgnoreCase(getUserRole());
    }
}
