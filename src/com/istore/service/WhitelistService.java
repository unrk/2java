package com.istore.service;

import com.istore.dao.WhitelistDAO;
import com.istore.model.User;
import com.istore.model.WhitelistedEmail;
import com.istore.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * Handles the email whitelist - the gatekeeper for new registrations.
 * If your email isn't on the list, you can't create an account.
 * Only admins can mess with this.
 */
public class WhitelistService {
    
    private final WhitelistDAO whitelistDAO;
    
    public WhitelistService() {
        this.whitelistDAO = new WhitelistDAO();
    }
    
    // Add an email to the whitelist (admin only)
    public WhitelistedEmail addToWhitelist(User currentUser, String email) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can whitelist emails.");
        }
        
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Invalid email format.");
        }
        
        try {
            if (whitelistDAO.isWhitelisted(email)) {
                throw new ServiceException("This email is already whitelisted.");
            }
            
            return whitelistDAO.add(email, currentUser.getId());
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Get all whitelisted emails (admin only)
    public List<WhitelistedEmail> getWhitelist(User currentUser) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can view the whitelist.");
        }
        
        try {
            return whitelistDAO.findAll();
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving whitelist: " + e.getMessage());
        }
    }
    
    // Remove an email from the whitelist (admin only)
    public void removeFromWhitelist(User currentUser, String email) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can modify the whitelist.");
        }
        
        try {
            if (!whitelistDAO.remove(email)) {
                throw new ServiceException("Email was not found in whitelist.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Quick check if an email is on the list
    public boolean isWhitelisted(String email) throws ServiceException {
        try {
            return whitelistDAO.isWhitelisted(email);
        } catch (SQLException e) {
            throw new ServiceException("Error checking whitelist: " + e.getMessage());
        }
    }
    
    // Custom exception for whitelist errors
    public static class ServiceException extends Exception {
        public ServiceException(String message) {
            super(message);
        }
    }
}
