package com.istore.model;

import java.time.LocalDateTime;

/**
 * Represents a user in our system - could be an admin or a regular employee.
 * Stores all the basic info we need: email, display name, hashed password, etc.
 */
public class User {
    
    private int id;
    private String email;
    private String pseudo;
    private String passwordHash;
    private String salt;
    private Role role;
    private LocalDateTime createdAt;
    
    // Empty constructor for when we need to build a user piece by piece
    public User() {}
    
    /**
     * Quick way to create a new user with the essentials.
     * Usually used when someone registers.
     */
    public User(String email, String pseudo, String passwordHash, String salt, Role role) {
        this.email = email;
        this.pseudo = pseudo;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
    }
    
    /**
     * Full constructor - used when loading a user from the database
     * where we already have all the info including the ID and creation date.
     */
    public User(int id, String email, String pseudo, String passwordHash, String salt, Role role, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.pseudo = pseudo;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.createdAt = createdAt;
    }
    
    // --- Getters and Setters (nothing fancy here) ---
    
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
    
    public String getPseudo() {
        return pseudo;
    }
    
    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getSalt() {
        return salt;
    }
    
    public void setSalt(String salt) {
        this.salt = salt;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // Quick check to see if this user has admin powers
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", pseudo='" + pseudo + '\'' +
                ", role=" + role +
                '}';
    }
}
