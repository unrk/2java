package com.istore.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Helper class for all things password-related.
 * We hash passwords with SHA-256 + salt so we never store them in plain text.
 * (That would be a huge security no-no!)
 */
public class PasswordUtil {
    
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    
    /**
     * Creates a random salt - basically random bytes that make each password hash unique.
     * Even if two users have the same password, their hashes will be different.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Takes a plain password and turns it into a hash that's safe to store.
     * Uses the salt to make it extra secure.
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Something's wrong with the hashing algorithm: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if a password matches what we have stored.
     * We hash the input with the same salt and see if they match.
     */
    public static boolean verifyPassword(String password, String storedHash, String salt) {
        String computedHash = hashPassword(password, salt);
        return computedHash.equals(storedHash);
    }
    
    /**
     * Makes sure the password isn't too weak.
     * Right now we just check length, but you could add more rules here.
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        return true;
    }
    
    /**
     * Returns a friendly message explaining what we need in a password.
     */
    public static String getPasswordRequirements() {
        return "Password must be at least 6 characters long.";
    }
}
