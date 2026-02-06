package org.redon.restaurant.service;

import org.redon.restaurant.dao.OrderDAO;
import org.redon.restaurant.model.Order;
import org.redon.restaurant.model.OrderDetail;
import org.redon.restaurant.model.User;

import java.util.List;

public class OrderService {

    private OrderDAO orderDAO = new OrderDAO();

    // returns the new order ID or -1 if error
    public int createOrder(int tableNumber){

        if (orderDAO.isTableBusy(tableNumber)){
            System.out.println("Error: Table " + tableNumber + " is already occupied.");
            return -1;
        }

        User user = AuthService.getCurrentUser();

        if(user == null){
            System.out.println("Error: No authenticated user found");
            return -1;
        }

        return orderDAO.createOrder(user.getUserId(), tableNumber);
    }

    public String addToOrder(int orderId, int itemId, int quantity){
        if (quantity <= 0) return "Quantity must be greater than zero.";

        boolean success = orderDAO.addOrderDetail(orderId, itemId, quantity);
        return success ? "Item added to order successfully" : "Failed to add item to order";
    }

    public String completeOrder(int orderId){
        boolean success = orderDAO.completeOrder(orderId);
        return success ? "Order completed successfully! Table closed" : "Failed to complete order";
    }

    public List<Order> getAllOrders(){
        return orderDAO.getAllOrders();
    }

    public List<OrderDetail> getOrderDetails(int orderId){
        return orderDAO.getOrderDetails(orderId);
    }

    public void finalizeOrderCreation(int orderId) {
        orderDAO.deleteEmptyOrder(orderId);
    }

}
