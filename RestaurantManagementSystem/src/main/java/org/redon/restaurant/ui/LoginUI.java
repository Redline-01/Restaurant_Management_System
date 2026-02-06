package org.redon.restaurant.ui;

import org.redon.restaurant.service.AuthService;
import org.redon.restaurant.util.InputUtil;

public class LoginUI {
    private AuthService authService = new AuthService();

    public void showLogin() {
        System.out.println("\n========================================");
        System.out.println("     RESTAURANT MANAGEMENT SYSTEM    ");
        System.out.println("========================================");

        while (true){
            System.out.println("\n Please log in to continue.");
            String username = InputUtil.readString("Username: ");
            String password = InputUtil.readString("Password: ");

            if (authService.login(username, password)){
                System.out.println("\nSuccessfully logged in!");
                System.out.println("Welcome, " + AuthService.getCurrentUser().getUsername());
                System.out.println("Your Role: " + AuthService.getCurrentUser().getRole());

                MainUI mainUI = new MainUI();
                mainUI.start();
                return;

            } else {
                System.out.println("Invalid username or password. Please try again.");
            }
        }

    }

}
