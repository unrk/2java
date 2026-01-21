package com.istore.gui;

import com.istore.model.Role;
import com.istore.model.User;
import com.istore.service.SessionManager;
import com.istore.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Shows all users in the system with options to edit/delete (if you're admin).
 * Regular employees can see the list but can't do much with it.
 */
public class UsersPanel extends JPanel implements RefreshablePanel {
    
    private final UserService userService;
    private final User currentUser;
    private JTable usersTable;
    private DefaultTableModel tableModel;
    
    public UsersPanel() {
        this.userService = new UserService();
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initializeUI();
        loadUsers();
    }
    
    // Build the UI
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top section with title and refresh
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadUsers());
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // The main table showing all users
        String[] columns = {"ID", "Email", "Display Name", "Role", "Created At"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;  // No inline editing
            }
        };
        
        usersTable = new JTable(tableModel);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.getTableHeader().setReorderingAllowed(false);
        
        // Make the columns look nice
        usersTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        usersTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        usersTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        usersTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        usersTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(usersTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Action buttons at the bottom (some admin-only)
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        if (currentUser.isAdmin()) {
            JButton editButton = new JButton("Edit User");
            editButton.addActionListener(e -> editSelectedUser());
            actionsPanel.add(editButton);
            
            JButton deleteButton = new JButton("Delete User");
            deleteButton.addActionListener(e -> deleteSelectedUser());
            actionsPanel.add(deleteButton);
            
            JButton changeRoleButton = new JButton("Change Role");
            changeRoleButton.addActionListener(e -> changeUserRole());
            actionsPanel.add(changeRoleButton);
        }
        
        add(actionsPanel, BorderLayout.SOUTH);
    }
    
    // Pull all users from the database and display them
    private void loadUsers() {
        tableModel.setRowCount(0);
        
        try {
            List<User> users = userService.getAllUsers();
            
            for (User user : users) {
                Object[] row = {
                    user.getId(),
                    user.getEmail(),
                    user.getPseudo(),
                    user.getRole().name(),
                    user.getCreatedAt() != null ? user.getCreatedAt().toString() : "N/A"
                };
                tableModel.addRow(row);
            }
            
        } catch (UserService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading users: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Pop up a dialog to edit the selected user's info
    private void editSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentEmail = (String) tableModel.getValueAt(selectedRow, 1);
        String currentPseudo = (String) tableModel.getValueAt(selectedRow, 2);
        
        // Simple edit form
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField emailField = new JTextField(currentEmail);
        JTextField pseudoField = new JTextField(currentPseudo);
        
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Display Name:"));
        panel.add(pseudoField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Edit User", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                userService.updateUser(currentUser, userId, emailField.getText(), pseudoField.getText(), null);
                loadUsers();
                JOptionPane.showMessageDialog(this, "User updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (UserService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Remove a user (with confirmation)
    private void deleteSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String userEmail = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Don't let them delete themselves here - use Profile for that
        if (userId == currentUser.getId()) {
            JOptionPane.showMessageDialog(this, "Please use the Profile panel to delete your own account.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user: " + userEmail + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userService.deleteUser(currentUser, userId);
                loadUsers();
                JOptionPane.showMessageDialog(this, "User deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (UserService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Promote or demote someone
    private void changeUserRole() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentRole = (String) tableModel.getValueAt(selectedRow, 3);
        String userEmail = (String) tableModel.getValueAt(selectedRow, 1);
        
        Role[] roles = Role.values();
        Role selectedRole = (Role) JOptionPane.showInputDialog(
                this,
                "Select new role for " + userEmail + ":",
                "Change Role",
                JOptionPane.QUESTION_MESSAGE,
                null,
                roles,
                Role.valueOf(currentRole)
        );
        
        if (selectedRole != null) {
            try {
                userService.updateUser(currentUser, userId, null, null, selectedRole);
                loadUsers();
                JOptionPane.showMessageDialog(this, "Role changed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (UserService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    public void refresh() {
        loadUsers();
    }
}
