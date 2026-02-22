package com.clinic.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {
    // Hash a password using BCrypt
    public static String hashPassword(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    // Check a password against a hash
    public static boolean checkPassword(String plainTextPassword, String hashedBycryptPassword) {
        return BCrypt.checkpw(plainTextPassword, hashedBycryptPassword);
    }
}
