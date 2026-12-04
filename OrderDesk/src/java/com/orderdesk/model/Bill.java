package com.orderdesk.model;

import java.math.BigDecimal;

public class Bill {
    private int billId;
    private int orderId;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String paymentStatus;

    public Bill(int billId, int orderId, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal totalAmount, String paymentStatus) {
        this.billId = billId;
        this.orderId = orderId;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public int getBillId() { return billId; }
    public int getOrderId() { return orderId; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getPaymentStatus() { return paymentStatus; }
}