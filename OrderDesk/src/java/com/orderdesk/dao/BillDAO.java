package com.orderdesk.dao;

import com.orderdesk.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BillDAO {
    public boolean saveBill(int orderId, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        String sql = "INSERT INTO bills (order_id, subtotal, tax_amount, total_amount, payment_status) VALUES (?, ?, ?, ?, 'UNPAID')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setBigDecimal(2, subtotal);
            ps.setBigDecimal(3, tax);
            ps.setBigDecimal(4, total);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUnpaidBill(int orderId, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        String sql = "UPDATE bills SET subtotal=?, tax_amount=?, total_amount=? WHERE order_id=? AND payment_status='UNPAID'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, subtotal);
            ps.setBigDecimal(2, tax);
            ps.setBigDecimal(3, total);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isBillGenerated(int orderId) {
        String sql = "SELECT COUNT(*) FROM bills WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isBillPaid(int orderId) {
        String sql = "SELECT payment_status FROM bills WHERE order_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "PAID".equalsIgnoreCase(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean completePayment(int orderId) {
        String tableSql = "SELECT table_id FROM orders WHERE order_id=?";
        String updateBillSQL = "UPDATE bills SET payment_status='PAID', paid_at=CURRENT_TIMESTAMP WHERE order_id=? AND payment_status='UNPAID'";
        String updateOrderSQL = "UPDATE orders SET status='COMPLETED' WHERE order_id=?";
        String updateTableSQL = "UPDATE restaurant_table SET status='FREE' WHERE table_id=?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer tableId = null;
                try (PreparedStatement findTable = con.prepareStatement(tableSql)) {
                    findTable.setInt(1, orderId);
                    try (ResultSet rs = findTable.executeQuery()) {
                        if (rs.next()) {
                            tableId = rs.getInt(1);
                        }
                    }
                }
                if (tableId == null) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps1 = con.prepareStatement(updateBillSQL);
                     PreparedStatement ps2 = con.prepareStatement(updateOrderSQL);
                     PreparedStatement ps3 = con.prepareStatement(updateTableSQL)) {

                    ps1.setInt(1, orderId);
                    if (ps1.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }

                    ps2.setInt(1, orderId);
                    ps2.executeUpdate();

                    ps3.setInt(1, tableId);
                    ps3.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
