package com.istore.service;

import com.istore.dao.UserDAO;
import com.istore.model.Role;
import com.istore.model.User;
import com.istore.util.PasswordUtil;
import com.istore.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * User management stuff - updating profiles, changing passwords, deleting accounts.
 * Makes sure people can only mess with their own account (unless they're admin).
 */
public class UserService {
    
    private final UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    // Get the full list of users
    public List<User> getAllUsers() throws ServiceException {
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving users: " + e.getMessage());
        }
    }
    
    // Find a specific user by their ID
    public Optional<User> getUserById(int id) throws ServiceException {
        try {
            return userDAO.findById(id);
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving user: " + e.getMessage());
        }
    }
    
    // Find a user by their email address
    public Optional<User> getUserByEmail(String email) throws ServiceException {
        try {
            return userDAO.findByEmail(email);
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving user: " + e.getMessage());
        }
    }
    
    // Update someone's profile - you can only edit your own unless you're admin
    public User updateUser(User currentUser, int targetUserId, String newEmail, String newPseudo, Role newRole) 
            throws ServiceException {
        
        // Make sure they're allowed to do this
        if (!currentUser.isAdmin() && currentUser.getId() != targetUserId) {
            throw new ServiceException("You can only update your own profile.");
        }
        
        try {
            Optional<User> targetOpt = userDAO.findById(targetUserId);
            if (targetOpt.isEmpty()) {
                throw new ServiceException("User not found.");
            }
            
            User target = targetOpt.get();
            
            // Update email if they gave us a new one
            if (newEmail != null && !newEmail.trim().isEmpty()) {
                if (!ValidationUtil.isValidEmail(newEmail)) {
                    throw new ServiceException("Invalid email format.");
                }
                
                // Make sure nobody else is using that email
                Optional<User> existingUser = userDAO.findByEmail(newEmail);
                if (existingUser.isPresent() && existingUser.get().getId() != targetUserId) {
                    throw new ServiceException("Email is already in use by another account.");
                }
                
                target.setEmail(newEmail.trim().toLowerCase());
            }
            
            // Update display name if provided
            if (newPseudo != null && !newPseudo.trim().isEmpty()) {
                if (!ValidationUtil.isValidPseudo(newPseudo)) {
                    throw new ServiceException("Display name must be between 2 and 50 characters.");
                }
                target.setPseudo(newPseudo.trim());
            }
            
            // Role changes are admin-only
            if (newRole != null && currentUser.isAdmin()) {
                target.setRole(newRole);
            }
            
            if (userDAO.updateProfile(target)) {
                return target;
            } else {
                throw new ServiceException("Failed to update user.");
            }
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Change password - requires knowing the old one (unless admin is resetting it)
    public void changePassword(User currentUser, int targetUserId, String currentPassword, String newPassword) 
            throws ServiceException {
        
        // Authorization check
        if (!currentUser.isAdmin() && currentUser.getId() != targetUserId) {
            throw new ServiceException("You can only change your own password.");
        }
        
        try {
            Optional<User> targetOpt = userDAO.findById(targetUserId);
            if (targetOpt.isEmpty()) {
                throw new ServiceException("User not found.");
            }
            
            User target = targetOpt.get();
            
            // If you're changing your own password, gotta prove you know the old one
            if (!currentUser.isAdmin() || currentUser.getId() == targetUserId) {
                if (currentPassword == null || currentPassword.isEmpty()) {
                    throw new ServiceException("Current password is required.");
                }
                if (!PasswordUtil.verifyPassword(currentPassword, target.getPasswordHash(), target.getSalt())) {
                    throw new ServiceException("Current password is incorrect.");
                }
            }
            
            // Make sure the new password is strong enough
            if (!PasswordUtil.isValidPassword(newPassword)) {
                throw new ServiceException(PasswordUtil.getPasswordRequirements());
            }
            
            // Hash it up and save
            String newSalt = PasswordUtil.generateSalt();
            String newHash = PasswordUtil.hashPassword(newPassword, newSalt);
            
            target.setSalt(newSalt);
            target.setPasswordHash(newHash);
            
            if (!userDAO.update(target)) {
                throw new ServiceException("Failed to update password.");
            }
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Delete an account - can only delete yourself unless you're admin
    public void deleteUser(User currentUser, int targetUserId) throws ServiceException {
        if (!currentUser.isAdmin() && currentUser.getId() != targetUserId) {
            throw new ServiceException("You can only delete your own account.");
        }
        
        try {
            if (!userDAO.delete(targetUserId)) {
                throw new ServiceException("User not found or could not be deleted.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Custom exception for when things go wrong
    public static class ServiceException extends Exception {
        public ServiceException(String message) {
            super(message);
        }
    }
}
