package com.istore.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles all the database stuff - connections, creating tables, etc.
 * Uses SQLite so we don't need a separate database server.
 * It's a singleton, so there's only one instance managing everything.
 */
public class DatabaseManager {
    
    private static final String DB_URL = "jdbc:sqlite:istore.db";
    private static DatabaseManager instance;
    
    // Private constructor - use getInstance() instead
    private DatabaseManager() {}
    
    /**
     * Gets the single instance of DatabaseManager.
     * Creates it if it doesn't exist yet (lazy loading).
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * Opens a connection to our SQLite database.
     * Don't forget to close it when you're done!
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    /**
     * Sets up all the database tables if they don't exist.
     * Called once when the app starts up.
     * Also creates a default admin account if this is a fresh database.
     */
    public void initializeDatabase() {
        // Users table - stores everyone's account info
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                email TEXT UNIQUE NOT NULL,
                pseudo TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'EMPLOYEE',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        // Whitelist - only emails here can register (security feature)
        String createWhitelistTable = """
            CREATE TABLE IF NOT EXISTS whitelist (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                email TEXT UNIQUE NOT NULL,
                added_by INTEGER,
                added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (added_by) REFERENCES users(id)
            )
        """;
        
        // Stores table - each store has its own inventory
        String createStoresTable = """
            CREATE TABLE IF NOT EXISTS stores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        // Items table - the actual inventory stuff (products, quantities, prices)
        String createItemsTable = """
            CREATE TABLE IF NOT EXISTS items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                price REAL NOT NULL,
                quantity INTEGER NOT NULL DEFAULT 0,
                store_id INTEGER NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE
            )
        """;
        
        // Links employees to stores they can access
        String createStoreEmployeesTable = """
            CREATE TABLE IF NOT EXISTS store_employees (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                UNIQUE(store_id, user_id)
            )
        """;
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createUsersTable);
            stmt.execute(createWhitelistTable);
            stmt.execute(createStoresTable);
            stmt.execute(createItemsTable);
            stmt.execute(createStoreEmployeesTable);
            
            // If this is a fresh database, create a default admin so people can log in
            createDefaultAdmin(conn);
            
            System.out.println("Database initialized successfully.");
            
        } catch (SQLException e) {
            System.err.println("Oops, something went wrong setting up the database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates the default admin account for first-time setup.
     * Login: admin@istore.com / Password: admin123
     * (Obviously you should change this password right away!)
     */
    private void createDefaultAdmin(Connection conn) {
        String checkUsers = "SELECT COUNT(*) FROM users";
        String insertAdmin = """
            INSERT INTO users (email, pseudo, password_hash, salt, role)
            VALUES (?, ?, ?, ?, 'ADMIN')
        """;
        String whitelistAdmin = """
            INSERT OR IGNORE INTO whitelist (email) VALUES (?)
        """;
        
        try (Statement stmt = conn.createStatement();
             var rs = stmt.executeQuery(checkUsers)) {
            
            if (rs.next() && rs.getInt(1) == 0) {
                // No users yet - let's create the default admin
                String salt = com.istore.util.PasswordUtil.generateSalt();
                String hashedPassword = com.istore.util.PasswordUtil.hashPassword("admin123", salt);
                
                // Gotta whitelist the admin email first
                try (var whitelistStmt = conn.prepareStatement(whitelistAdmin)) {
                    whitelistStmt.setString(1, "admin@istore.com");
                    whitelistStmt.executeUpdate();
                }
                
                // Now create the actual admin user
                try (var insertStmt = conn.prepareStatement(insertAdmin)) {
                    insertStmt.setString(1, "admin@istore.com");
                    insertStmt.setString(2, "Administrator");
                    insertStmt.setString(3, hashedPassword);
                    insertStmt.setString(4, salt);
                    insertStmt.executeUpdate();
                }
                
                System.out.println("Created default admin: admin@istore.com / admin123");
            }
        } catch (SQLException e) {
            System.err.println("Couldn't create default admin: " + e.getMessage());
        }
    }
}
