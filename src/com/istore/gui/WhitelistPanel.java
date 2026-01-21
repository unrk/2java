package com.istore.gui;

import com.istore.model.User;
import com.istore.model.WhitelistedEmail;
import com.istore.service.SessionManager;
import com.istore.service.WhitelistService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin-only panel for managing who can register.
 * Add emails here before people try to create accounts.
 */
public class WhitelistPanel extends JPanel implements RefreshablePanel {
    
    private final WhitelistService whitelistService;
    private final User currentUser;
    private JTable whitelistTable;
    private DefaultTableModel tableModel;
    private JTextField emailField;
    
    public WhitelistPanel() {
        this.whitelistService = new WhitelistService();
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initializeUI();
        loadWhitelist();
    }
    
    /**
     * Initializes the user interface components.
     */
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Email Whitelist Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadWhitelist());
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Info panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JLabel infoLabel = new JLabel("<html><i>Only whitelisted emails can register for an account.</i></html>");
        infoLabel.setForeground(Color.GRAY);
        infoPanel.add(infoLabel, BorderLayout.WEST);
        
        // Add email panel
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.add(new JLabel("Add Email:"));
        emailField = new JTextField(25);
        emailField.addActionListener(e -> addEmail());
        addPanel.add(emailField);
        
        JButton addButton = new JButton("Add to Whitelist");
        addButton.addActionListener(e -> addEmail());
        addPanel.add(addButton);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(infoPanel, BorderLayout.NORTH);
        topPanel.add(addPanel, BorderLayout.CENTER);
        
        // Main panel with table
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Whitelist table
        String[] columns = {"ID", "Email", "Added At"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        whitelistTable = new JTable(tableModel);
        whitelistTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        whitelistTable.getTableHeader().setReorderingAllowed(false);
        
        // Column widths
        whitelistTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        whitelistTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        whitelistTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        
        JScrollPane scrollPane = new JScrollPane(whitelistTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Actions panel
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton removeButton = new JButton("Remove from Whitelist");
        removeButton.addActionListener(e -> removeEmail());
        actionsPanel.add(removeButton);
        
        add(actionsPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Loads whitelisted emails into the table.
     */
    private void loadWhitelist() {
        tableModel.setRowCount(0);
        
        try {
            List<WhitelistedEmail> emails = whitelistService.getWhitelist(currentUser);
            
            for (WhitelistedEmail entry : emails) {
                Object[] row = {
                    entry.getId(),
                    entry.getEmail(),
                    entry.getAddedAt() != null ? entry.getAddedAt().toString() : "N/A"
                };
                tableModel.addRow(row);
            }
            
        } catch (WhitelistService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading whitelist: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Adds an email to the whitelist.
     */
    private void addEmail() {
        String email = emailField.getText().trim();
        
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an email address.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            whitelistService.addToWhitelist(currentUser, email);
            emailField.setText("");
            loadWhitelist();
            JOptionPane.showMessageDialog(this, "Email added to whitelist successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (WhitelistService.ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Removes the selected email from the whitelist.
     */
    private void removeEmail() {
        int selectedRow = whitelistTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an email to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String email = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove " + email + " from the whitelist?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                whitelistService.removeFromWhitelist(currentUser, email);
                loadWhitelist();
                JOptionPane.showMessageDialog(this, "Email removed from whitelist.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (WhitelistService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    public void refresh() {
        loadWhitelist();
    }
}
