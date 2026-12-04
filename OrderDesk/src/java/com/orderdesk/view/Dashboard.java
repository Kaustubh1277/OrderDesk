package com.orderdesk.view;

import com.orderdesk.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

public class Dashboard extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final MenuManagement menuPanel;
    private final TableManagement tablePanel;
    private final OrderManagement orderPanel;
    private final Billing billingPanel;
    private final SalesReport salesPanel;

    public Dashboard() {
        setTitle("OrderDesk – Restaurant Management System");
        setSize(1140, 750);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(224, 750));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel lblTitle = new JLabel("OrderDesk", SwingConstants.LEFT);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(4, 10, 2, 10));

        JLabel lblSubtitle = new JLabel("Restaurant Desk");
        lblSubtitle.setForeground(new Color(148, 163, 184));
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 10));

        sidebar.add(lblTitle);
        sidebar.add(lblSubtitle);

        menuPanel = new MenuManagement();
        orderPanel = new OrderManagement();
        tablePanel = new TableManagement(this::openTableInOrderManagement);
        billingPanel = new Billing();
        salesPanel = new SalesReport();

        contentPanel.setBackground(UITheme.PAGE_BG);
        contentPanel.add(menuPanel, "MENU");
        contentPanel.add(tablePanel, "TABLE");
        contentPanel.add(orderPanel, "ORDER");
        contentPanel.add(billingPanel, "BILLING");
        contentPanel.add(salesPanel, "SALES");

        JButton btnMenu = createSidebarButton("Menu Management");
        JButton btnTable = createSidebarButton("Table Management");
        JButton btnOrder = createSidebarButton("Order Management");
        JButton btnBilling = createSidebarButton("Billing & Payment");
        JButton btnSales = createSidebarButton("Sales Report");
        JButton btnExit = createSidebarButton("Exit");

        navButtons.put("MENU", btnMenu);
        navButtons.put("TABLE", btnTable);
        navButtons.put("ORDER", btnOrder);
        navButtons.put("BILLING", btnBilling);
        navButtons.put("SALES", btnSales);

        btnMenu.addActionListener(e -> {
            menuPanel.refreshData();
            showCard("MENU");
        });
        btnTable.addActionListener(e -> {
            tablePanel.loadTables();
            showCard("TABLE");
        });
        btnOrder.addActionListener(e -> {
            orderPanel.refreshView();
            showCard("ORDER");
        });
        btnBilling.addActionListener(e -> {
            billingPanel.refreshOrders();
            showCard("BILLING");
        });
        btnSales.addActionListener(e -> {
            salesPanel.refreshReport();
            showCard("SALES");
        });
        btnExit.addActionListener(e -> System.exit(0));

        sidebar.add(btnMenu);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnTable);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnOrder);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnBilling);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnSales);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnExit);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        showCard("MENU");
    }

    private void openTableInOrderManagement(int tableId) {
        orderPanel.openOrderForTable(tableId);
        showCard("ORDER");
    }

    private void showCard(String name) {
        cardLayout.show(contentPanel, name);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(name);
            entry.getValue().setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BUTTON);
        }
    }

    private JButton createSidebarButton(String text) {
        JButton btn = UITheme.createSolidButton(text, UITheme.SIDEBAR_BUTTON, Color.WHITE, 200, 42, 8);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setMinimumSize(new Dimension(180, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }
}
