package com.istore.gui;

import com.istore.model.Item;
import com.istore.model.Store;
import com.istore.model.User;
import com.istore.service.InventoryService;
import com.istore.service.SessionManager;
import com.istore.service.StoreService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * The main inventory screen - pick a store, see its items, adjust quantities.
 * Everyone can update stock levels, but only admins can add/edit/delete items.
 */
public class InventoryPanel extends JPanel implements RefreshablePanel {
    
    private final InventoryService inventoryService;
    private final StoreService storeService;
    private final User currentUser;
    
    private JComboBox<Store> storeComboBox;
    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public InventoryPanel() {
        this.inventoryService = new InventoryService();
        this.storeService = new StoreService();
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initializeUI();
        loadStores();
    }
    
    // Build the whole panel layout
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top section with store picker and search
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        
        JLabel titleLabel = new JLabel("Inventory Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Store dropdown
        JPanel storeSelectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        storeSelectionPanel.add(new JLabel("Select Store:"));
        storeComboBox = new JComboBox<>();
        storeComboBox.setPreferredSize(new Dimension(250, 25));
        storeComboBox.addActionListener(e -> loadItems());
        storeSelectionPanel.add(storeComboBox);
        
        // Search box
        storeSelectionPanel.add(Box.createHorizontalStrut(20));
        storeSelectionPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchField.addActionListener(e -> searchItems());
        storeSelectionPanel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchItems());
        storeSelectionPanel.add(searchButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadItems();
        });
        storeSelectionPanel.add(clearButton);
        
        headerPanel.add(storeSelectionPanel, BorderLayout.CENTER);
        
        // Buttons on the right
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (currentUser.isAdmin()) {
            JButton addButton = new JButton("Add Item");
            addButton.addActionListener(e -> addItem());
            buttonPanel.add(addButton);
        }
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadItems());
        buttonPanel.add(refreshButton);
        
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // The items table
        String[] columns = {"ID", "Name", "Price", "Quantity", "In Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Double.class;
                if (columnIndex == 3) return Integer.class;
                return String.class;
            }
        };
        
        itemsTable = new JTable(tableModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemsTable.getTableHeader().setReorderingAllowed(false);
        
        // Nice column widths
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        itemsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(itemsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Action buttons at the bottom
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Everyone can adjust stock
        JButton increaseButton = new JButton("Increase Stock");
        increaseButton.addActionListener(e -> adjustQuantity(true));
        actionsPanel.add(increaseButton);
        
        JButton decreaseButton = new JButton("Decrease Stock");
        decreaseButton.addActionListener(e -> adjustQuantity(false));
        actionsPanel.add(decreaseButton);
        
        // Admin-only item management
        if (currentUser.isAdmin()) {
            JButton editButton = new JButton("Edit Item");
            editButton.addActionListener(e -> editItem());
            actionsPanel.add(editButton);
            
            JButton deleteButton = new JButton("Delete Item");
            deleteButton.addActionListener(e -> deleteItem());
            actionsPanel.add(deleteButton);
        }
        
        add(actionsPanel, BorderLayout.SOUTH);
    }
    
    // Fill the store dropdown
    private void loadStores() {
        storeComboBox.removeAllItems();
        
        try {
            List<Store> stores = storeService.getStores(currentUser);
            
            for (Store store : stores) {
                storeComboBox.addItem(store);
            }
            
            if (!stores.isEmpty()) {
                loadItems();
            }
            
        } catch (StoreService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading stores: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Load all items for whichever store is selected
    private void loadItems() {
        tableModel.setRowCount(0);
        
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            return;
        }
        
        try {
            List<Item> items = inventoryService.getItemsByStore(currentUser, selectedStore.getId());
            
            for (Item item : items) {
                Object[] row = {
                    item.getId(),
                    item.getName(),
                    String.format("$%.2f", item.getPrice()),
                    item.getQuantity(),
                    item.isInStock() ? "Yes" : "No"
                };
                tableModel.addRow(row);
            }
            
        } catch (InventoryService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading items: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Filter items by name
    private void searchItems() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadItems();
            return;
        }
        
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            return;
        }
        
        tableModel.setRowCount(0);
        
        try {
            List<Item> items = inventoryService.searchItems(currentUser, selectedStore.getId(), searchTerm);
            
            for (Item item : items) {
                Object[] row = {
                    item.getId(),
                    item.getName(),
                    String.format("$%.2f", item.getPrice()),
                    item.getQuantity(),
                    item.isInStock() ? "Yes" : "No"
                };
                tableModel.addRow(row);
            }
            
        } catch (InventoryService.ServiceException e) {
            JOptionPane.showMessageDialog(this,
                    "Error searching items: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Pop up a form to create a new item
    private void addItem() {
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            JOptionPane.showMessageDialog(this, "Please select a store first.", "No Store Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField("0");
        
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Initial Quantity:"));
        panel.add(quantityField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Item", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());
                
                inventoryService.createItem(currentUser, selectedStore.getId(), name, price, quantity);
                loadItems();
                JOptionPane.showMessageDialog(this, "Item added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and quantity.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (InventoryService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Bump stock up or down
    private void adjustQuantity(boolean increase) {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);
        int currentQty = (int) tableModel.getValueAt(selectedRow, 3);
        
        String message = increase ? 
            "Enter quantity to add to " + itemName + " (current: " + currentQty + "):" :
            "Enter quantity to remove from " + itemName + " (current: " + currentQty + "):";
        
        String input = JOptionPane.showInputDialog(this, message, increase ? "Add Stock" : "Remove Stock", JOptionPane.PLAIN_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                int amount = Integer.parseInt(input.trim());
                
                if (increase) {
                    inventoryService.increaseQuantity(currentUser, itemId, amount);
                } else {
                    inventoryService.decreaseQuantity(currentUser, itemId, amount);
                }
                
                loadItems();
                JOptionPane.showMessageDialog(this, "Stock updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (InventoryService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Change name or price of an existing item
    private void editItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentName = (String) tableModel.getValueAt(selectedRow, 1);
        String priceStr = (String) tableModel.getValueAt(selectedRow, 2);
        double currentPrice = Double.parseDouble(priceStr.replace("$", ""));
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField nameField = new JTextField(currentName);
        JTextField priceField = new JTextField(String.format("%.2f", currentPrice));
        
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Item", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String newName = nameField.getText().trim();
                double newPrice = Double.parseDouble(priceField.getText().trim());
                
                inventoryService.updateItem(currentUser, itemId, newName, newPrice);
                loadItems();
                JOptionPane.showMessageDialog(this, "Item updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid price.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (InventoryService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Remove an item from the store entirely
    private void deleteItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete: " + itemName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                inventoryService.deleteItem(currentUser, itemId);
                loadItems();
                JOptionPane.showMessageDialog(this, "Item deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (InventoryService.ServiceException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    @Override
    public void refresh() {
        loadStores();
    }
}
