package com.orderdesk.dao;

import com.orderdesk.DBConnection;
import com.orderdesk.model.MenuItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {
    public List<MenuItem> getAllMenuItems() throws SQLException {
        return searchMenuItems("");
    }

    public List<MenuItem> searchMenuItems(String keyword) throws SQLException {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu WHERE item_name LIKE ? OR category LIKE ? ORDER BY item_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean addMenuItem(String name, String category, double price, boolean available) throws SQLException {
        String sql = "INSERT INTO menu (item_name, category, price, available) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setBoolean(4, available);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMenuItem(int id, String name, String category, double price, boolean available) throws SQLException {
        String sql = "UPDATE menu SET item_name=?, category=?, price=?, available=? WHERE item_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setBoolean(4, available);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteMenuItem(int id) throws SQLException {
        String sql = "DELETE FROM menu WHERE item_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        return new MenuItem(
            rs.getInt("item_id"),
            rs.getString("item_name"),
            rs.getString("category"),
            rs.getDouble("price"),
            rs.getBoolean("available")
        );
    }
}
