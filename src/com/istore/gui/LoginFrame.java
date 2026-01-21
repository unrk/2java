package com.istore.gui;

import com.istore.model.User;
import com.istore.service.AuthService;
import com.istore.service.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * The first thing users see - login or create account screen.
 * You can't get anywhere else without going through here first!
 */
public class LoginFrame extends JFrame {
    
    private final AuthService authService;
    
    // Login tab fields
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    
    // Registration tab fields
    private JTextField registerEmailField;
    private JTextField registerPseudoField;
    private JPasswordField registerPasswordField;
    private JPasswordField registerConfirmPasswordField;
    
    private JTabbedPane tabbedPane;
    
    public LoginFrame() {
        this.authService = new AuthService();
        initializeUI();
    }
    
    // Sets up the whole window
    private void initializeUI() {
        setTitle("iStore - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);  // Center on screen
        setResizable(false);
        
        // Main container with some breathing room
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Big welcome header
        JLabel headerLabel = new JLabel("Welcome to iStore", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Tabs for switching between login and registration
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Login", createLoginPanel());
        tabbedPane.addTab("Create Account", createRegisterPanel());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    // Builds the login form
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        loginEmailField = new JTextField(20);
        panel.add(loginEmailField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        loginPasswordField = new JPasswordField(20);
        panel.add(loginPasswordField, gbc);
        
        // Login button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> performLogin());
        panel.add(loginButton, gbc);
        
        // Enter key triggers login (convenient!)
        loginPasswordField.addActionListener(e -> performLogin());
        
        return panel;
    }
    
    // Builds the registration form - a bit more involved than login
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Heads up about the whitelist requirement
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><i>Note: Your email must be whitelisted to register.</i></html>");
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel, gbc);
        
        // Email field
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerEmailField = new JTextField(20);
        panel.add(registerEmailField, gbc);
        
        // Display name - what other users will see
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Display Name:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerPseudoField = new JTextField(20);
        panel.add(registerPseudoField, gbc);
        
        // Password field
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerPasswordField = new JPasswordField(20);
        panel.add(registerPasswordField, gbc);
        
        // Gotta type it twice to make sure
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        panel.add(new JLabel("Confirm Password:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerConfirmPasswordField = new JPasswordField(20);
        panel.add(registerConfirmPasswordField, gbc);
        
        // The create account button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton registerButton = new JButton("Create Account");
        registerButton.addActionListener(e -> performRegistration());
        panel.add(registerButton, gbc);
        
        return panel;
    }
    
    // Tries to log the user in with what they entered
    private void performLogin() {
        String email = loginEmailField.getText().trim();
        String password = new String(loginPasswordField.getPassword());
        
        // Make sure they actually typed something
        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }
        
        try {
            User user = authService.login(email, password);
            SessionManager.getInstance().setCurrentUser(user);
            
            // Success! Take them to the main app
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                this.dispose();
            });
            
        } catch (AuthService.AuthenticationException e) {
            showError(e.getMessage());
        }
    }
    
    // Handles new account creation
    private void performRegistration() {
        String email = registerEmailField.getText().trim();
        String pseudo = registerPseudoField.getText().trim();
        String password = new String(registerPasswordField.getPassword());
        String confirmPassword = new String(registerConfirmPasswordField.getPassword());
        
        // Basic checks first
        if (email.isEmpty() || pseudo.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }
        
        try {
            User user = authService.register(email, pseudo, password);
            
            // Let them know it worked
            JOptionPane.showMessageDialog(this,
                "Account created successfully! You can now log in.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Clear the registration form
            registerEmailField.setText("");
            registerPseudoField.setText("");
            registerPasswordField.setText("");
            registerConfirmPasswordField.setText("");
            
            // Be nice and switch to login tab with their email already filled in
            loginEmailField.setText(user.getEmail());
            loginPasswordField.setText("");
            tabbedPane.setSelectedIndex(0);
            loginPasswordField.requestFocus();
            
        } catch (AuthService.RegistrationException e) {
            showError(e.getMessage());
        }
    }
    
    // Quick helper to show error popups
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
