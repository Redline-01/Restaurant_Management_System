package org.redon.restaurant.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=RestaurantDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "Redon";
    private static final String PASSWORD = "redoni123";

    private static Connection connection = null;

    private DatabaseConnection() {
    }

    public static Connection getConnection(){
        try {
            if (connection == null || connection.isClosed()){
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e){
            System.out.println("Error connecting to database: " + e.getMessage());
        }
        return connection;
    }

    public static void main(String[] args) {
        if (getConnection() != null) {
            System.out.println("Connection to database established successfully.");
        }
    }

}
