package com.istore.util;

import java.util.regex.Pattern;

/**
 * Helper class to validate user input before we use it.
 * Better to catch bad input early than deal with database errors later!
 */
public class ValidationUtil {
    
    // Regex pattern for checking emails - covers most common formats
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    /**
     * Checks if an email looks legit (has @ symbol, domain, etc.)
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Checks if a display name is reasonable - not too short, not too long.
     */
    public static boolean isValidPseudo(String pseudo) {
        if (pseudo == null || pseudo.trim().isEmpty()) {
            return false;
        }
        String trimmed = pseudo.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50;
    }
    
    /**
     * Validates store names - gotta be between 2 and 100 chars.
     */
    public static boolean isValidStoreName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }
    
    /**
     * Checks item names - pretty flexible, just needs to exist.
     */
    public static boolean isValidItemName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmed = name.trim();
        return trimmed.length() >= 1 && trimmed.length() <= 200;
    }
    
    /**
     * Prices can't be negative (that would be weird).
     */
    public static boolean isValidPrice(double price) {
        return price >= 0;
    }
    
    /**
     * Can't have negative items in stock obviously.
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity >= 0;
    }
    
    /**
     * Cleans up input by trimming whitespace. Returns empty string if null.
     */
    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }
}
