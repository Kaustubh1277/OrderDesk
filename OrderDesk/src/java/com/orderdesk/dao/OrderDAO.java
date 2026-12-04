package com.orderdesk.dao;

import com.orderdesk.DBConnection;
import com.orderdesk.model.Order;
import com.orderdesk.model.OrderItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public int createOrder(int tableId) {
        String sql = "INSERT INTO orders (table_id, status) VALUES (?, 'ACTIVE')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tableId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public int getActiveOrderIdForTable(int tableId) {
        String sql = "SELECT order_id FROM orders WHERE table_id=? AND status='ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("order_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean isOrderActive(int orderId) {
        String sql = "SELECT status FROM orders WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "ACTIVE".equalsIgnoreCase(rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Integer getTableIdForOrder(int orderId) {
        String sql = "SELECT table_id FROM orders WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("table_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT order_id, table_id, status, created_at FROM orders ORDER BY order_id DESC";
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("table_id"),
                    rs.getString("status"),
                    String.valueOf(rs.getTimestamp("created_at"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addItemToOrder(int orderId, int itemId, int quantity, double unitPrice) throws SQLException {
        String findSql = "SELECT order_item_id, quantity FROM order_items WHERE order_id=? AND item_id=?";
        String updateSql = "UPDATE order_items SET quantity=? WHERE order_item_id=?";
        String insertSql = "INSERT INTO order_items (order_id, item_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement find = con.prepareStatement(findSql)) {
                find.setInt(1, orderId);
                find.setInt(2, itemId);
                try (ResultSet rs = find.executeQuery()) {
                    if (rs.next()) {
                        int existingId = rs.getInt("order_item_id");
                        int newQty = rs.getInt("quantity") + quantity;
                        try (PreparedStatement update = con.prepareStatement(updateSql)) {
                            update.setInt(1, newQty);
                            update.setInt(2, existingId);
                            return update.executeUpdate() > 0;
                        }
                    }
                }
            }
            try (PreparedStatement insert = con.prepareStatement(insertSql)) {
                insert.setInt(1, orderId);
                insert.setInt(2, itemId);
                insert.setInt(3, quantity);
                insert.setDouble(4, unitPrice);
                return insert.executeUpdate() > 0;
            }
        }
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT OI.order_item_id, OI.order_id, OI.item_id, M.item_name, OI.quantity, OI.unit_price " +
                     "FROM order_items OI JOIN menu M ON OI.item_id = M.item_id WHERE OI.order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("unit_price")
                    ));
                }
            }
        }
        return list;
    }

    public boolean removeOrderItem(int orderItemId) {
        String sql = "DELETE FROM order_items WHERE order_item_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
