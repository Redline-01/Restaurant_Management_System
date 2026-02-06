package org.redon.restaurant;

import org.redon.restaurant.dao.UserDAO;
import org.redon.restaurant.model.User;
import org.redon.restaurant.ui.LoginUI;

public class App
{
    public static void main( String[] args )
    {
        boolean applicationRunning = true;

        while (applicationRunning) {

            LoginUI loginUI = new LoginUI();
            loginUI.showLogin();

            System.out.println("\n-- You have been logged out successfully. Redirecting to the login page...  --\n");
        }

    }
}
