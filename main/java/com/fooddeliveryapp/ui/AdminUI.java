package com.fooddeliveryapp.ui;

import com.fooddeliveryapp.controller.AdminController;
import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.exceptions.InvalidArgumentException;
import com.fooddeliveryapp.exceptions.InvalidCredentialsException;
import com.fooddeliveryapp.exceptions.UserAlreadyExistsException;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.order.OrderItem;
import com.fooddeliveryapp.model.user.Admin;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.storage.FileStorage;
import com.fooddeliveryapp.utility.InputUtil;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class AdminUI {

    private final Scanner sc;
    private final AdminController adminController;
    private Admin currentAdmin;

    public AdminUI(AdminController adminController) {
        this.adminController = adminController;
        this.sc = new Scanner(System.in);
    }

    public void menu() {
        while (true) {
            System.out.println();
            System.out.println("=================================");
            System.out.println("          ADMIN");
            System.out.println("=================================");
            System.out.println("1. Login");
            System.out.println("0. Back");
            System.out.print("Enter Choice : ");

            int choice = InputUtil.getIntInput(sc);

            switch (choice) {
                case 1:
                    login();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    private void login() {
        while (true) {
            System.out.println();
            System.out.println("========== ADMIN LOGIN ==========");
            System.out.print("Email : ");
            String email = sc.nextLine();
            System.out.print("Password : ");
            String password = sc.nextLine();

            try {
                User user = adminController.login(email, password);

                if (user == null) {
                    System.out.println("Invalid Email or Password.");
                    return;
                }

                if (!(user instanceof Admin)) {
                    System.out.println("Access Denied.");
                    return;
                }

                currentAdmin = (Admin) user;
                System.out.println();
                System.out.println("Welcome " + currentAdmin.getName());
                adminDashboard();
                return;

            } catch (InvalidArgumentException | InvalidCredentialsException e) {
                System.out.println();
                System.out.println("Error : " + e.getMessage());
                System.out.println("Please try again.\n");
            }
        }
    }

    private void adminDashboard() {
        while (true) {
            String name = currentAdmin.getName();

            if (name.length() > 24) {
                name = name.substring(0, 21) + "...";
            }

            System.out.println();
            System.out.println("╔══════════════════════════════════════╗");
            System.out.printf("║ 👤 %-29s║%n", name);
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║            MENU                      ║");
            System.out.println("║  1. View Menu                        ║");
            System.out.println("║  2. Add Menu Item                    ║");
            System.out.println("║  3. Remove Menu Item                 ║");
            System.out.println("║  4. Update Menu Item Availability    ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║        DELIVERY AGENT                ║");
            System.out.println("║  5. Add Delivery Agent               ║");
            System.out.println("║  6. View Delivery Agents             ║");
            System.out.println("║  7. View Available Agents            ║");
            System.out.println("║  8. Assign Agent To Order            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║            REPORTS                   ║");
            System.out.println("║  9. View Customers                   ║");
            System.out.println("║  10. View Orders                      ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  0. Logout                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Enter Choice : ");

            int choice = InputUtil.getIntInput(sc);

            switch (choice) {
                case 1:
                    viewAllMenuItems();
                    break;
                case 2:
                    addMenuItem();
                    break;
                case 3:
                    removeMenuItem();
                    break;
                case 4:
                    updateMenuItemAvailability();
                    break;

                case 5:
                    addDeliveryAgent();
                    break;
                case 6:
                    viewAllDeliveryAgents();
                    break;
                case 7:
                    viewAvailableAgents();
                    break;
                case 8:
                    assignDeliveryAgent();
                    break;
                case 9:
                    viewAllCustomers();
                    break;
                case 10:
                    viewAllOrders();
                    break;
                case 0:
                    adminController.logout();
                    currentAdmin = null;

                    System.out.println("Logout Successfully.");
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    private void addDeliveryAgent() {

        System.out.println();
        System.out.println("========== ADD DELIVERY AGENT ==========");
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();
        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();

        DeliveryAgent agent = new DeliveryAgent(name, email, phone, password, Role.DELIVERY_AGENT);
        try {
            adminController.addDeliveryAgent(agent);
        } catch (UserAlreadyExistsException e) {
            System.out.println(e.getMessage());
        }
        System.out.println();
        System.out.println("Delivery Agent Registered Successfully!");
    }

    private void viewAllMenuItems() {
        List<MenuItem> menuItems = adminController.getAllMenuItems();

        if (menuItems.isEmpty()) {
            System.out.println("\nNo Menu Items Available.");
            return;
        }


        Map<Category, List<MenuItem>> groupedItems = menuItems.stream().collect(Collectors.groupingBy(MenuItem::getCategory));

        System.out.println();
        System.out.println("=============================== MENU ===============================");

        for (Category category : Category.values()) {
            List<MenuItem> items = groupedItems.get(category);
            if (items == null || items.isEmpty()) {
                continue;
            }

            System.out.println("\n--- " + category + " ---");
            System.out.printf("%-5s %-20s %-10s %-10s%n", "ID", "Name", "Price", "Available");
            System.out.println("----------------------------------------------------------------------");

            for (MenuItem item : items) {
                System.out.printf("%-5d %-20s ₹%-9.2f %-10s%n",
                        item.getId(), item.getName(), item.getPrice(), item.isAvailable());
            }
        }
        System.out.println();
    }


    private void updateMenuItemAvailability() {
        List<MenuItem> menuItems = adminController.getAllMenuItems();
        if (menuItems.isEmpty()) {
            System.out.println("\nNo Menu Items Available.");
            return;
        }
        viewAllMenuItems();

        System.out.print("\nEnter Menu Item ID to update : ");
        int id = InputUtil.getIntInput(sc);

        boolean exists = menuItems.stream().anyMatch(item -> item.getId() == id);
        if (!exists) {
            System.out.println("Invalid Menu Item ID.");
            return;
        }
        System.out.print("Set Available? (true/false) : ");
        String input = sc.nextLine().trim().toLowerCase();

        if (!input.equals("true") && !input.equals("false")) {
            System.out.println("Invalid input. Please enter true or false.");
            return;
        }
        boolean available = Boolean.parseBoolean(input);
        adminController.updateMenuItemAvailability(id, available);
    }

    private void addMenuItem() {
        System.out.println();
        System.out.print("Enter Item Name : ");
        String name = sc.nextLine();
        System.out.print("Enter Price : ");
        double price = InputUtil.getDoubleInput(sc);

        System.out.println();
        System.out.println("Select Category");
        System.out.println("1. PIZZA");
        System.out.println("2. BURGER");
        System.out.println("3. CHINESE");
        System.out.println("4. SOUTH_INDIAN");
        System.out.println("5. DRINK");
        System.out.println("6. DESSERT");
        System.out.print("Choice : ");

        int choice = InputUtil.getIntInput(sc);

        Category category;

        switch (choice) {
            case 1:
                category = Category.PIZZA;
                break;
            case 2:
                category = Category.BURGER;
                break;
            case 3:
                category = Category.CHINESE;
                break;
            case 4:
                category = Category.SOUTH_INDIAN;
                break;
            case 5:
                category = Category.DRINK;

                break;
            case 6:
                category = Category.DESSERT;
                break;
            default:
                System.out.println("Invalid Category");
                return;
        }

        MenuItem item = new MenuItem(name, price, category);

        adminController.addMenuItem(item);

        System.out.println();
        System.out.println("Menu Item Added Successfully.");
    }

    private void removeMenuItem() {
        viewAllMenuItems();

        List<MenuItem> menuItems = adminController.getAllMenuItems();

        if (menuItems.isEmpty()) {
            return;
        }

        System.out.println();
        System.out.print("Enter Menu Item Id : ");
        int id = InputUtil.getIntInput(sc);

        adminController.removeMenuItem(id);

        System.out.println();
        System.out.println("Menu Item Removed Successfully.");
    }

    private void viewAllDeliveryAgents() {
        List<DeliveryAgent> agents = adminController.getAllDeliveryAgents();

        if (agents.isEmpty()) {
            System.out.println("\nNo Delivery Agents Found.");
            return;
        }

        System.out.println();
        System.out.println("================================ DELIVERY AGENTS ================================");
        System.out.printf("%-5s %-20s %-25s %-15s %-10s%n", "ID", "Name", "Email", "Phone", "Available");
        System.out.println("-----------------------------------------------------------------------------------");

        for (DeliveryAgent agent : agents) {
            System.out.printf("%-5d %-20s %-25s %-15s %-10s%n",
                    agent.getId(), agent.getName(), agent.getEmail(), agent.getPhone(), agent.isAvailable());
        }
    }

    private void viewAvailableAgents() {
        List<DeliveryAgent> agents = adminController.getAvailableAgents();

        if (agents.isEmpty()) {
            System.out.println("\nNo Available Agents.");
            return;
        }

        System.out.println();
        System.out.println("========== AVAILABLE AGENTS ==========");
        System.out.printf("%-5s %-20s %-15s%n", "ID", "Name", "Phone");
        System.out.println("---------------------------------------");

        for (DeliveryAgent agent : agents) {
            System.out.printf("%-5d %-20s %-15s%n", agent.getId(), agent.getName(), agent.getPhone());
        }
    }

    private void assignDeliveryAgent() {
        List<Order> orders = adminController.getPendingOrders();

        if (orders.isEmpty()) {
            System.out.println("\nNo Pending Orders.");
            return;
        }

        System.out.println();
        System.out.println("============== PENDING ORDERS ==============");

        for (Order order : orders) {
            System.out.println("--------------------------------------------");
            System.out.println("Order ID : " + order.getId());
            System.out.println("Customer : " + order.getCustomer().getName());
            System.out.println("Amount   : ₹" + order.getTotalAmount());
            System.out.println("Status   : " + order.getStatus());
            System.out.println("Items :");

            for (OrderItem item : order.getOrderItems()) {
                System.out.println("   " + item.getMenuItem().getName() + " x " + item.getQuantity());
            }
        }

        System.out.println();
        viewAvailableAgents();

        System.out.print("Enter Order ID : ");
        int orderId = InputUtil.getIntInput(sc);

        System.out.print("Enter Delivery Agent ID : ");
        int agentId = InputUtil.getIntInput(sc);

        adminController.assignAgent(orderId, agentId);
    }

    private void viewAllCustomers() {
        List<Customer> customers = adminController.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("\nNo Customers Found.");
            return;
        }

        System.out.println();
        System.out.println("================================ CUSTOMERS ================================");
        System.out.printf("%-5s %-20s %-25s %-15s%n", "ID", "Name", "Email", "Phone");
        System.out.println("-----------------------------------------------------------------------------");

        for (Customer customer : customers) {
            System.out.printf("%-5d %-20s %-25s %-15s%n",
                    customer.getId(), customer.getName(), customer.getEmail(), customer.getPhone());
        }
    }

    private void viewAllOrders() {
        List<Order> orders = adminController.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("\nNo Orders Found.");
            return;
        }

        System.out.println();
        System.out.println("=============== ALL ORDERS ===============");

        for (Order order : orders) {
            System.out.println("------------------------------------------");
            System.out.println("Order ID : " + order.getId());
            System.out.println("Customer : " + order.getCustomer().getName());
            System.out.println("Status   : " + order.getStatus());
            System.out.println("Amount   : ₹" + order.getTotalAmount());

            if (order.getDeliveryAgent() != null) {
                System.out.println("Agent    : " + order.getDeliveryAgent().getName());
            } else {
                System.out.println("Agent    : Not Assigned");
            }

            System.out.println("Items :");

            for (OrderItem item : order.getOrderItems()) {
                System.out.println("   • " + item.getMenuItem().getName() + " x " + item.getQuantity()
                        + " = ₹" + item.getSubTotal());
            }
        }
    }

}