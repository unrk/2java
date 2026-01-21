package com.istore.dao;

import com.istore.database.DatabaseManager;
import com.istore.model.Item;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Does all the heavy lifting for inventory items in the database.
 * Adding items, updating stock counts, searching - it's all here.
 */
public class ItemDAO {
    
    private final DatabaseManager dbManager;
    
    public ItemDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }
    
    // Add a new item to a store's inventory
    public Item create(Item item) throws SQLException {
        String sql = "INSERT INTO items (name, price, quantity, store_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getPrice());
            stmt.setInt(3, item.getQuantity());
            stmt.setInt(4, item.getStoreId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating item failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating item failed, no ID obtained.");
                }
            }
        }
        
        return item;
    }
    
    // Look up a specific item by ID
    public Optional<Item> findById(int id) throws SQLException {
        String sql = "SELECT * FROM items WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToItem(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    // Get all items in a specific store
    public List<Item> findByStoreId(int storeId) throws SQLException {
        String sql = "SELECT * FROM items WHERE store_id = ? ORDER BY name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        
        return items;
    }
    
    // Get every item across all stores
    public List<Item> findAll() throws SQLException {
        String sql = "SELECT * FROM items ORDER BY name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
        }
        
        return items;
    }
    
    // Update an item's info (name, price, quantity)
    public boolean update(Item item) throws SQLException {
        String sql = "UPDATE items SET name = ?, price = ?, quantity = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getPrice());
            stmt.setInt(3, item.getQuantity());
            stmt.setInt(4, item.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Quick way to just update quantity without touching other fields
    public boolean updateQuantity(int itemId, int newQuantity) throws SQLException {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        
        String sql = "UPDATE items SET quantity = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, itemId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Remove an item from inventory entirely
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Search for items by name within a store
    public List<Item> searchByName(int storeId, String searchTerm) throws SQLException {
        String sql = "SELECT * FROM items WHERE store_id = ? AND LOWER(name) LIKE LOWER(?) ORDER BY name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            stmt.setString(2, "%" + searchTerm + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        
        return items;
    }
    
    // Find items that are running low - good for reorder alerts
    public List<Item> findLowStock(int storeId, int threshold) throws SQLException {
        String sql = "SELECT * FROM items WHERE store_id = ? AND quantity <= ? ORDER BY quantity, name";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, storeId);
            stmt.setInt(2, threshold);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }
        
        return items;
    }
    
    // Convert a database row into an Item object
    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setPrice(rs.getDouble("price"));
        item.setQuantity(rs.getInt("quantity"));
        item.setStoreId(rs.getInt("store_id"));
        
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            item.setCreatedAt(ts.toLocalDateTime());
        }
        
        return item;
    }
}
