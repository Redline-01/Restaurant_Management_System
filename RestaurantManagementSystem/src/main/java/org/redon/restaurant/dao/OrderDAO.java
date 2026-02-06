package org.redon.restaurant.dao;

import org.redon.restaurant.model.Order;
import org.redon.restaurant.model.OrderDetail;
import org.redon.restaurant.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int createOrder(int userId, int tableNumber){
        String sql = "{call sp_CreateOrder(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, tableNumber);

            stmt.registerOutParameter(3, Types.INTEGER);

            stmt.execute();

            return stmt.getInt(3);


        } catch (SQLException e) {
            System.err.println("Error creating order: " + e.getMessage());
            return -1;
        }

    }

    public boolean addOrderDetail(int orderId, int itemId, int quantity){
        String sql = "{call sp_AddOrderDetail(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, orderId);
            stmt.setInt(2, itemId);
            stmt.setInt(3, quantity);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error adding order detail: " + e.getMessage());
            return false;
        }
    }

    public boolean completeOrder(int orderId){
        String sql = "{call sp_CompleteOrder(?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, orderId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error completing order: " + e.getMessage());
            return false;
        }
    }

    public List<Order> getAllOrders(){
        List<Order> orders = new ArrayList<>();
        String sql = "{call sp_GetAllOrders()}";

        try (Connection conn = DatabaseConnection.getConnection();
            CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()){
                orders.add(new Order(
                   rs.getInt("OrderID"),
                   rs.getString("Username"),
                   rs.getInt("TableNumber"),
                   rs.getDouble("TotalAmount"),
                   rs.getString("Status"),
                   rs.getTimestamp("OrderDate")
                ));
            }

        } catch (SQLException e){
            e.printStackTrace();
        }
        return orders;
    }

    public List<OrderDetail> getOrderDetails(int orderId){
        List<OrderDetail> details = new ArrayList<>();
        String sql = "{call sp_GetOrderDetails(?)}";

        try (Connection conn = DatabaseConnection.getConnection();
            CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()){
                details.add(new OrderDetail(
                   rs.getInt("DetailID"),
                   orderId,
                   0,
                   rs.getString("Name"),
                   rs.getInt("Quantity"),
                   rs.getDouble("SubTotal")
                ));
            }

        } catch (SQLException e){
            e.printStackTrace();
        }

        return details;

    }

    public boolean isTableBusy(int tableNumber) {
        String sql = "SELECT COUNT(*) FROM Orders WHERE TableNumber = ? AND Status = 'Pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tableNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void deleteEmptyOrder(int orderId){
        String sql = "DELETE FROM Orders WHERE OrderID = ? AND NOT EXISTS (SELECT 1 FROM OrderDetails WHERE OrderID = ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.setInt(2, orderId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}














