package com.istore.gui;

import com.istore.model.User;
import com.istore.service.SessionManager;
import com.istore.service.UserService;

import javax.swing.*;
import java.awt.*;

/**
 * Your personal profile page - change email, display name, password.
 * Also where you can delete your account if you really want to.
 */
public class ProfilePanel extends JPanel implements RefreshablePanel {
    
    private final UserService userService;
    private final SessionManager sessionManager;
    private User currentUser;
    
    private JLabel emailLabel;
    private JLabel pseudoLabel;
    private JLabel roleLabel;
    private JLabel createdAtLabel;
    
    public ProfilePanel() {
        this.userService = new UserService();
        this.sessionManager = SessionManager.getInstance();
        this.currentUser = sessionManager.getCurrentUser();
        initializeUI();
    }
    
    /**
     * Initializes the user interface components.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // Profile info panel
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Account Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 0;
        infoPanel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        emailLabel = new JLabel(currentUser.getEmail());
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(emailLabel, gbc);
        
        // Display Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("Display Name:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        pseudoLabel = new JLabel(currentUser.getPseudo());
        pseudoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(pseudoLabel, gbc);
        
        // Role
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("Role:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        roleLabel = new JLabel(currentUser.getRole().name());
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleLabel.setForeground(currentUser.isAdmin() ? new Color(231, 76, 60) : new Color(46, 134, 193));
        infoPanel.add(roleLabel, gbc);
        
        // Created At
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        infoPanel.add(new JLabel("Account Created:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        createdAtLabel = new JLabel(currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().toString() : "N/A");
        infoPanel.add(createdAtLabel, gbc);
        
        // Center the info panel
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        centerPanel.add(infoPanel);
        add(centerPanel, BorderLayout.CENTER);
        
        // Actions panel
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        
        JButton editProfileButton = new JButton("Edit Profile");
        editProfileButton.addActionListener(e -> editProfile());
        actionsPanel.add(editProfileButton);
        
        JButton changePasswordButton = new JButton("Change Password");
        changePasswordButton.addActionListener(e -> changePassword());
        actionsPanel.add(changePasswordButton);
        
        JButton deleteAccountButton = new JButton("Delete Account");
        deleteAccountButton.setForeground(Color.RED);
        deleteAccountButton.addActionListener(e -> deleteAccount());
        actionsPanel.add(deleteAccountButton);
        
        add(actionsPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Opens dialog to edit profile.
     */
    private void editProfile() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField emailField = new JTextField(currentUser.getEmail());
        JTextField pseudoField = new JTextField(currentUser.getPseudo());
        
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Display Name:"));
        panel.add(pseudoField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Profile", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                User updatedUser = userService.updateUser(currentUser, currentUser.getId(), 
                        emailField.getText(), pseudoField.getText(), null);
                
                // Update session
                currentUser = updatedUser;
                sessionManager.setCurrentUser(updatedUser);
                
                // Update display
                emailLabel.setText(updatedUser.getEmail());
                pseudoLabel.setText(updatedUser.getPseudo());
                
                JOptionPane.showMessageDialog(this, "Profile updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (UserService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Opens dialog to change password.
     */
    private void changePassword() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JPasswordField currentPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        
        panel.add(new JLabel("Current Password:"));
        panel.add(currentPasswordField);
        panel.add(new JLabel("New Password:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                userService.changePassword(currentUser, currentUser.getId(), currentPassword, newPassword);
                JOptionPane.showMessageDialog(this, "Password changed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (UserService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Deletes the current user's account.
     */
    private void deleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete your account?\nThis action cannot be undone!",
                "Confirm Account Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Require password confirmation
            JPasswordField passwordField = new JPasswordField();
            int passResult = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Enter your password to confirm:", passwordField},
                    "Confirm Password",
                    JOptionPane.OK_CANCEL_OPTION);
            
            if (passResult == JOptionPane.OK_OPTION) {
                String password = new String(passwordField.getPassword());
                
                // Verify password first
                try {
                    com.istore.service.AuthService authService = new com.istore.service.AuthService();
                    authService.login(currentUser.getEmail(), password);
                    
                    // Password verified, delete account
                    userService.deleteUser(currentUser, currentUser.getId());
                    
                    JOptionPane.showMessageDialog(this, "Account deleted. Goodbye!", "Account Deleted", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Logout and return to login screen
                    sessionManager.logout();
                    SwingUtilities.invokeLater(() -> {
                        Window window = SwingUtilities.getWindowAncestor(this);
                        if (window != null) {
                            window.dispose();
                        }
                        LoginFrame loginFrame = new LoginFrame();
                        loginFrame.setVisible(true);
                    });
                    
                } catch (com.istore.service.AuthService.AuthenticationException e) {
                    JOptionPane.showMessageDialog(this, "Incorrect password.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (UserService.ServiceException e) {
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    @Override
    public void refresh() {
        // Reload current user data
        try {
            userService.getUserById(currentUser.getId()).ifPresent(user -> {
                currentUser = user;
                sessionManager.setCurrentUser(user);
                emailLabel.setText(user.getEmail());
                pseudoLabel.setText(user.getPseudo());
                roleLabel.setText(user.getRole().name());
            });
        } catch (UserService.ServiceException e) {
            // Ignore refresh errors
        }
    }
}
