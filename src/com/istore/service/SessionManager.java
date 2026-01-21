package com.istore.service;

import com.istore.model.User;

/**
 * Keeps track of who's currently logged in.
 * It's a singleton so you can access it from anywhere in the app.
 */
public class SessionManager {
    
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {}
    
    // Get the one and only SessionManager instance
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    // Call this after successful login
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    // Who's logged in right now?
    public User getCurrentUser() {
        return currentUser;
    }
    
    // Is anyone logged in?
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    // Bye bye user - clear the session
    public void logout() {
        currentUser = null;
    }
    
    // Shortcut to check if logged-in user is an admin
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}
