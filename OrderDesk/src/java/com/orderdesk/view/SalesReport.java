package com.orderdesk.view;

import com.orderdesk.dao.SalesDAO;
import com.orderdesk.dao.SalesDAO.PaidBillSummary;
import com.orderdesk.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class SalesReport extends JPanel {
    private final JTextField txtDate;
    private final JLabel lblTotalSalesValue;
    private final JLabel lblCompletedOrdersValue;
    private final DefaultTableModel billsTableModel;
    private final JLabel lblStatus;
    private final SalesDAO salesDAO;

    public SalesReport() {
        salesDAO = new SalesDAO();
        setLayout(new BorderLayout(12, 12));
        UITheme.stylePage(this);

        txtDate = new JTextField(LocalDate.now().toString(), 11);
        UITheme.fixInputHeight(txtDate, 130);
        txtDate.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnToday = UITheme.button("Today");
        btnToday.setPreferredSize(new Dimension(84, UITheme.CONTROL_HEIGHT));
        JButton btnRefresh = UITheme.primaryButton("Generate Report");
        btnRefresh.setPreferredSize(new Dimension(150, UITheme.CONTROL_HEIGHT));

        JPanel filterCard = UITheme.cardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel lblDate = new JLabel("Date (YYYY-MM-DD)");
        lblDate.setFont(UITheme.BODY);
        filterCard.add(lblDate);
        filterCard.add(txtDate);
        filterCard.add(btnToday);
        filterCard.add(btnRefresh);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(0, 106));

        lblTotalSalesValue = createValueLabel("Rs 0.00");
        lblCompletedOrdersValue = createValueLabel("0");

        cardsPanel.add(wrapStatCard("Total Sales", lblTotalSalesValue, new Color(224, 242, 254), new Color(125, 211, 252)));
        cardsPanel.add(wrapStatCard("Completed Orders", lblCompletedOrdersValue, new Color(220, 252, 231), new Color(134, 239, 172)));

        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UITheme.title("Sales Report"), BorderLayout.NORTH);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(filterCard, BorderLayout.NORTH);
        topSection.add(cardsPanel, BorderLayout.SOUTH);
        northPanel.add(topSection, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        billsTableModel = new DefaultTableModel(
            new String[]{"Bill ID", "Order ID", "Table", "Subtotal", "Tax", "Total", "Paid Time"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable billsTable = new JTable(billsTableModel);
        UITheme.styleTable(billsTable);
        billsTable.getColumnModel().getColumn(0).setMaxWidth(85);
        billsTable.getColumnModel().getColumn(1).setMaxWidth(95);
        billsTable.getColumnModel().getColumn(2).setMaxWidth(85);
        UITheme.alignColumn(billsTable, 0, SwingConstants.CENTER);
        UITheme.alignColumn(billsTable, 1, SwingConstants.CENTER);
        UITheme.alignColumn(billsTable, 2, SwingConstants.CENTER);
        UITheme.alignColumn(billsTable, 3, SwingConstants.RIGHT);
        UITheme.alignColumn(billsTable, 4, SwingConstants.RIGHT);
        UITheme.alignColumn(billsTable, 5, SwingConstants.RIGHT);
        UITheme.alignColumn(billsTable, 6, SwingConstants.CENTER);

        JScrollPane scroll = new JScrollPane(billsTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.BODY);
        lblStatus.setForeground(UITheme.MUTED);
        add(lblStatus, BorderLayout.SOUTH);

        btnToday.addActionListener(e -> {
            txtDate.setText(LocalDate.now().toString());
            loadReport(txtDate.getText().trim());
        });
        btnRefresh.addActionListener(e -> loadReport(txtDate.getText().trim()));
        txtDate.addActionListener(e -> loadReport(txtDate.getText().trim()));

        loadReport(txtDate.getText().trim());
    }

    public void refreshReport() {
        if (txtDate.getText().trim().isEmpty()) {
            txtDate.setText(LocalDate.now().toString());
        }
        loadReport(txtDate.getText().trim());
    }

    private void loadReport(String date) {
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Enter the date as YYYY-MM-DD.", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return;
        }
        BigDecimal sales = salesDAO.getTotalSalesForDate(date);
        int orders = salesDAO.getCompletedOrdersCountForDate(date);
        List<PaidBillSummary> bills = salesDAO.getPaidBillsForDate(date);

        lblTotalSalesValue.setText(UITheme.money(sales));
        lblCompletedOrdersValue.setText(String.valueOf(orders));

        billsTableModel.setRowCount(0);
        SimpleDateFormat timeFmt = new SimpleDateFormat("hh:mm a");
        for (PaidBillSummary bill : bills) {
            String paidTime = bill.getPaidAt() != null ? timeFmt.format(bill.getPaidAt()) : "-";
            billsTableModel.addRow(new Object[]{
                bill.getBillId(),
                bill.getOrderId(),
                "Table " + bill.getTableId(),
                UITheme.money(bill.getSubtotal()),
                UITheme.money(bill.getTaxAmount()),
                UITheme.money(bill.getTotalAmount()),
                paidTime
            });
        }
        lblStatus.setText(bills.isEmpty()
            ? "No paid bills recorded for " + date + "."
            : bills.size() + " paid bill(s) recorded for " + date + ".");
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(UITheme.TEXT);
        return label;
    }

    private JPanel wrapStatCard(String caption, JLabel valueLabel, Color background, Color borderColor) {
        JLabel lblCaption = new JLabel(caption, SwingConstants.CENTER);
        lblCaption.setFont(UITheme.SECTION);
        lblCaption.setForeground(UITheme.MUTED);

        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);
        inner.add(lblCaption, BorderLayout.NORTH);
        inner.add(valueLabel, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(background);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        card.add(inner, BorderLayout.CENTER);
        return card;
    }
}
