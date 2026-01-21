package com.istore.model;

import java.time.LocalDateTime;

/**
 * An item in the inventory - what you're actually selling/storing.
 * Has a name, price, and how many you've got in stock.
 */
public class Item {
    
    private int id;
    private String name;
    private double price;
    private int quantity;
    private int storeId;
    private LocalDateTime createdAt;
    
    public Item() {}
    
    // Create a new item - you'll need to specify which store it belongs to
    public Item(String name, double price, int quantity, int storeId) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.storeId = storeId;
    }
    
    // Full constructor when loading from database
    public Item(int id, String name, double price, int quantity, int storeId, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.storeId = storeId;
        this.createdAt = createdAt;
    }
    
    // --- Getters and Setters ---
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public int getStoreId() {
        return storeId;
    }
    
    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // Quick check - do we have any of this item left?
    public boolean isInStock() {
        return quantity > 0;
    }
    
    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", storeId=" + storeId +
                '}';
    }
}
