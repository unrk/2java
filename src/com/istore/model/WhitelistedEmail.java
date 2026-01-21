package com.istore.model;

import java.time.LocalDateTime;

/**
 * Before someone can register, their email has to be on this list.
 * Admins add emails here to pre-approve new users.
 */
public class WhitelistedEmail {
    
    private int id;
    private String email;
    private Integer addedBy;
    private LocalDateTime addedAt;
    
    public WhitelistedEmail() {}
    
    // Use this when an admin is adding a new email
    public WhitelistedEmail(String email, Integer addedBy) {
        this.email = email;
        this.addedBy = addedBy;
    }
    
    // Full constructor - typically used when loading from database
    public WhitelistedEmail(int id, String email, Integer addedBy, LocalDateTime addedAt) {
        this.id = id;
        this.email = email;
        this.addedBy = addedBy;
        this.addedAt = addedAt;
    }
    
    // --- Getters and Setters ---
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Integer getAddedBy() {
        return addedBy;
    }
    
    public void setAddedBy(Integer addedBy) {
        this.addedBy = addedBy;
    }
    
    public LocalDateTime getAddedAt() {
        return addedAt;
    }
    
    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
    
    @Override
    public String toString() {
        return email;
    }
}
