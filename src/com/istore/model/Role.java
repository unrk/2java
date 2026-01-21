package com.istore.model;

/**
 * The two types of users we have - admins can do everything,
 * employees have more limited access.
 */
public enum Role {
    // Full access - can manage users, stores, inventory, whitelist, everything
    ADMIN,
    
    // Regular worker - can view stuff and update stock in stores they're assigned to
    EMPLOYEE
}
