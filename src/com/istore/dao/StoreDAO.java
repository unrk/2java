package com.istore.dao;

import com.istore.database.DatabaseManager;
import com.istore.model.Store;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Handles all the database stuff for stores.
 * Creating stores, finding them, managing who works where, etc.
 */
public class StoreDAO {
    
    private final DatabaseManager dbManager;
    
    public StoreDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }
    
    // Adds a new store to the database and gets back the ID
    public Store create(Store store) throws SQLException {
        String sql = "INSERT INTO stores (name) VALUES (?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, store.getName());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating store failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    store.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating store failed, no ID obtained.");
                }
            }
        }
        
        return store;
    }
    
    // Look up a store by its ID
    public Optional<Store> findById(int id) throws SQLException {
        String sql = "SELECT * FROM stores WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStore(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    // Find a store by name (case-insensitive)
    public Optional<Store> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM stores WHERE LOWER(name) = LOWER(?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStore(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    // Get every store, sorted alphabetically
    public List<Store> findAll() throws SQLException {
        String sql = "SELECT * FROM stores ORDER BY name";
        List<Store> stores = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                stores.add(mapResultSetToStore(rs));
            }
        }
        
        return stores;
    }
    
    // Get just the stores this user is assigned to
    public List<Store> findByUserId(int userId) throws SQLException {
        String sql = """
            SELECT s.* FROM stores s
            INNER JOIN store_employees se ON s.id = se.store_id
            WHERE se.user_id = ?
            ORDER BY s.name
        """;
        List<Store> stores = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    stores.add(mapResultSetToStore(rs));
                }
            }
        }
        
        return stores;
    }
    
    // Remove a store completely (careful with this one!)
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM stores WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Check if a store name is already taken
    public boolean nameExists(String name) throws SQLException {
        String sql = "SELECT COUNT(*) FROM stores WHERE LOWER(name) = LOWER(?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    // Assign an employee to work at a store
    public void addEmployee(int storeId, int userId) throws SQLException {
        String sql = "INSERT OR IGNORE INTO store_employees (store_id, user_id) VALUES (?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
    
    // Remove an employee from a store
    public boolean removeEmployee(int storeId, int userId) throws SQLException {
        String sql = "DELETE FROM store_employees WHERE store_id = ? AND user_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Check if a user is assigned to a specific store
    public boolean hasAccess(int storeId, int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM store_employees WHERE store_id = ? AND user_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            stmt.setInt(2, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    // Get all user IDs that are assigned to this store
    public List<Integer> getEmployeeIds(int storeId) throws SQLException {
        String sql = "SELECT user_id FROM store_employees WHERE store_id = ?";
        List<Integer> userIds = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getInt("user_id"));
                }
            }
        }
        
        return userIds;
    }
    
    // Turn a database row into a Store object
    private Store mapResultSetToStore(ResultSet rs) throws SQLException {
        Store store = new Store();
        store.setId(rs.getInt("id"));
        store.setName(rs.getString("name"));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            store.setCreatedAt(ts.toLocalDateTime());
        }
        
        return store;
    }
}
