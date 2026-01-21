package com.istore.dao;

import com.istore.database.DatabaseManager;
import com.istore.model.WhitelistedEmail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Manages the email whitelist - the list of emails that are allowed to register.
 * Only admins can add/remove emails from this list.
 */
public class WhitelistDAO {
    
    private final DatabaseManager dbManager;
    
    public WhitelistDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }
    
    // Add an email to the whitelist (admin-only action)
    public WhitelistedEmail add(String email, Integer addedBy) throws SQLException {
        String sql = "INSERT INTO whitelist (email, added_by) VALUES (?, ?)";
        
        WhitelistedEmail entry = new WhitelistedEmail(email.toLowerCase(), addedBy);
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, email.toLowerCase());
            if (addedBy != null) {
                stmt.setInt(2, addedBy);
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Adding email to whitelist failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entry.setId(generatedKeys.getInt(1));
                }
            }
        }
        
        return entry;
    }
    
    // Check if someone's email is on the list
    public boolean isWhitelisted(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM whitelist WHERE LOWER(email) = LOWER(?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    // Get all whitelisted emails for display
    public List<WhitelistedEmail> findAll() throws SQLException {
        String sql = "SELECT * FROM whitelist ORDER BY email";
        List<WhitelistedEmail> emails = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                emails.add(mapResultSetToWhitelistedEmail(rs));
            }
        }
        
        return emails;
    }
    
    // Look up a specific whitelist entry by email
    public Optional<WhitelistedEmail> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM whitelist WHERE LOWER(email) = LOWER(?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToWhitelistedEmail(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    // Remove an email from the whitelist by email address
    public boolean remove(String email) throws SQLException {
        String sql = "DELETE FROM whitelist WHERE LOWER(email) = LOWER(?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Remove an email from the whitelist by ID
    public boolean removeById(int id) throws SQLException {
        String sql = "DELETE FROM whitelist WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Convert a database row into a WhitelistedEmail object
    private WhitelistedEmail mapResultSetToWhitelistedEmail(ResultSet rs) throws SQLException {
        WhitelistedEmail entry = new WhitelistedEmail();
        entry.setId(rs.getInt("id"));
        entry.setEmail(rs.getString("email"));
        
        int addedBy = rs.getInt("added_by");
        if (!rs.wasNull()) {
            entry.setAddedBy(addedBy);
        }
        
        Timestamp ts = rs.getTimestamp("added_at");
        if (ts != null) {
            entry.setAddedAt(ts.toLocalDateTime());
        }
        
        return entry;
    }
}
