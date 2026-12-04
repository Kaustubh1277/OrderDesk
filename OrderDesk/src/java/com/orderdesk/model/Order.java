package com.orderdesk.model;

public class Order {
    private int orderId;
    private int tableId;
    private String status;
    private String createdAt;

    public Order(int orderId, int tableId, String status, String createdAt) {
        this.orderId = orderId;
        this.tableId = tableId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getOrderId() { return orderId; }
    public int getTableId() { return tableId; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}