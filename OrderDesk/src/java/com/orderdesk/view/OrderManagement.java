package com.orderdesk.view;

import com.orderdesk.dao.BillDAO;
import com.orderdesk.dao.MenuDAO;
import com.orderdesk.dao.OrderDAO;
import com.orderdesk.dao.TableDAO;
import com.orderdesk.model.MenuItem;
import com.orderdesk.model.OrderItem;
import com.orderdesk.model.RestaurantTable;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderManagement extends JPanel {
    private final JComboBox<String> cbTables;
    private final JComboBox<String> cbMenuItems;
    private final JTextField txtQuantity;
    private final DefaultTableModel orderTableModel;
    private final JLabel lblSubtotal;
    private final JLabel lblOrderStatus;
    private final OrderDAO orderDAO;
    private final TableDAO tableDAO;
    private final MenuDAO menuDAO;
    private final BillDAO billDAO;
    private int currentOrderId = -1;
    private boolean isUpdatingCombos = false;
    private final List<RestaurantTable> tableList = new ArrayList<>();
    private List<MenuItem> menuList = new ArrayList<>();

    public OrderManagement() {
        orderDAO = new OrderDAO();
        tableDAO = new TableDAO();
        menuDAO = new MenuDAO();
        billDAO = new BillDAO();

        setLayout(new BorderLayout(12, 12));
        UITheme.stylePage(this);

        cbTables = new JComboBox<>();
        UITheme.fixInputHeight(cbTables, 260);
        JButton btnLoadOrder = UITheme.primaryButton("Load Order");
        btnLoadOrder.setPreferredSize(new Dimension(130, UITheme.CONTROL_HEIGHT));

        cbMenuItems = new JComboBox<>();
        UITheme.fixInputHeight(cbMenuItems, 260);
        txtQuantity = new JTextField("1", 4);
        UITheme.fixInputHeight(txtQuantity, 56);
        txtQuantity.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnAddItem = UITheme.primaryButton("Add Item");
        btnAddItem.setPreferredSize(new Dimension(130, UITheme.CONTROL_HEIGHT));

        JPanel formCard = UITheme.cardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTable = new JLabel("Table");
        lblTable.setFont(UITheme.BODY);
        JLabel lblFood = new JLabel("Food Item");
        lblFood.setFont(UITheme.BODY);
        JLabel lblQty = new JLabel("Qty");
        lblQty.setFont(UITheme.BODY);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 8, 12); formCard.add(lblTable, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = new Insets(2, 0, 8, 16); formCard.add(cbTables, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 8, 6); formCard.add(new JLabel(""), gbc);
        gbc.gridx = 3; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 8, 12); formCard.add(new JLabel(""), gbc);
        gbc.gridx = 4; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 8, 0); formCard.add(btnLoadOrder, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 2, 12); formCard.add(lblFood, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = new Insets(2, 0, 2, 16); formCard.add(cbMenuItems, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 2, 6); formCard.add(lblQty, gbc);
        gbc.gridx = 3; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 2, 12); formCard.add(txtQuantity, gbc);
        gbc.gridx = 4; gbc.weightx = 0; gbc.insets = new Insets(2, 0, 2, 0); formCard.add(btnAddItem, gbc);

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(UITheme.title("Order Management"), BorderLayout.NORTH);
        header.add(formCard, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        orderTableModel = new DefaultTableModel(new String[]{"Order Item ID", "Item Name", "Quantity", "Unit Price", "Total Price"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable orderTable = new JTable(orderTableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(orderTable);
        orderTable.getColumnModel().getColumn(0).setMaxWidth(115);
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(2).setMaxWidth(95);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(3).setMaxWidth(135);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(115);
        orderTable.getColumnModel().getColumn(4).setMaxWidth(135);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        UITheme.alignColumn(orderTable, 0, SwingConstants.CENTER);
        UITheme.alignColumn(orderTable, 2, SwingConstants.CENTER);
        UITheme.alignColumn(orderTable, 3, SwingConstants.RIGHT);
        UITheme.alignColumn(orderTable, 4, SwingConstants.RIGHT);

        JScrollPane scroll = new JScrollPane(orderTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        JPanel bottomCard = UITheme.cardPanel();
        bottomCard.setLayout(new BorderLayout(12, 0));
        lblOrderStatus = new JLabel("Select an occupied table to work on its order.");
        lblOrderStatus.setFont(UITheme.BODY);
        lblOrderStatus.setForeground(UITheme.MUTED);

        lblSubtotal = new JLabel("Subtotal: " + UITheme.money(BigDecimal.ZERO));
        lblSubtotal.setFont(UITheme.SECTION);
        lblSubtotal.setForeground(UITheme.TEXT);

        JButton btnRemoveItem = UITheme.dangerButton("Remove Selected Item");
        btnRemoveItem.setPreferredSize(new Dimension(180, UITheme.CONTROL_HEIGHT));

        JPanel orderActionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        orderActionsPanel.setOpaque(false);
        orderActionsPanel.add(lblSubtotal);
        orderActionsPanel.add(btnRemoveItem);

        bottomCard.add(lblOrderStatus, BorderLayout.CENTER);
        bottomCard.add(orderActionsPanel, BorderLayout.EAST);
        add(bottomCard, BorderLayout.SOUTH);

        loadTablesCombo(null);
        loadMenuCombo();

        cbTables.addActionListener(e -> {
            if (!isUpdatingCombos && cbTables.getSelectedIndex() >= 0) {
                loadSelectedTableOrder();
            }
        });
        btnLoadOrder.addActionListener(e -> loadSelectedTableOrder());
        btnAddItem.addActionListener(e -> addSelectedItem());
        txtQuantity.addActionListener(e -> addSelectedItem());
        btnRemoveItem.addActionListener(e -> {
            if (currentOrderId == -1 || !orderDAO.isOrderActive(currentOrderId)) {
                JOptionPane.showMessageDialog(this, "No active order is loaded.", "Error", JOptionPane.ERROR_MESSAGE);
                refreshView();
                return;
            }
            int row = orderTable.getSelectedRow();
            if (row >= 0) {
                int orderItemId = (int) orderTableModel.getValueAt(row, 0);
                if (orderDAO.removeOrderItem(orderItemId)) {
                    BigDecimal subtotal = loadOrderItems();
                    syncUnpaidBill(subtotal);
                    lblOrderStatus.setText("Item removed from Order #" + currentOrderId + ".");
                } else {
                    JOptionPane.showMessageDialog(this, "Could not remove the item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select an item in the table to remove.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void refreshView() {
        Integer selectedTableId = getSelectedTableId();
        loadTablesCombo(selectedTableId);
        loadMenuCombo();
        if (cbTables.getSelectedIndex() >= 0) {
            loadSelectedTableOrder();
        } else {
            resetOrderDisplay("No tables available.");
        }
    }

    public void openOrderForTable(int tableId) {
        loadTablesCombo(tableId);
        loadMenuCombo();
        loadSelectedTableOrder();
    }

    public void loadTablesCombo() {
        loadTablesCombo(getSelectedTableId());
    }

    private void loadTablesCombo(Integer preferredTableId) {
        isUpdatingCombos = true;
        try {
            cbTables.removeAllItems();
            tableList.clear();
            int preferredIndex = -1;
            int firstOccupiedIndex = -1;
            List<RestaurantTable> tables = tableDAO.getAllTables();
            for (int i = 0; i < tables.size(); i++) {
                RestaurantTable t = tables.get(i);
                tableList.add(t);
                cbTables.addItem("Table " + t.getTableId() + " (" + t.getStatus() + ")");
                if (preferredTableId != null && t.getTableId() == preferredTableId) {
                    preferredIndex = i;
                }
                if (firstOccupiedIndex == -1 && !"FREE".equalsIgnoreCase(t.getStatus())) {
                    firstOccupiedIndex = i;
                }
            }
            if (preferredIndex >= 0) {
                cbTables.setSelectedIndex(preferredIndex);
            } else if (firstOccupiedIndex >= 0) {
                cbTables.setSelectedIndex(firstOccupiedIndex);
            } else if (!tableList.isEmpty()) {
                cbTables.setSelectedIndex(0);
            }
        } finally {
            isUpdatingCombos = false;
        }
    }

    public void loadMenuCombo() {
        cbMenuItems.removeAllItems();
        menuList = new ArrayList<>();
        try {
            for (MenuItem item : menuDAO.getAllMenuItems()) {
                if (item.isAvailable()) {
                    menuList.add(item);
                    cbMenuItems.addItem(item.getItemName() + " - " + UITheme.money(item.getPrice()));
                }
            }
        } catch (SQLException ex) {
            lblOrderStatus.setText("Could not load food items: " + ex.getMessage());
        }
    }

    private Integer getSelectedTableId() {
        int index = cbTables.getSelectedIndex();
        if (index >= 0 && index < tableList.size()) {
            return tableList.get(index).getTableId();
        }
        return null;
    }

    private void loadSelectedTableOrder() {
        int index = cbTables.getSelectedIndex();
        if (index < 0 || index >= tableList.size()) {
            resetOrderDisplay("Select a table first.");
            return;
        }
        RestaurantTable table = tableList.get(index);
        currentOrderId = orderDAO.getActiveOrderIdForTable(table.getTableId());
        if (currentOrderId != -1) {
            loadOrderItems();
            if (orderTableModel.getRowCount() == 0) {
                lblOrderStatus.setText("Order #" + currentOrderId + " (Table " + table.getTableId() + ") is empty. Add food items above.");
            } else {
                lblOrderStatus.setText("Active Order #" + currentOrderId + " loaded for Table " + table.getTableId() + ".");
            }
        } else {
            resetOrderDisplay("No active order for Table " + table.getTableId() + ". Start one in Table Management.");
        }
    }

    private void resetOrderDisplay(String statusText) {
        currentOrderId = -1;
        orderTableModel.setRowCount(0);
        lblSubtotal.setText("Subtotal: " + UITheme.money(BigDecimal.ZERO));
        lblOrderStatus.setText(statusText);
    }

    private void addSelectedItem() {
        if (currentOrderId == -1 || !orderDAO.isOrderActive(currentOrderId)) {
            JOptionPane.showMessageDialog(this, "Load an active table order first.", "Error", JOptionPane.ERROR_MESSAGE);
            refreshView();
            return;
        }
        if (Validation.isEmpty(this, txtQuantity.getText(), "Quantity")
                || !Validation.isValidQuantity(this, txtQuantity.getText())) {
            return;
        }
        int menuIndex = cbMenuItems.getSelectedIndex();
        if (menuIndex < 0) {
            String message = menuList.isEmpty()
                ? "No available food items. Add or mark a menu item as available in Menu Management first."
                : "Select a food item before clicking Add Item.";
            JOptionPane.showMessageDialog(this, message, "No Food Item Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        MenuItem selectedItem = menuList.get(menuIndex);
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        try {
            boolean success = orderDAO.addItemToOrder(currentOrderId, selectedItem.getItemId(), qty, selectedItem.getPrice());
            if (success) {
                BigDecimal subtotal = loadOrderItems();
                syncUnpaidBill(subtotal);
                txtQuantity.setText("1");
                lblOrderStatus.setText("Added " + qty + "x " + selectedItem.getItemName() + " to Order #" + currentOrderId + ".");
            } else {
                JOptionPane.showMessageDialog(this, "The food item was not added to the order.", "Add Item Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not add the food item: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal loadOrderItems() {
        orderTableModel.setRowCount(0);
        List<OrderItem> items;
        try {
            items = orderDAO.getOrderItems(currentOrderId);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load order items: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return BigDecimal.ZERO;
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem oi : items) {
            BigDecimal total = oi.getUnitPrice().multiply(new BigDecimal(oi.getQuantity()));
            subtotal = subtotal.add(total);
            orderTableModel.addRow(new Object[]{
                oi.getOrderItemId(),
                oi.getItemName(),
                oi.getQuantity(),
                UITheme.money(oi.getUnitPrice()),
                UITheme.money(total)
            });
        }
        lblSubtotal.setText("Subtotal: " + UITheme.money(subtotal));
        return subtotal;
    }

    private void syncUnpaidBill(BigDecimal subtotal) {
        if (currentOrderId != -1 && billDAO.isBillGenerated(currentOrderId) && !billDAO.isBillPaid(currentOrderId)) {
            BigDecimal scaledSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
            BigDecimal tax = scaledSubtotal.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = scaledSubtotal.add(tax).setScale(2, RoundingMode.HALF_UP);
            billDAO.updateUnpaidBill(currentOrderId, scaledSubtotal, tax, total);
        }
    }
}
