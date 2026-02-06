package org.redon.restaurant.service;

import org.redon.restaurant.dao.MenuDAO;
import org.redon.restaurant.model.MenuItem;

import java.util.List;

public class MenuService {
    private MenuDAO menuDAO = new MenuDAO();

    public List<MenuItem> getAllItems(){
        return menuDAO.getAll();
    }

    public String addItem(String name, double price, String category, String role){
        if (!role.equalsIgnoreCase("Admin")) return "Unauthorized: Only Admins can add menu items.";
        if (name == null || name.isEmpty()) return "Item name cannot be empty.";
        if (price <= 0) return "Price must be greater than zero.";

        MenuItem item = new MenuItem(0, name, price, category);
        return menuDAO.add(item) ? "Menu item added successfully." : "Failed to add menu item.";

    }

    public String updateItem(int id, String name, double price, String category, String role){
        if (!role.equalsIgnoreCase("Admin")) return "Unauthorized: Only Admins can update menu items.";
        if (id <= 0) return "Invalid Item ID.";
        if (name == null || name.isEmpty()) return "Item name cannot be empty.";
        if (price <= 0) return "Price must be greater than zero.";

        MenuItem item = new MenuItem(id, name, price, category);
        return menuDAO.update(item) ? "Menu item updated successfully." : "Failed to update menu item.";
    }

    public String deleteItem(int id, String role){
        if (!role.equalsIgnoreCase("Admin")) return "Unauthorized: Only Admins can delete menu items.";
        if (id <= 0) return "Invalid Item ID.";

        return menuDAO.delete(id) ? "Menu item deleted successfully." : "Failed to delete menu item.";
    }





}
