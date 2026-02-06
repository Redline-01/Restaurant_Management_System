package org.redon.restaurant.service;

import org.redon.restaurant.dao.UserDAO;
import org.redon.restaurant.model.User;

public class AuthService {
    private UserDAO userDAO = new UserDAO();

    // Method to authenticate user (Session)
    private static User currentUser;

    public boolean login(String username, String password){
        User user = userDAO.login(username, password);
        if(user != null){
            currentUser = user;
            return true;
        }
        return false;
    }

    public void logout(){
        currentUser = null;
    }

    public static User getCurrentUser(){
        return currentUser;
    }

    public static boolean isAuthenticated(){
        return currentUser != null;
    }

    public static boolean isAdmin(){
        return isAuthenticated() && "Admin".equalsIgnoreCase(currentUser.getRole());
    }

    public String registerUser(String username, String password, String role){

        if (currentUser == null){
            return "Error: You must be logged in to register a new user.";
        }

        if (!currentUser.getRole().equalsIgnoreCase("Admin")){
            return "Error: Only Admin users can register new users.";
        }

        if (username.length() < 3) return "Error: Username must be at least 3 characters long.";
        if (password.length() < 4) return "Error: Password must be at least 6 characters long.";

        if (!role.equalsIgnoreCase("Admin") && !role.equalsIgnoreCase("Waiter")){
            return "Error: Role must be either 'Admin' or 'Waiter'.";
        }

        boolean success = userDAO.createUser(username, password, role);
        return success ? "User registered successfully." : "Error: Could not register user.";

    }

}






