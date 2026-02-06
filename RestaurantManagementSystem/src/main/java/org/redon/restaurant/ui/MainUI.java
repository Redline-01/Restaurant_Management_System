package org.redon.restaurant.ui;

import org.redon.restaurant.model.MenuItem;
import org.redon.restaurant.model.Order;
import org.redon.restaurant.model.OrderDetail;
import org.redon.restaurant.service.AuthService;
import org.redon.restaurant.service.MenuService;
import org.redon.restaurant.service.OrderService;
import org.redon.restaurant.util.InputUtil;

import java.text.SimpleDateFormat;
import java.util.List;

public class MainUI {

    private MenuService menuService = new MenuService();
    private OrderService orderService = new OrderService();
    private AuthService authService = new AuthService();

    public void start(){
        String role = AuthService.getCurrentUser().getRole();
        boolean running = true;

        while (running){
            System.out.println("\n========================================");
            System.out.println("          Main Menu              ");
            System.out.println("========================================");
            System.out.println("User: " + AuthService.getCurrentUser().getUsername() + " [" + role + "]");
            System.out.println("----------------------------------------");

            if (role.equalsIgnoreCase("Admin")){
                showAdminMenu();
            } else {
                showWaiterMenu();
            }

            int choice = InputUtil.readInt("Select an option (0 for Logout): ");
            running = handleChoice(choice, role);

        }


    }

    private void showAdminMenu(){
        System.out.println("1. Manage Menu Items");
        System.out.println("2. View All Orders");
        System.out.println("3. Register new Staff");
        System.out.println("0. Logout");
    }

    private void showWaiterMenu(){
        System.out.println("1. Look Up Menu Items");
        System.out.println("2. Place New Order");
        System.out.println("3. Close Order (Payment)");
        System.out.println("0. Logout");
    }

    private boolean handleChoice(int choice, String role){
        if (choice == 0){
            authService.logout();
            System.out.println("Logging out...");
            return false;
        }

        if (role.equalsIgnoreCase("Admin")){
            switch (choice){
                case 1: manageItems();
                break;

                case 2: viewAllOrders();
                break;

                case 3: registerStaff();
                break;

                default: System.out.println("Invalid choice. Please try again.");

            }
        } else {
            switch (choice){
                case 1: viewMenu();
                break;

                case 2: createNewOrder();
                break;

                case 3: completeOrder();
                break;

                default: System.out.println("Invalid choice. Please try again.");

            }
        }
        return true;

    }





    private void manageItems() {
        String role = AuthService.getCurrentUser().getRole();

        System.out.println("\n--- ITEMS MANAGER ---");
        System.out.println("1. Open Menu");
        System.out.println("2. Add New Product");
        System.out.println("3. Delete Product");
        System.out.println("0. Back to Main Menu");

        int choice = InputUtil.readInt("Select an option: ");

        switch (choice){
            case 1:
                viewMenu();
                break;
            case 2:
                String name = InputUtil.readString("Enter product name: ");
                double price = InputUtil.readDouble("Enter product price: ");
                String category = InputUtil.readString("Enter product category: ");
                System.out.println(menuService.addItem(name, price, category, role));
                break;
            case 3:
                int id = InputUtil.readInt("Enter product ID to delete: ");
                System.out.println(menuService.deleteItem(id, role));
                break;
            case 4:
                int updateId = InputUtil.readInt("Enter product ID to update: ");
                String newName = InputUtil.readString("New name: ");
                double newPrice = InputUtil.readDouble("New price: ");
                String newCat = InputUtil.readString("New category: ");

                System.out.println(menuService.updateItem(updateId, newName, newPrice, newCat, role));
                break;
        }

    }

    private void viewAllOrders() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        List<Order> allOrders = orderService.getAllOrders();

        System.out.println("\n------------------- ALL ORDERS -------------------");
        System.out.printf("%-5s %-12s %-10s %-10s %-10s %-20s\n", "Order ID", "Waiter", "Table No.", "Total", "Status", "Date");
        System.out.println("-------------------------------------------------------");

        double grandTotal = 0.0;
        for (Order o : allOrders) {
            System.out.printf("%-5d %-12s %-10d %-10.2f %-10s %-20s\n",
                    o.getOrderId(), o.getWaiterName(), o.getTableNumber(), o.getTotalAmount(), o.getStatus(), sdf.format(o.getOrderDate()));

            if (o.getStatus().equalsIgnoreCase("Paid")) {
                grandTotal += o.getTotalAmount();
            }
        }

        System.out.println("-------------------------------------------------------");
        System.out.printf("GRAND TOTAL (PAID ORDERS): %.2f€\n", grandTotal);

    }

    private void registerStaff() {
        System.out.println("\n--- REGISTER NEW STAFF ---");
        String user = InputUtil.readString("Enter new username: ");
        String pass = InputUtil.readString("Enter new password: ");

        System.out.println("Choose Role:");
        System.out.println("1. Admin");
        System.out.println("2. Waiter");

        int roleChoice = InputUtil.readInt("Your Choice (1 or 2): ");
        String role = "";

        if (roleChoice == 1) {
            role = "Admin";
        } else if (roleChoice == 2) {
            role = "Waiter";
        } else {
            System.out.println("Invalid role choice. Registration cancelled.");
            return;
        }

        System.out.println(authService.registerUser(user, pass, role));
    }

    private void viewMenu() {
        MenuService menuService = new MenuService();
        List<MenuItem> items = menuService.getAllItems();

        System.out.println("\n----------------- RESTAURANT MENU -----------------");
        System.out.printf("%-5s %-20s %-10s %-15s\n", "ID", "Name", "Price", "Category");
        System.out.println("--------------------------------------------------------");
        for (MenuItem item : items){
            System.out.printf("%-5d %-20s %-10.2f %-15s\n",
                    item.getItemId(), item.getName(), item.getPrice(), item.getCategory());
        }
    }

    private void createNewOrder() {

        System.out.println("\n--- CREATE NEW ORDER ---");
        int tableNumber = InputUtil.readInt("Enter table number: ");

        int orderId = orderService.createOrder(tableNumber);

        if (orderId != -1){

            System.out.println("\n****************************************");
            System.out.println("Order created with ID: [" + orderId + "]");
            System.out.println("******************************************");
            boolean addingItems = true;
            boolean itemsAdded = false;

            while (addingItems){
                viewMenu();
                int itemId = InputUtil.readInt("\nEnter Menu Item ID to add to order (0 to finish): ");

                if (itemId == 0){
                    addingItems = false;
                    System.out.println("Finished adding items to order.");
                } else {
                    int quantity = InputUtil.readInt("Enter quantity: ");
                    String result = orderService.addToOrder(orderId, itemId, quantity);
                    System.out.println(result);
                    if (result.contains("Item added to order successfully")){
                        itemsAdded = true;
                    }

                }
            }
            if (!itemsAdded){
                orderService.finalizeOrderCreation(orderId);
                System.out.println("No items were added. Order has been cancelled.");
            } else {
                System.out.println("Order ID " + orderId + " for table " + tableNumber + " has been created successfully.");
            }
        } else {
            System.out.println("Error creating order. Please try again and check if table is occupied.");
        }
    }


    private void completeOrder() {

        viewActiveOrders();

        System.out.println("\nChoose an order ID to process payment (or 0 to cancel): ");
        int orderId = InputUtil.readInt("Enter Order ID for payment: ");

        if (orderId == 0) return;

        List<OrderDetail> details = orderService.getOrderDetails(orderId);

        if (details.isEmpty()){
            System.out.println("No such order found or ID is wrong.");
            return;
        }

        System.out.println("\n--- RECEIPT FOR ORDER #" + orderId + " ---");
        double total = 0.0;
        for (OrderDetail d : details){
            System.out.printf("%-20s x%-3d %10.2f€\n", d.getItemName(), d.getQuantity(), d.getSubTotal());
            total += d.getSubTotal();
        }
        System.out.println("----------------------------------------");
        System.out.printf("TOTAL: %15.2f€\n", total);
        System.out.println("----------------------------------------");

        String confirm = InputUtil.readString("Confirm payment? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            System.out.println(orderService.completeOrder(orderId));
        } else {
            System.out.println("Payment cancelled. Order remains open.");
        }



    }

    private void viewActiveOrders(){
        List<Order> allOrders = orderService.getAllOrders();

        System.out.println("\n--- ACTIVE ORDERS ---");
        System.out.printf("%-10s %-15s %-10s %-12s %-10s\n", "Order ID", "Waiter", "Table No.", "Total", "Status");
        System.out.println("--------------------------------------------------------");

        boolean foundActive = false;
        for (Order o : allOrders){
            if (o.getStatus().equalsIgnoreCase("Pending")){
                System.out.printf("%-10d %-15s %-10d %-12.2f %-10s\n",
                        o.getOrderId(), o.getWaiterName(), o.getTableNumber(), o.getTotalAmount(), o.getStatus());
                foundActive = true;
            }
        }

        if (!foundActive){
            System.out.println("No active orders found.");
        }
    }


}














