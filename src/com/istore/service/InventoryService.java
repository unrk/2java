package com.istore.service;

import com.istore.dao.ItemDAO;
import com.istore.dao.StoreDAO;
import com.istore.model.Item;
import com.istore.model.User;
import com.istore.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * The heart of inventory management - adding items, adjusting stock, the works.
 * Admins can do everything, employees can just adjust quantities.
 */
public class InventoryService {
    
    private final ItemDAO itemDAO;
    private final StoreDAO storeDAO;
    
    public InventoryService() {
        this.itemDAO = new ItemDAO();
        this.storeDAO = new StoreDAO();
    }
    
    // Add a new item to a store's inventory (admin only)
    public Item createItem(User currentUser, int storeId, String name, double price, int quantity) 
            throws ServiceException {
        
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can create items.");
        }
        
        // Run all the validation checks
        if (!ValidationUtil.isValidItemName(name)) {
            throw new ServiceException("Item name must be between 1 and 200 characters.");
        }
        
        if (!ValidationUtil.isValidPrice(price)) {
            throw new ServiceException("Price cannot be negative.");
        }
        
        if (!ValidationUtil.isValidQuantity(quantity)) {
            throw new ServiceException("Quantity cannot be negative.");
        }
        
        try {
            // Make sure the store exists first
            if (storeDAO.findById(storeId).isEmpty()) {
                throw new ServiceException("Store not found.");
            }
            
            Item item = new Item(name.trim(), price, quantity, storeId);
            return itemDAO.create(item);
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Get all items in a specific store
    public List<Item> getItemsByStore(User currentUser, int storeId) throws ServiceException {
        try {
            // Non-admins can only see stores they're assigned to
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(storeId, currentUser.getId())) {
                throw new ServiceException("You don't have access to this store's inventory.");
            }
            
            return itemDAO.findByStoreId(storeId);
            
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving items: " + e.getMessage());
        }
    }
    
    // Look up a specific item
    public Optional<Item> getItemById(User currentUser, int itemId) throws ServiceException {
        try {
            Optional<Item> itemOpt = itemDAO.findById(itemId);
            
            if (itemOpt.isEmpty()) {
                return Optional.empty();
            }
            
            Item item = itemOpt.get();
            
            // Check if they can access the store this item belongs to
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(item.getStoreId(), currentUser.getId())) {
                throw new ServiceException("You don't have access to this item.");
            }
            
            return itemOpt;
            
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving item: " + e.getMessage());
        }
    }
    
    // Update item details like name and price (admin only)
    public Item updateItem(User currentUser, int itemId, String newName, double newPrice) 
            throws ServiceException {
        
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can update item details.");
        }
        
        try {
            Optional<Item> itemOpt = itemDAO.findById(itemId);
            if (itemOpt.isEmpty()) {
                throw new ServiceException("Item not found.");
            }
            
            Item item = itemOpt.get();
            
            if (newName != null && !newName.trim().isEmpty()) {
                if (!ValidationUtil.isValidItemName(newName)) {
                    throw new ServiceException("Item name must be between 1 and 200 characters.");
                }
                item.setName(newName.trim());
            }
            
            if (newPrice >= 0) {
                item.setPrice(newPrice);
            }
            
            if (itemDAO.update(item)) {
                return item;
            } else {
                throw new ServiceException("Failed to update item.");
            }
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Add stock - like when a shipment comes in
    public Item increaseQuantity(User currentUser, int itemId, int amount) throws ServiceException {
        if (amount <= 0) {
            throw new ServiceException("Amount must be positive.");
        }
        
        try {
            Optional<Item> itemOpt = itemDAO.findById(itemId);
            if (itemOpt.isEmpty()) {
                throw new ServiceException("Item not found.");
            }
            
            Item item = itemOpt.get();
            
            // Check store access
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(item.getStoreId(), currentUser.getId())) {
                throw new ServiceException("You don't have access to this store's inventory.");
            }
            
            int newQuantity = item.getQuantity() + amount;
            item.setQuantity(newQuantity);
            
            if (itemDAO.updateQuantity(itemId, newQuantity)) {
                return item;
            } else {
                throw new ServiceException("Failed to update quantity.");
            }
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Remove stock - like when items are sold
    public Item decreaseQuantity(User currentUser, int itemId, int amount) throws ServiceException {
        if (amount <= 0) {
            throw new ServiceException("Amount must be positive.");
        }
        
        try {
            Optional<Item> itemOpt = itemDAO.findById(itemId);
            if (itemOpt.isEmpty()) {
                throw new ServiceException("Item not found.");
            }
            
            Item item = itemOpt.get();
            
            // Check store access
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(item.getStoreId(), currentUser.getId())) {
                throw new ServiceException("You don't have access to this store's inventory.");
            }
            
            int newQuantity = item.getQuantity() - amount;
            
            // Can't go negative!
            if (newQuantity < 0) {
                throw new ServiceException("Insufficient stock. Available: " + item.getQuantity());
            }
            
            item.setQuantity(newQuantity);
            
            if (itemDAO.updateQuantity(itemId, newQuantity)) {
                return item;
            } else {
                throw new ServiceException("Failed to update quantity.");
            }
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Delete an item entirely (admin only)
    public void deleteItem(User currentUser, int itemId) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can delete items.");
        }
        
        try {
            if (!itemDAO.delete(itemId)) {
                throw new ServiceException("Item not found or could not be deleted.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Search for items by name
    public List<Item> searchItems(User currentUser, int storeId, String searchTerm) throws ServiceException {
        try {
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(storeId, currentUser.getId())) {
                throw new ServiceException("You don't have access to this store's inventory.");
            }
            
            return itemDAO.searchByName(storeId, searchTerm);
            
        } catch (SQLException e) {
            throw new ServiceException("Error searching items: " + e.getMessage());
        }
    }
    
    // Find items that are running low - useful for reordering
    public List<Item> getLowStockItems(User currentUser, int storeId, int threshold) throws ServiceException {
        try {
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(storeId, currentUser.getId())) {
                throw new ServiceException("You don't have access to this store's inventory.");
            }
            
            return itemDAO.findLowStock(storeId, threshold);
            
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving low stock items: " + e.getMessage());
        }
    }
    
    // Custom exception for inventory errors
    public static class ServiceException extends Exception {
        public ServiceException(String message) {
            super(message);
        }
    }
}
