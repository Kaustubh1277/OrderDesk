package com.orderdesk.view;

import com.orderdesk.dao.BillDAO;
import com.orderdesk.dao.OrderDAO;
import com.orderdesk.model.Order;
import com.orderdesk.model.OrderItem;
import com.orderdesk.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Billing extends JPanel {
    private final JComboBox<String> cbOrders;
    private final JTextField txtOrderId;
    private final JTextArea txtReceipt;
    private final OrderDAO orderDAO;
    private final BillDAO billDAO;
    private final List<Order> orders = new ArrayList<>();
    private BigDecimal currentSubtotal = BigDecimal.ZERO;
    private BigDecimal currentTax = BigDecimal.ZERO;
    private BigDecimal currentTotal = BigDecimal.ZERO;
    private int loadedOrderId = -1;
    private boolean hasLoadedItems = false;
    private boolean isRefreshing = false;

    public Billing() {
        orderDAO = new OrderDAO();
        billDAO = new BillDAO();

        setLayout(new BorderLayout(12, 12));
        UITheme.stylePage(this);

        cbOrders = new JComboBox<>();
        UITheme.fixInputHeight(cbOrders, 290);
        txtOrderId = new JTextField(7);
        UITheme.fixInputHeight(txtOrderId, 76);

        JButton btnLoad = UITheme.primaryButton("Load Order");
        btnLoad.setPreferredSize(new Dimension(115, UITheme.CONTROL_HEIGHT));
        JButton btnGenerateBill = UITheme.button("Generate Bill");
        btnGenerateBill.setPreferredSize(new Dimension(130, UITheme.CONTROL_HEIGHT));
        JButton btnCompletePayment = UITheme.successButton("Complete Payment");
        btnCompletePayment.setPreferredSize(new Dimension(160, UITheme.CONTROL_HEIGHT));
        JButton btnPrint = UITheme.button("Print Bill");
        btnPrint.setPreferredSize(new Dimension(110, UITheme.CONTROL_HEIGHT));

        JPanel selectRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        selectRow.setOpaque(false);
        JLabel lblOrders = new JLabel("Order");
        lblOrders.setFont(UITheme.BODY);
        JLabel lblOrId = new JLabel("or ID");
        lblOrId.setFont(UITheme.BODY);
        selectRow.add(lblOrders);
        selectRow.add(cbOrders);
        selectRow.add(lblOrId);
        selectRow.add(txtOrderId);
        selectRow.add(btnLoad);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);
        actionRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        actionRow.add(btnGenerateBill);
        actionRow.add(btnCompletePayment);
        actionRow.add(btnPrint);

        JPanel topCard = UITheme.cardPanel();
        topCard.setLayout(new BorderLayout(0, 2));
        topCard.add(selectRow, BorderLayout.NORTH);
        topCard.add(actionRow, BorderLayout.SOUTH);

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(UITheme.title("Billing & Payment"), BorderLayout.NORTH);
        header.add(topCard, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        txtReceipt = new JTextArea();
        txtReceipt.setFont(UITheme.MONO);
        txtReceipt.setBackground(Color.WHITE);
        txtReceipt.setForeground(UITheme.TEXT);
        txtReceipt.setEditable(false);
        txtReceipt.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JScrollPane receiptScroll = new JScrollPane(txtReceipt);
        receiptScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(receiptScroll, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> loadOrderByInput(true));
        txtOrderId.addActionListener(e -> loadOrderByInput(true));
        btnGenerateBill.addActionListener(e -> generateBill());
        btnCompletePayment.addActionListener(e -> completePayment());
        btnPrint.addActionListener(e -> printBill());

        cbOrders.addActionListener(e -> {
            if (isRefreshing) {
                return;
            }
            int index = cbOrders.getSelectedIndex();
            if (index >= 0 && index < orders.size()) {
                int selectedId = orders.get(index).getOrderId();
                txtOrderId.setText(String.valueOf(selectedId));
                loadOrder(selectedId, false);
            }
        });

        refreshOrders();
    }

    public void refreshOrders() {
        int previousOrderId = loadedOrderId;
        isRefreshing = true;
        int selectedIndex = -1;
        try {
            orders.clear();
            orders.addAll(orderDAO.getAllOrders());
            cbOrders.removeAllItems();
            int firstActiveIndex = -1;
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                cbOrders.addItem("Order #" + order.getOrderId() + "  |  Table " + order.getTableId() + "  |  " + order.getStatus());
                if (order.getOrderId() == previousOrderId) {
                    selectedIndex = i;
                }
                if (firstActiveIndex == -1 && "ACTIVE".equalsIgnoreCase(order.getStatus())) {
                    firstActiveIndex = i;
                }
            }
            if (selectedIndex == -1) {
                selectedIndex = firstActiveIndex >= 0 ? firstActiveIndex : (orders.isEmpty() ? -1 : 0);
            }
            if (selectedIndex >= 0) {
                cbOrders.setSelectedIndex(selectedIndex);
                txtOrderId.setText(String.valueOf(orders.get(selectedIndex).getOrderId()));
            } else {
                txtOrderId.setText("");
            }
        } finally {
            isRefreshing = false;
        }

        if (selectedIndex >= 0) {
            loadOrder(orders.get(selectedIndex).getOrderId(), false);
        } else {
            loadedOrderId = -1;
            hasLoadedItems = false;
            txtReceipt.setText("No orders found yet.\nCreate an order from Table Management to start billing.");
        }
    }

    private void loadOrderByInput(boolean interactive) {
        String raw = txtOrderId.getText().trim();
        if (raw.isEmpty()) {
            int selectedIndex = cbOrders.getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < orders.size()) {
                int id = orders.get(selectedIndex).getOrderId();
                txtOrderId.setText(String.valueOf(id));
                loadOrder(id, interactive);
            } else if (interactive) {
                JOptionPane.showMessageDialog(this, "Enter or select an Order ID.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        try {
            int orderId = Integer.parseInt(raw);
            syncComboSelection(orderId);
            loadOrder(orderId, interactive);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric Order ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void syncComboSelection(int orderId) {
        isRefreshing = true;
        try {
            for (int i = 0; i < orders.size(); i++) {
                if (orders.get(i).getOrderId() == orderId) {
                    cbOrders.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            isRefreshing = false;
        }
    }

    private void loadOrder(int orderId, boolean interactive) {
        hasLoadedItems = false;
        try {
            Integer tableId = orderDAO.getTableIdForOrder(orderId);
            if (tableId == null) {
                loadedOrderId = -1;
                txtReceipt.setText("");
                if (interactive) {
                    JOptionPane.showMessageDialog(this, "Order ID #" + orderId + " was not found.", "Order Not Found", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            loadedOrderId = orderId;
            List<OrderItem> items = orderDAO.getOrderItems(orderId);
            if (items.isEmpty()) {
                currentSubtotal = BigDecimal.ZERO;
                currentTax = BigDecimal.ZERO;
                currentTotal = BigDecimal.ZERO;
                txtReceipt.setText(
                    "==========================================\n"
                    + "             ORDERDESK RECEIPT\n"
                    + "==========================================\n"
                    + "Order ID : " + orderId + "\n"
                    + "Table    : " + tableId + "\n"
                    + "------------------------------------------\n"
                    + "No items added to this order yet.\n"
                    + "Add items in Order Management first.\n"
                    + "==========================================\n"
                );
                if (interactive) {
                    JOptionPane.showMessageDialog(this, "No items found for Order ID #" + orderId, "Empty Order", JOptionPane.INFORMATION_MESSAGE);
                }
                return;
            }

            currentSubtotal = BigDecimal.ZERO;
            StringBuilder sb = new StringBuilder();
            sb.append("==========================================\n");
            sb.append("             ORDERDESK RECEIPT\n");
            sb.append("==========================================\n");
            sb.append("Order ID : ").append(orderId).append("\n");
            sb.append("Table    : ").append(tableId).append("\n");
            sb.append("------------------------------------------\n");
            sb.append(String.format("%-20s %4s %16s%n", "Item", "Qty", "Amount"));
            sb.append("------------------------------------------\n");

            for (OrderItem oi : items) {
                BigDecimal itemTotal = oi.getUnitPrice().multiply(new BigDecimal(oi.getQuantity()));
                currentSubtotal = currentSubtotal.add(itemTotal);
                String name = oi.getItemName();
                if (name.length() > 20) {
                    name = name.substring(0, 18) + "..";
                }
                sb.append(String.format("%-20s %4d %16s%n", name, oi.getQuantity(), UITheme.money(itemTotal)));
            }

            currentSubtotal = currentSubtotal.setScale(2, RoundingMode.HALF_UP);
            currentTax = currentSubtotal.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            currentTotal = currentSubtotal.add(currentTax).setScale(2, RoundingMode.HALF_UP);
            hasLoadedItems = true;

            sb.append("------------------------------------------\n");
            sb.append(String.format("%-25s %16s%n", "Subtotal:", UITheme.money(currentSubtotal)));
            sb.append(String.format("%-25s %16s%n", "Tax (5%):", UITheme.money(currentTax)));
            sb.append(String.format("%-25s %16s%n", "Final Amount:", UITheme.money(currentTotal)));
            sb.append("==========================================\n");
            if (billDAO.isBillPaid(orderId)) {
                sb.append("Status   : PAID\n");
                sb.append("Thank you for dining with us!\n");
            } else if (billDAO.isBillGenerated(orderId)) {
                billDAO.updateUnpaidBill(orderId, currentSubtotal, currentTax, currentTotal);
                sb.append("Status   : BILL GENERATED (UNPAID)\n");
            } else {
                sb.append("Status   : PENDING BILL\n");
            }

            txtReceipt.setText(sb.toString());
            txtReceipt.setCaretPosition(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the order: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateBill() {
        if (loadedOrderId == -1 || !hasLoadedItems) {
            JOptionPane.showMessageDialog(this, "Load a non-empty order first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (billDAO.isBillPaid(loadedOrderId)) {
            JOptionPane.showMessageDialog(this, "This order is already paid.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (billDAO.isBillGenerated(loadedOrderId)) {
            billDAO.updateUnpaidBill(loadedOrderId, currentSubtotal, currentTax, currentTotal);
            loadOrder(loadedOrderId, false);
            JOptionPane.showMessageDialog(this, "Unpaid bill synced with latest order items.", "Bill Updated", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        boolean success = billDAO.saveBill(loadedOrderId, currentSubtotal, currentTax, currentTotal);
        if (success) {
            JOptionPane.showMessageDialog(this, "Bill saved. You can now complete payment.");
            loadOrder(loadedOrderId, false);
        } else {
            JOptionPane.showMessageDialog(this, "Could not save the bill.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completePayment() {
        if (loadedOrderId == -1 || !hasLoadedItems) {
            JOptionPane.showMessageDialog(this, "Load a non-empty order first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (billDAO.isBillPaid(loadedOrderId)) {
            JOptionPane.showMessageDialog(this, "This order is already paid.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!billDAO.isBillGenerated(loadedOrderId)) {
            boolean saved = billDAO.saveBill(loadedOrderId, currentSubtotal, currentTax, currentTotal);
            if (!saved) {
                JOptionPane.showMessageDialog(this, "Could not generate the bill before payment.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            billDAO.updateUnpaidBill(loadedOrderId, currentSubtotal, currentTax, currentTotal);
        }
        boolean success = billDAO.completePayment(loadedOrderId);
        if (success) {
            JOptionPane.showMessageDialog(this, "Payment completed. The table is now free.");
            refreshOrders();
        } else {
            JOptionPane.showMessageDialog(this, "Payment could not be completed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printBill() {
        if (txtReceipt.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load a bill before printing.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            txtReceipt.print();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Printing failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
