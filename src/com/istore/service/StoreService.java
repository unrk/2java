package com.istore.service;

import com.istore.dao.StoreDAO;
import com.istore.dao.UserDAO;
import com.istore.model.Store;
import com.istore.model.User;
import com.istore.util.ValidationUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Store management - creating stores, assigning employees, the works.
 * Most of this is admin-only territory.
 */
public class StoreService {
    
    private final StoreDAO storeDAO;
    private final UserDAO userDAO;
    
    public StoreService() {
        this.storeDAO = new StoreDAO();
        this.userDAO = new UserDAO();
    }
    
    // Create a new store (admins only)
    public Store createStore(User currentUser, String name) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can create stores.");
        }
        
        if (!ValidationUtil.isValidStoreName(name)) {
            throw new ServiceException("Store name must be between 2 and 100 characters.");
        }
        
        try {
            if (storeDAO.nameExists(name)) {
                throw new ServiceException("A store with this name already exists.");
            }
            
            Store store = new Store(name.trim());
            return storeDAO.create(store);
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Get stores - admins see all, employees only see their assigned stores
    public List<Store> getStores(User currentUser) throws ServiceException {
        try {
            if (currentUser.isAdmin()) {
                return storeDAO.findAll();
            } else {
                return storeDAO.findByUserId(currentUser.getId());
            }
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving stores: " + e.getMessage());
        }
    }
    
    // Get a specific store (checks if user has access first)
    public Optional<Store> getStoreById(User currentUser, int storeId) throws ServiceException {
        try {
            Optional<Store> storeOpt = storeDAO.findById(storeId);
            
            if (storeOpt.isEmpty()) {
                return Optional.empty();
            }
            
            // Non-admins need to be assigned to see it
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(storeId, currentUser.getId())) {
                throw new ServiceException("You don't have access to this store.");
            }
            
            return storeOpt;
            
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving store: " + e.getMessage());
        }
    }
    
    // Delete a store (admins only - this is serious!)
    public void deleteStore(User currentUser, int storeId) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can delete stores.");
        }
        
        try {
            if (!storeDAO.delete(storeId)) {
                throw new ServiceException("Store not found or could not be deleted.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Assign an employee to work at a store
    public void addEmployeeToStore(User currentUser, int storeId, int userId) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can assign employees to stores.");
        }
        
        try {
            // Make sure both the store and user actually exist
            if (storeDAO.findById(storeId).isEmpty()) {
                throw new ServiceException("Store not found.");
            }
            
            if (userDAO.findById(userId).isEmpty()) {
                throw new ServiceException("User not found.");
            }
            
            storeDAO.addEmployee(storeId, userId);
            
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Remove an employee from a store
    public void removeEmployeeFromStore(User currentUser, int storeId, int userId) throws ServiceException {
        if (!currentUser.isAdmin()) {
            throw new ServiceException("Only administrators can remove employees from stores.");
        }
        
        try {
            if (!storeDAO.removeEmployee(storeId, userId)) {
                throw new ServiceException("Employee was not assigned to this store.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage());
        }
    }
    
    // Get the list of employees working at a store
    public List<User> getStoreEmployees(User currentUser, int storeId) throws ServiceException {
        try {
            // Check if they can see this store's employees
            if (!currentUser.isAdmin() && !storeDAO.hasAccess(storeId, currentUser.getId())) {
                throw new ServiceException("You don't have access to this store.");
            }
            
            List<Integer> employeeIds = storeDAO.getEmployeeIds(storeId);
            List<User> employees = new ArrayList<>();
            
            for (Integer id : employeeIds) {
                userDAO.findById(id).ifPresent(employees::add);
            }
            
            return employees;
            
        } catch (SQLException e) {
            throw new ServiceException("Error retrieving employees: " + e.getMessage());
        }
    }
    
    // Quick check to see if a user can access a store
    public boolean hasAccess(int userId, int storeId) throws ServiceException {
        try {
            return storeDAO.hasAccess(storeId, userId);
        } catch (SQLException e) {
            throw new ServiceException("Error checking access: " + e.getMessage());
        }
    }
    
    // Custom exception for store-related errors
    public static class ServiceException extends Exception {
        public ServiceException(String message) {
            super(message);
        }
    }
}
