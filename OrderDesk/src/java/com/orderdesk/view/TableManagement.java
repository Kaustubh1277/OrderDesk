package com.orderdesk.view;

import com.orderdesk.dao.OrderDAO;
import com.orderdesk.dao.TableDAO;
import com.orderdesk.model.RestaurantTable;
import com.orderdesk.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.IntConsumer;

public class TableManagement extends JPanel {
    private final JPanel gridPanel;
    private final TableDAO tableDAO;
    private final OrderDAO orderDAO;
    private final IntConsumer onOpenTableOrder;

    public TableManagement(IntConsumer onOpenTableOrder) {
        this.onOpenTableOrder = onOpenTableOrder;
        tableDAO = new TableDAO();
        orderDAO = new OrderDAO();
        setLayout(new BorderLayout(12, 12));
        UITheme.stylePage(this);

        JLabel title = UITheme.title("Restaurant Tables");
        JLabel hint = new JLabel("Green tables are free (click to start an order). Red tables are occupied (click to open order).");
        hint.setFont(UITheme.BODY);
        hint.setForeground(UITheme.MUTED);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(hint, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(0, 4, 14, 14));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(8, 2, 8, 2));

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.PAGE_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel bottomCard = UITheme.cardPanel();
        bottomCard.setLayout(new BorderLayout(10, 0));

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        addPanel.setOpaque(false);
        JLabel capLabel = new JLabel("Table Capacity");
        capLabel.setFont(UITheme.BODY);
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 12, 1));
        UITheme.fixInputHeight(capacitySpinner, 72);
        JButton btnAdd = UITheme.primaryButton("Add Table");
        btnAdd.addActionListener(e -> {
            int capacity = (Integer) capacitySpinner.getValue();
            if (tableDAO.addTable(capacity)) {
                loadTables();
            } else {
                JOptionPane.showMessageDialog(this, "Could not add the table.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        addPanel.add(capLabel);
        addPanel.add(capacitySpinner);
        addPanel.add(btnAdd);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);
        JButton btnRefresh = UITheme.button("Refresh");
        btnRefresh.setPreferredSize(new Dimension(100, UITheme.CONTROL_HEIGHT));
        btnRefresh.addActionListener(e -> loadTables());
        rightPanel.add(btnRefresh);

        bottomCard.add(addPanel, BorderLayout.WEST);
        bottomCard.add(rightPanel, BorderLayout.EAST);
        add(bottomCard, BorderLayout.SOUTH);

        loadTables();
    }

    public void loadTables() {
        gridPanel.removeAll();
        List<RestaurantTable> tables = tableDAO.getAllTables();
        for (RestaurantTable t : tables) {
            boolean free = t.getStatus().equalsIgnoreCase("FREE");
            int activeOrderId = free ? -1 : orderDAO.getActiveOrderIdForTable(t.getTableId());
            String orderLine = activeOrderId > 0 ? "Order #" + activeOrderId : t.getStatus();
            String cardText = "<html><center><span style='font-size:13px;'><b>Table " + t.getTableId()
                + "</b></span><br>Seats: " + t.getCapacity()
                + "<br><span style='font-size:11px;'>" + orderLine + "</span></center></html>";

            JButton btn = UITheme.createSolidButton(
                cardText,
                free ? UITheme.SUCCESS : UITheme.DANGER,
                Color.WHITE,
                180,
                116,
                12
            );
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            btn.addActionListener(e -> {
                if (free) {
                    int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Create a new order for Table " + t.getTableId() + "?",
                        "New Order",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        int orderId = orderDAO.createOrder(t.getTableId());
                        if (orderId != -1) {
                            tableDAO.updateTableStatus(t.getTableId(), "OCCUPIED");
                            loadTables();
                            if (onOpenTableOrder != null) {
                                onOpenTableOrder.accept(t.getTableId());
                            }
                        } else {
                            JOptionPane.showMessageDialog(this, "Could not create the order.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    if (onOpenTableOrder != null) {
                        onOpenTableOrder.accept(t.getTableId());
                    }
                }
            });
            gridPanel.add(btn);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }
}
