package org.redon.restaurant.dao;

import org.redon.restaurant.model.MenuItem;
import org.redon.restaurant.util.DatabaseConnection;

import javax.xml.crypto.Data;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    public List<MenuItem> getAll(){
        List<MenuItem> items = new ArrayList<>();

        String sql = "{call sp_GetAllMenuItems()}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()){
                items.add(new MenuItem(rs.getInt("ItemID"),
                        rs.getString("Name"),
                        rs.getDouble("Price"),
                        rs.getString("Category")));
            }
        } catch (SQLException e){
            e.printStackTrace();
        }

        return items;
    }


    public boolean add(MenuItem item){
        String sql = "{call sp_AddMenuItem(?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setString(1, item.getName());
            stmt.setDouble(2, item.getPrice());
            stmt.setString(3, item.getCategory());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean update(MenuItem item){
        String sql = "{call sp_UpdateMenuItem(?, ?, ?, ?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, item.getItemId());
            stmt.setString(2, item.getName());
            stmt.setDouble(3, item.getPrice());
            stmt.setString(4, item.getCategory());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean delete(int id){
        String sql = "{call sp_DeleteMenuItem(?)}";

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            return false;
        }
    }









}


























