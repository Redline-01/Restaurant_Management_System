package org.redon.restaurant.model;

public class MenuItem {
    private int itemId;
    private String name;
    private double price;
    private String category;

    public MenuItem() {}
    public MenuItem(int itemId, String name, double price, String category) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
}
