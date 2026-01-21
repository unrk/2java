package com.istore.gui;

import com.istore.model.User;
import com.istore.service.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * The main hub once you're logged in - everything branches from here.
 * Navigation changes based on whether you're an admin or regular employee.
 */
public class MainFrame extends JFrame {
    
    private final SessionManager sessionManager;
    private final User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // These are the "cards" in our card layout - think of it like a deck of screens
    private static final String DASHBOARD = "dashboard";
    private static final String USERS = "users";
    private static final String STORES = "stores";
    private static final String INVENTORY = "inventory";
    private static final String WHITELIST = "whitelist";
    private static final String PROFILE = "profile";
    
    public MainFrame() {
        this.sessionManager = SessionManager.getInstance();
        this.currentUser = sessionManager.getCurrentUser();
        initializeUI();
    }
    
    // Gets the whole window set up
    private void initializeUI() {
        setTitle("iStore - Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));
        
        setLayout(new BorderLayout());
        
        // The dark header at the top
        add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Sidebar navigation on the left
        add(createNavigationPanel(), BorderLayout.WEST);
        
        // The main content area - uses CardLayout to swap between screens
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(createDashboardPanel(), DASHBOARD);
        contentPanel.add(new UsersPanel(), USERS);
        contentPanel.add(new StoresPanel(), STORES);
        contentPanel.add(new InventoryPanel(), INVENTORY);
        if (currentUser.isAdmin()) {
            // Only admins get to see the whitelist
            contentPanel.add(new WhitelistPanel(), WHITELIST);
        }
        contentPanel.add(new ProfilePanel(), PROFILE);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Start on the dashboard
        cardLayout.show(contentPanel, DASHBOARD);
    }
    
    // Creates the dark header bar with user info and logout
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // App title on the left
        JLabel titleLabel = new JLabel("iStore Inventory Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);
        
        // User info and logout button on the right
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        
        String roleText = currentUser.isAdmin() ? "[Admin]" : "[Employee]";
        JLabel userLabel = new JLabel(currentUser.getPseudo() + " " + roleText);
        userLabel.setForeground(Color.WHITE);
        userPanel.add(userLabel);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        userPanel.add(logoutButton);
        
        panel.add(userPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    // The vertical navigation sidebar
    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.setPreferredSize(new Dimension(180, 0));
        
        // Add all the nav buttons
        addNavButton(panel, "Dashboard", DASHBOARD);
        addNavButton(panel, "Users", USERS);
        addNavButton(panel, "Stores", STORES);
        addNavButton(panel, "Inventory", INVENTORY);
        
        // Whitelist is admin-only
        if (currentUser.isAdmin()) {
            addNavButton(panel, "Whitelist", WHITELIST);
        }
        
        // Push profile to the bottom
        panel.add(Box.createVerticalGlue());
        
        addNavButton(panel, "My Profile", PROFILE);
        
        return panel;
    }
    
    // Helper to create those nice navigation buttons with hover effects
    private void addNavButton(JPanel panel, String text, String cardName) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setBackground(new Color(52, 73, 94));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Little hover effect to show which button you're about to click
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(52, 73, 94));
            }
        });
        
        button.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            refreshCurrentPanel(cardName);
        });
        
        panel.add(button);
    }
    
    // Make sure panels have fresh data when we switch to them
    private void refreshCurrentPanel(String cardName) {
        for (Component comp : contentPanel.getComponents()) {
            if (comp instanceof RefreshablePanel) {
                RefreshablePanel refreshable = (RefreshablePanel) comp;
                refreshable.refresh();
            }
        }
    }
    
    // The welcome screen with a quick guide
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel welcomeLabel = new JLabel("<html><h1>Welcome to iStore!</h1>" +
                "<p>Use the navigation menu to manage your inventory.</p>" +
                "<br><p><b>Quick Guide:</b></p>" +
                "<ul>" +
                "<li><b>Users</b> - View and manage user accounts</li>" +
                "<li><b>Stores</b> - Manage stores and employee assignments</li>" +
                "<li><b>Inventory</b> - Manage items and stock levels</li>" +
                (currentUser.isAdmin() ? "<li><b>Whitelist</b> - Authorize emails for registration</li>" : "") +
                "<li><b>My Profile</b> - Update your account settings</li>" +
                "</ul></html>");
        
        panel.add(welcomeLabel, BorderLayout.NORTH);
        
        return panel;
    }
    
    // Sign out and go back to the login screen
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            sessionManager.logout();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                this.dispose();
            });
        }
    }
}
