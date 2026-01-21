package com.istore;

import com.istore.database.DatabaseManager;
import com.istore.gui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * This is where everything starts! The main class for our iStore app.
 * 
 * We built this to help companies manage their inventory easily.
 * You can login, manage stores, track items, and control who has access to what.
 */
public class App {
    
    /**
     * Main method - kicks off the whole application.
     * Sets up the database and shows the login window.
     */
    public static void main(String[] args) {
        // First things first - make sure our database is ready
        DatabaseManager.getInstance().initializeDatabase();
        
        // Try to make the app look native to the OS (looks nicer that way)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Couldn't set the system look and feel: " + e.getMessage());
        }
        
        // Fire up the login screen on the UI thread (Swing requires this)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
