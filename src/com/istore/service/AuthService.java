package com.istore.service;

import com.istore.dao.UserDAO;
import com.istore.dao.WhitelistDAO;
import com.istore.model.Role;
import com.istore.model.User;
import com.istore.util.PasswordUtil;
import com.istore.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Handles login and registration - the gateway to our app.
 * Makes sure only authorized people can get in.
 */
public class AuthService {
    
    private final UserDAO userDAO;
    private final WhitelistDAO whitelistDAO;
    
    public AuthService() {
        this.userDAO = new UserDAO();
        this.whitelistDAO = new WhitelistDAO();
    }
    
    /**
     * Tries to log a user in with their email and password.
     * Returns the user if successful, throws an exception if not.
     */
    public User login(String email, String password) throws AuthenticationException {
        // Quick sanity checks first
        if (!ValidationUtil.isValidEmail(email)) {
            throw new AuthenticationException("That doesn't look like a valid email.");
        }
        
        if (password == null || password.isEmpty()) {
            throw new AuthenticationException("You need to enter a password.");
        }
        
        try {
            Optional<User> userOpt = userDAO.findByEmail(email.trim());
            
            // Don't tell them if the email exists or not (security thing)
            if (userOpt.isEmpty()) {
                throw new AuthenticationException("Invalid email or password.");
            }
            
            User user = userOpt.get();
            
            // Check if the password matches
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash(), user.getSalt())) {
                throw new AuthenticationException("Invalid email or password.");
            }
            
            return user;
            
        } catch (SQLException e) {
            throw new AuthenticationException("Database hiccup during login: " + e.getMessage());
        }
    }
    
    /**
     * Creates a new account. The email has to be whitelisted first by an admin.
     */
    public User register(String email, String pseudo, String password) throws RegistrationException {
        // Validate everything before we try to create the account
        if (!ValidationUtil.isValidEmail(email)) {
            throw new RegistrationException("Please enter a valid email address.");
        }
        
        if (!ValidationUtil.isValidPseudo(pseudo)) {
            throw new RegistrationException("Display name should be between 2 and 50 characters.");
        }
        
        if (!PasswordUtil.isValidPassword(password)) {
            throw new RegistrationException(PasswordUtil.getPasswordRequirements());
        }
        
        try {
            // Check if they're allowed to register
            if (!whitelistDAO.isWhitelisted(email)) {
                throw new RegistrationException("This email isn't authorized to register. Ask an admin to whitelist it.");
            }
            
            // Make sure nobody else has this email
            if (userDAO.emailExists(email)) {
                throw new RegistrationException("Someone already has an account with this email.");
            }
            
            // All good! Let's create the account
            String salt = PasswordUtil.generateSalt();
            String hashedPassword = PasswordUtil.hashPassword(password, salt);
            
            // First person to register becomes admin (chicken and egg problem solved)
            Role role = userDAO.getUserCount() == 0 ? Role.ADMIN : Role.EMPLOYEE;
            
            User user = new User(email.trim().toLowerCase(), pseudo.trim(), hashedPassword, salt, role);
            return userDAO.create(user);
            
        } catch (SQLException e) {
            throw new RegistrationException("Database error during registration: " + e.getMessage());
        }
    }
    
    // Custom exception for login failures
    public static class AuthenticationException extends Exception {
        public AuthenticationException(String message) {
            super(message);
        }
    }
    
    // Custom exception for registration failures
    public static class RegistrationException extends Exception {
        public RegistrationException(String message) {
            super(message);
        }
    }
}
