package com.istore.model;

import java.time.LocalDateTime;

/**
 * A store is basically a location with its own inventory.
 * Pretty simple - just an ID and a name.
 */
public class Store {
    
    private int id;
    private String name;
    private LocalDateTime createdAt;
    
    public Store() {}
    
    // Quick constructor when you just need to set the name
    public Store(String name) {
        this.name = name;
    }
    
    // Full constructor for when loading from database
    public Store(int id, String name, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
