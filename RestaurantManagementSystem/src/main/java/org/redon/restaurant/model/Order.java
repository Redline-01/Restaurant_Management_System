package org.redon.restaurant.model;

import java.util.Date;

public class Order {
    private int orderId;
    private int userId;
    private String waiterName;
    private int tableNumber;
    private double totalAmount;
    private String status;
    private Date orderDate;

    public Order() {}

    public Order(int orderId, String waiterName, int tableNumber, double totalAmount, String status, Date orderDate) {
        this.orderId = orderId;
        this.waiterName = waiterName;
        this.tableNumber = tableNumber;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getWaiterName() { return waiterName; }
    public void setWaiterName(String waiterName) { this.waiterName = waiterName; }
    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate;}
}
