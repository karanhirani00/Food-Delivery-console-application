package com.fooddeliveryapp.ui;

import com.fooddeliveryapp.controller.DeliveryAgentController;
import com.fooddeliveryapp.exceptions.InvalidArgumentException;
import com.fooddeliveryapp.exceptions.InvalidCredentialsException;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.order.OrderItem;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.utility.InputUtil;

import java.util.List;
import java.util.Scanner;

public class DeliveryAgentUI {

    private final Scanner sc;
    private final DeliveryAgentController deliveryAgentController;
    private DeliveryAgent currentAgent;

    public DeliveryAgentUI(DeliveryAgentController deliveryAgentController) {
        this.deliveryAgentController = deliveryAgentController;
        this.sc = new Scanner(System.in);
    }

    public void menu() {
        while (true) {
            System.out.println();
            System.out.println("=================================");
            System.out.println("      DELIVERY AGENT");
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
            System.out.println("========= LOGIN =========");
            System.out.print("Email : ");
            String email = sc.nextLine();
            System.out.print("Password : ");
            String password = sc.nextLine();

            try {
                User user = deliveryAgentController.login(email, password);

                if (user == null) {
                    System.out.println("Invalid Email or Password.");
                    return;
                }

                if (!(user instanceof DeliveryAgent)) {
                    System.out.println("Access Denied.");
                    return;
                }

                currentAgent = (DeliveryAgent) user;
                System.out.println();
                System.out.println("Welcome " + currentAgent.getName());
                deliveryDashboard();
                return;

            }  catch (InvalidArgumentException | InvalidCredentialsException e) {
                System.out.println();
                System.out.println("Error : " + e.getMessage());
                System.out.println("Please try again.\n");
            }
        }
    }

    private void deliveryDashboard() {
        while (true) {
            String name = currentAgent.getName();

            if (name.length() > 24) {
                name = name.substring(0, 21) + "...";
            }

            System.out.println();
            System.out.println("╔══════════════════════════════════════╗");
            System.out.printf("║ 👤 %-29s║%n", name);
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║ 1. View Assigned Orders             ║");
            System.out.println("║ 2. Accept Order                     ║");
            System.out.println("║ 3. Mark Order Delivered             ║");
            System.out.println("║ 4. View Completed Orders            ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║ 0. Logout                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Enter Choice : ");

            int choice = InputUtil.getIntInput(sc);

            switch (choice) {
                case 1:
                    viewAssignedOrders();
                    break;
                case 2:
                    acceptOrder();
                    break;
                case 3:
                    markDelivered();
                    break;
                case 4:
                    viewCompletedOrders();
                    break;
                case 0:
                    deliveryAgentController.logout();
                    currentAgent = null;
                    System.out.println("Logout Successfully.");
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    private void viewAssignedOrders() {
        List<Order> orders = deliveryAgentController.getAssignedOrders(currentAgent);

        if (orders.isEmpty()) {
            System.out.println("\nNo Assigned Orders.");
            return;
        }

        System.out.println();
        System.out.println("=========== ASSIGNED ORDERS ===========");

        for (Order order : orders) {
            System.out.println("---------------------------------------");
            System.out.println("Order ID : " + order.getId());
            System.out.println("Customer : " + order.getCustomer().getName());
            System.out.println("Status   : " + order.getStatus());
            System.out.println("Amount   : ₹" + order.getTotalAmount());
            System.out.println();
            System.out.println("Items :");

            for (OrderItem item : order.getOrderItems()) {
                System.out.println("   • " + item.getMenuItem().getName() + " x " + item.getQuantity()
                        + " = ₹" + item.getSubTotal());
            }

            System.out.println();
            System.out.println("Address : " + order.getAddress().getAddressName());
            System.out.println("---------------------------------------");
        }
    }

    private void acceptOrder() {
        List<Order> orders = deliveryAgentController.getAssignedOrders(currentAgent);

        if (orders.isEmpty()) {
            System.out.println("\nNo Assigned Orders.");
            return;
        }

        viewAssignedOrders();

        System.out.print("\nEnter Order ID : ");
        int orderId = InputUtil.getIntInput(sc);

        deliveryAgentController.acceptOrder(currentAgent, orderId);

        System.out.println("\nOrder Accepted Successfully.");
    }

    private void markDelivered() {
        List<Order> orders = deliveryAgentController.getAssignedOrders(currentAgent);

        if (orders.isEmpty()) {
            System.out.println("\nNo Assigned Orders.");
            return;
        }

        viewAssignedOrders();

        System.out.print("\nEnter Order ID : ");
        int orderId = InputUtil.getIntInput(sc);

        deliveryAgentController.markOrderDelivered(currentAgent, orderId);

        System.out.println("\nOrder Marked As Delivered.");
    }

    private void viewCompletedOrders() {
        List<Order> orders = deliveryAgentController.getCompletedOrders(currentAgent);

        if (orders.isEmpty()) {
            System.out.println("\nNo Completed Orders.");
            return;
        }

        System.out.println();
        System.out.println("============== COMPLETED ORDERS ==============");

        for (Order order : orders) {
            System.out.println("----------------------------------------------");
            System.out.printf("%-15s : %d%n", "Order ID", order.getId());
            System.out.printf("%-15s : %s%n", "Customer", order.getCustomer().getName());
            System.out.printf("%-15s : ₹%.2f%n", "Amount", order.getTotalAmount());
            System.out.printf("%-15s : %s%n", "Status", order.getStatus());

            if (order.getAddress() != null) {
                System.out.printf("%-15s : %s%n", "Address", order.getAddress().getAddressName());
            }

            System.out.println("Items");

            for (OrderItem item : order.getOrderItems()) {
                System.out.printf("   %-20s x %-3d ₹%.2f%n",
                        item.getMenuItem().getName(), item.getQuantity(), item.getSubTotal());
            }

            System.out.println("----------------------------------------------");
        }
    }

}