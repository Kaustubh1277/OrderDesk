package com.orderdesk.dao;

import com.orderdesk.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {
    public static class PaidBillSummary {
        private final int billId;
        private final int orderId;
        private final int tableId;
        private final BigDecimal subtotal;
        private final BigDecimal taxAmount;
        private final BigDecimal totalAmount;
        private final Timestamp paidAt;

        public PaidBillSummary(int billId, int orderId, int tableId, BigDecimal subtotal,
                               BigDecimal taxAmount, BigDecimal totalAmount, Timestamp paidAt) {
            this.billId = billId;
            this.orderId = orderId;
            this.tableId = tableId;
            this.subtotal = subtotal;
            this.taxAmount = taxAmount;
            this.totalAmount = totalAmount;
            this.paidAt = paidAt;
        }

        public int getBillId() { return billId; }
        public int getOrderId() { return orderId; }
        public int getTableId() { return tableId; }
        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getTaxAmount() { return taxAmount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public Timestamp getPaidAt() { return paidAt; }
    }

    public BigDecimal getTotalSalesForDate(String date) {
        LocalDate target = LocalDate.parse(date);
        String sql = "SELECT SUM(total_amount) FROM bills WHERE payment_status='PAID' AND paid_at >= ? AND paid_at < ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(target.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(target.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal sum = rs.getBigDecimal(1);
                    return sum != null ? sum : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public int getCompletedOrdersCountForDate(String date) {
        LocalDate target = LocalDate.parse(date);
        String sql = "SELECT COUNT(*) FROM bills WHERE payment_status='PAID' AND paid_at >= ? AND paid_at < ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(target.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(target.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<PaidBillSummary> getPaidBillsForDate(String date) {
        LocalDate target = LocalDate.parse(date);
        List<PaidBillSummary> list = new ArrayList<>();
        String sql = "SELECT B.bill_id, B.order_id, O.table_id, B.subtotal, B.tax_amount, B.total_amount, B.paid_at " +
                     "FROM bills B JOIN orders O ON B.order_id = O.order_id " +
                     "WHERE B.payment_status='PAID' AND B.paid_at >= ? AND B.paid_at < ? " +
                     "ORDER BY B.paid_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(target.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(target.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PaidBillSummary(
                        rs.getInt("bill_id"),
                        rs.getInt("order_id"),
                        rs.getInt("table_id"),
                        rs.getBigDecimal("subtotal"),
                        rs.getBigDecimal("tax_amount"),
                        rs.getBigDecimal("total_amount"),
                        rs.getTimestamp("paid_at")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
