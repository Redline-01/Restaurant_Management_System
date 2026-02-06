package org.redon.restaurant.model;

public class OrderDetail {
    private int detailId;
    private int orderId;
    private int itemId;
    private String itemName;
    private int quantity;
    private double subTotal;

    public OrderDetail() {}

    public OrderDetail(int detailId, int orderId, int itemId, String itemName, int quantity, double subTotal) {
        this.detailId = detailId;
        this.orderId = orderId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.subTotal = subTotal;
    }

    public int getDetailId() { return detailId; }
    public void setDetailId(int detailId) { this.detailId = detailId; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public String getItemName() { return itemName; } // E rëndësishme për UI
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getSubTotal() { return subTotal; }
    public void setSubTotal(double subTotal) { this.subTotal = subTotal; }

}
