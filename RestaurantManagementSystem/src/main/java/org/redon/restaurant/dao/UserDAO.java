package org.redon.restaurant.dao;

import org.redon.restaurant.model.User;
import org.redon.restaurant.util.DatabaseConnection;
import java.sql.*;

public class UserDAO {

    public User login(String username, String password){

        String sql = "{call sp_LoginUser(?, ?)}";

        try(Connection conn = DatabaseConnection.getConnection();
            CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()){

                User user = new User();
                user.setUserId(rs.getInt("UserID"));
                user.setUsername(rs.getString("Username"));
                user.setRole(rs.getString("Role"));
                return user;

            }
        } catch (SQLException e){
            e.printStackTrace();
        }

        return null; // if login fails or user not found

    }


    public boolean createUser(String username, String plainPassword, String role){
        String sql = "{call sp_CreateUser(?, ?, ?)}";

        try(Connection conn = DatabaseConnection.getConnection();
            CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, plainPassword); // SQL Server hash the password before storing
            stmt.setString(3, role);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e){

            if (e.getErrorCode() == 2627){
                System.out.println("Username already exists!");
            } else {
                System.out.println("Error creating user: " + e.getMessage());
            }

        }

        return false;
    }

}
















