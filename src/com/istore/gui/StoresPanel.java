package com.istore.gui;

import com.istore.model.Store;
import com.istore.model.User;
import com.istore.service.SessionManager;
import com.istore.service.StoreService;
import com.istore.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Where you manage all the stores - create new ones, delete them, 
 * assign employees. Admins get the full menu, employees can just look.
 */
public class StoresPanel extends JPanel implements RefreshablePanel {
    
    private final StoreService storeService;
    private final UserService userService;
    private final User currentUser;
    private JTable storesTable;
    private DefaultTableModel tableModel;
    
    public StoresPanel() {
        this.storeService = new StoreService();
        this.userService = new UserService();
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initializeUI();
        loadStores();
    }
    
    // Set up all the UI components
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header with title and buttons
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Store Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        // Only admins can add stores
        if (currentUser.isAdmin()) {
            JButton addButton = new JButton("Add Store");
            addButton.addActionListener(e -> addStore());
            headerButtons.add(addButton);
        }
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadStores());
        headerButtons.add(refreshButton);
        
        headerPanel.add(headerButtons, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
        
        // The main table showing all stores
        String[] columns = {"ID", "Name", "Created At"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        storesTable = new JTable(tableModel);
        storesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        storesTable.getTableHeader().setReorderingAllowed(false);
        
        storesTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        storesTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        storesTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        
        JScrollPane scrollPane = new JScrollPane(storesTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Action buttons at the bottom
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton viewEmployeesButton = new JButton("View Employees");
        viewEmployeesButton.addActionListener(e -> viewStoreEmployees());
        actionsPanel.add(viewEmployeesButton);
        
        // Admin-only actions
        if (currentUser.isAdmin()) {
            JButton addEmployeeButton = new JButton("Add Employee");
            addEmployeeButton.addActionListener(e -> addEmployeeToStore());
            actionsPanel.add(addEmployeeButton);
            
            JButton removeEmployeeButton = new JButton("Remove Employee");
            removeEmployeeButton.addActionListener(e -> removeEmployeeFromStore());
            actionsPanel.add(removeEmployeeButton);
            
            JButton deleteButton = new JButton("Delete Store");
            deleteButton.addActionListener(e -> deleteSelectedStore());
            actionsPanel.add(deleteButton);
        }
        
        add(actionsPanel, BorderLayout.SOUTH);
    }
    
    // Load all stores into the table
    private void loadStores() {
        tableModel.setRowCount(0);
        
        try {
            List<Store> stores = storeService.getStores(currentUser);
            
            for (Store store : stores) {
                Object[] row = {
                    store.getId(),
                    store.getName(),
                    store.getCreatedAt() != null ? store.getCreatedAt().toString() : "N/A"
                };
                tableModel.addRow(row);
            }
            
        } catch (StoreService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading stores: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Prompt for a new store name and create it
    private void addStore() {
        String name = JOptionPane.showInputDialog(this, "Enter store name:", "Add Store", JOptionPane.PLAIN_MESSAGE);
        
        if (name != null && !name.trim().isEmpty()) {
            try {
                storeService.createStore(currentUser, name);
                loadStores();
                JOptionPane.showMessageDialog(this, "Store created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (StoreService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Delete a store (with a warning about losing all its items)
    private void deleteSelectedStore() {
        int selectedRow = storesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a store to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int storeId = (int) tableModel.getValueAt(selectedRow, 0);
        String storeName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete store: " + storeName + "?\nThis will also delete all items in the store.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                storeService.deleteStore(currentUser, storeId);
                loadStores();
                JOptionPane.showMessageDialog(this, "Store deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (StoreService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Show who's assigned to work at this store
    private void viewStoreEmployees() {
        int selectedRow = storesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a store.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int storeId = (int) tableModel.getValueAt(selectedRow, 0);
        String storeName = (String) tableModel.getValueAt(selectedRow, 1);
        
        try {
            List<User> employees = storeService.getStoreEmployees(currentUser, storeId);
            
            if (employees.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No employees assigned to " + storeName,
                        "Store Employees",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("Employees assigned to ").append(storeName).append(":\n\n");
                for (User emp : employees) {
                    sb.append("- ").append(emp.getPseudo())
                      .append(" (").append(emp.getEmail()).append(")")
                      .append(" [").append(emp.getRole().name()).append("]\n");
                }
                
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));
                
                JOptionPane.showMessageDialog(this, scrollPane, "Store Employees", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (StoreService.ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Pick a user to assign to this store
    private void addEmployeeToStore() {
        int selectedRow = storesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a store.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int storeId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            List<User> allUsers = userService.getAllUsers();
            
            if (allUsers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No users available.", "No Users", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Dropdown to pick a user
            User[] usersArray = allUsers.toArray(new User[0]);
            JComboBox<User> userCombo = new JComboBox<>(usersArray);
            userCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof User) {
                        User user = (User) value;
                        setText(user.getPseudo() + " (" + user.getEmail() + ")");
                    }
                    return this;
                }
            });
            
            int result = JOptionPane.showConfirmDialog(this,
                    userCombo,
                    "Select Employee to Add",
                    JOptionPane.OK_CANCEL_OPTION);
            
            if (result == JOptionPane.OK_OPTION) {
                User selectedUser = (User) userCombo.getSelectedItem();
                if (selectedUser != null) {
                    storeService.addEmployeeToStore(currentUser, storeId, selectedUser.getId());
                    JOptionPane.showMessageDialog(this, "Employee added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (UserService.ServiceException | StoreService.ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Pick an employee to remove from this store
    private void removeEmployeeFromStore() {
        int selectedRow = storesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a store.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int storeId = (int) tableModel.getValueAt(selectedRow, 0);
        String storeName = (String) tableModel.getValueAt(selectedRow, 1);
        
        try {
            List<User> employees = storeService.getStoreEmployees(currentUser, storeId);
            
            if (employees.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No employees to remove.", "No Employees", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            User[] employeesArray = employees.toArray(new User[0]);
            JComboBox<User> userCombo = new JComboBox<>(employeesArray);
            userCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof User) {
                        User user = (User) value;
                        setText(user.getPseudo() + " (" + user.getEmail() + ")");
                    }
                    return this;
                }
            });
            
            int result = JOptionPane.showConfirmDialog(this,
                    userCombo,
                    "Select Employee to Remove from " + storeName,
                    JOptionPane.OK_CANCEL_OPTION);
            
            if (result == JOptionPane.OK_OPTION) {
                User selectedUser = (User) userCombo.getSelectedItem();
                if (selectedUser != null) {
                    storeService.removeEmployeeFromStore(currentUser, storeId, selectedUser.getId());
                    JOptionPane.showMessageDialog(this, "Employee removed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (StoreService.ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @Override
    public void refresh() {
        loadStores();
    }
}
