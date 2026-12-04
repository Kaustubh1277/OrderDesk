package com.orderdesk.view;

import com.orderdesk.dao.MenuDAO;
import com.orderdesk.model.MenuItem;
import com.orderdesk.util.UITheme;
import com.orderdesk.util.Validation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

public class MenuManagement extends JPanel {
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField txtName;
    private final JTextField txtPrice;
    private final JTextField txtSearch;
    private final JComboBox<String> cbCategory;
    private final JComboBox<String> cbAvailability;
    private final MenuDAO menuDAO;
    private final JLabel lblStatus;
    private int selectedItemId = -1;

    public MenuManagement() {
        menuDAO = new MenuDAO();
        setLayout(new BorderLayout(12, 12));
        UITheme.stylePage(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField();
        UITheme.fixInputHeight(txtName, 200);
        cbCategory = new JComboBox<>(new String[]{"Starter", "Main Course", "Fast Food", "Beverages", "Desserts"});
        UITheme.fixInputHeight(cbCategory, 180);
        txtPrice = new JTextField();
        UITheme.fixInputHeight(txtPrice, 120);
        cbAvailability = new JComboBox<>(new String[]{"Available", "Unavailable"});
        UITheme.fixInputHeight(cbAvailability, 180);

        JLabel lblName = new JLabel("Item Name");
        lblName.setFont(UITheme.BODY);
        JLabel lblCategory = new JLabel("Category");
        lblCategory.setFont(UITheme.BODY);
        JLabel lblPrice = new JLabel("Price (Rs)");
        lblPrice.setFont(UITheme.BODY);
        JLabel lblAvailability = new JLabel("Availability");
        lblAvailability.setFont(UITheme.BODY);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; gbc.insets = new Insets(4, 0, 6, 10); formPanel.add(lblName, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = new Insets(4, 0, 6, 20); formPanel.add(txtName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.insets = new Insets(4, 0, 6, 10); formPanel.add(lblCategory, gbc);
        gbc.gridx = 3; gbc.weightx = 0.7; gbc.insets = new Insets(4, 0, 6, 0); formPanel.add(cbCategory, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; gbc.insets = new Insets(4, 0, 4, 10); formPanel.add(lblPrice, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = new Insets(4, 0, 4, 20); formPanel.add(txtPrice, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.insets = new Insets(4, 0, 4, 10); formPanel.add(lblAvailability, gbc);
        gbc.gridx = 3; gbc.weightx = 0.7; gbc.insets = new Insets(4, 0, 4, 0); formPanel.add(cbAvailability, gbc);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        JButton btnAdd = UITheme.primaryButton("Add Item");
        btnAdd.setPreferredSize(new Dimension(98, UITheme.CONTROL_HEIGHT));
        JButton btnUpdate = UITheme.button("Update");
        btnUpdate.setPreferredSize(new Dimension(96, UITheme.CONTROL_HEIGHT));
        JButton btnDelete = UITheme.dangerButton("Delete");
        btnDelete.setPreferredSize(new Dimension(92, UITheme.CONTROL_HEIGHT));
        JButton btnClear = UITheme.button("Clear");
        btnClear.setPreferredSize(new Dimension(78, UITheme.CONTROL_HEIGHT));

        leftActions.add(btnAdd);
        leftActions.add(btnUpdate);
        leftActions.add(btnDelete);
        leftActions.add(btnClear);

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightSearch.setOpaque(false);
        txtSearch = new JTextField(14);
        UITheme.fixInputHeight(txtSearch, 160);
        JButton btnSearch = UITheme.button("Search");
        btnSearch.setPreferredSize(new Dimension(88, UITheme.CONTROL_HEIGHT));
        rightSearch.add(txtSearch);
        rightSearch.add(btnSearch);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        toolbar.add(leftActions, BorderLayout.WEST);
        toolbar.add(rightSearch, BorderLayout.EAST);

        JPanel topCard = UITheme.cardPanel();
        topCard.setLayout(new BorderLayout(0, 4));
        topCard.add(formPanel, BorderLayout.CENTER);
        topCard.add(toolbar, BorderLayout.SOUTH);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(UITheme.title("Menu Management"), BorderLayout.NORTH);
        north.add(topCard, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Category", "Price", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setMaxWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setMaxWidth(140);
        UITheme.alignColumn(table, 0, SwingConstants.CENTER);
        UITheme.alignColumn(table, 3, SwingConstants.RIGHT);
        UITheme.alignColumn(table, 4, SwingConstants.CENTER);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.BODY);
        lblStatus.setForeground(UITheme.MUTED);
        add(lblStatus, BorderLayout.SOUTH);

        refreshData();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedItemId = (int) tableModel.getValueAt(row, 0);
                txtName.setText(tableModel.getValueAt(row, 1).toString());
                cbCategory.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                txtPrice.setText(tableModel.getValueAt(row, 3).toString().replace("Rs ", "").trim());
                cbAvailability.setSelectedItem(tableModel.getValueAt(row, 4).toString());
            }
        });

        btnAdd.addActionListener(evt -> addItem());
        btnUpdate.addActionListener(evt -> updateItem());
        btnDelete.addActionListener(evt -> deleteItem());
        btnClear.addActionListener(evt -> clearForm());
        btnSearch.addActionListener(evt -> loadTableData(txtSearch.getText()));
        txtSearch.addActionListener(evt -> loadTableData(txtSearch.getText()));
    }

    public void refreshData() {
        loadTableData(txtSearch == null ? "" : txtSearch.getText());
    }

    private void addItem() {
        if (!formIsValid()) {
            return;
        }
        try {
            boolean success = menuDAO.addMenuItem(
                txtName.getText().trim(),
                cbCategory.getSelectedItem().toString(),
                Double.parseDouble(txtPrice.getText().trim()),
                cbAvailability.getSelectedItem().toString().equals("Available")
            );
            if (success) {
                JOptionPane.showMessageDialog(this, "Item added successfully!");
                txtSearch.setText("");
                loadTableData("");
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "The menu item was not added.", "Add Item Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showDatabaseError("add the menu item", ex);
        }
    }

    private void updateItem() {
        if (selectedItemId == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!formIsValid()) {
            return;
        }
        try {
            boolean success = menuDAO.updateMenuItem(
                selectedItemId,
                txtName.getText().trim(),
                cbCategory.getSelectedItem().toString(),
                Double.parseDouble(txtPrice.getText().trim()),
                cbAvailability.getSelectedItem().toString().equals("Available")
            );
            if (success) {
                JOptionPane.showMessageDialog(this, "Item updated successfully!");
                loadTableData(txtSearch.getText());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "The menu item was not updated.", "Update Item Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showDatabaseError("update the menu item", ex);
        }
    }

    private void deleteItem() {
        if (selectedItemId == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this menu item? Related order lines that use it will also be removed.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean success = menuDAO.deleteMenuItem(selectedItemId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Item deleted successfully!");
                loadTableData(txtSearch.getText());
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "The menu item was not deleted.", "Delete Item Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showDatabaseError("delete the menu item", ex);
        }
    }

    private boolean formIsValid() {
        return !Validation.isEmpty(this, txtName.getText(), "Item Name")
            && !Validation.isEmpty(this, txtPrice.getText(), "Price")
            && Validation.isValidPrice(this, txtPrice.getText());
    }

    private void loadTableData(String keyword) {
        tableModel.setRowCount(0);
        List<MenuItem> list;
        try {
            list = menuDAO.searchMenuItems(keyword);
        } catch (SQLException ex) {
            lblStatus.setText("Could not load menu items.");
            showDatabaseError("load menu items", ex);
            return;
        }
        for (MenuItem item : list) {
            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                UITheme.money(item.getPrice()),
                item.isAvailable() ? "Available" : "Unavailable"
            });
        }
        if (list.isEmpty()) {
            lblStatus.setText("No menu items found.");
        } else {
            lblStatus.setText(list.size() + " item(s) listed.");
        }
    }

    private void showDatabaseError(String action, SQLException error) {
        JOptionPane.showMessageDialog(
            this,
            "Could not " + action + ": " + error.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void clearForm() {
        selectedItemId = -1;
        txtName.setText("");
        txtPrice.setText("");
        cbCategory.setSelectedIndex(0);
        cbAvailability.setSelectedIndex(0);
        table.clearSelection();
    }
}
