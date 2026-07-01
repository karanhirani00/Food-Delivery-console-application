package com.fooddeliveryapp.ui;

import com.fooddeliveryapp.controller.AuthController;
import com.fooddeliveryapp.controller.CustomerController;
import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.enums.PaymentMethod;
import com.fooddeliveryapp.exceptions.InvalidArgumentException;
import com.fooddeliveryapp.exceptions.InvalidCredentialsException;
import com.fooddeliveryapp.exceptions.UserAlreadyExistsException;
import com.fooddeliveryapp.model.cart.CartItem;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.order.OrderItem;
import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.service.OrderQueueManager;
import com.fooddeliveryapp.storage.FileStorage;
import com.fooddeliveryapp.utility.InputUtil;

import java.util.List;
import java.util.Scanner;

public class CustomerUI {

    private final Scanner sc;
    private final AuthController authController;
    private final CustomerController customerController;
    private Customer currentCustomer;

    public CustomerUI(AuthController authController, CustomerController customerController) {
        this.authController = authController;
        this.customerController = customerController;
        this.sc = new Scanner(System.in);
    }

    public void menu() {
        while (true) {
            System.out.println();
            System.out.println("====================================");
            System.out.println("          CUSTOMER MENU");
            System.out.println("====================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Back");
            System.out.print("Enter Choice : ");

            int choice = InputUtil.getIntInput(sc);

            switch (choice) {
                case 1:
                    register();
                    break;
                case 2:
                    login();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    private void register() {
        while (true) {
            System.out.println();
            System.out.println("========= REGISTER =========");
            System.out.print("Name : ");
            String name = sc.nextLine();
            System.out.print("Email : ");
            String email = sc.nextLine();
            System.out.print("Phone : ");
            String phone = sc.nextLine();
            System.out.print("Password : ");
            String password = sc.nextLine();

            try {
                Customer customer = authController.registerCustomer(name, email, phone, password);

                if (customer == null) {
                    System.out.println("Registration Failed.");
                } else {
                    System.out.println("Registration Successful.");
                }
                return;

            } catch (InvalidArgumentException | InvalidCredentialsException | UserAlreadyExistsException  e) {
                System.out.println();
                System.out.println("Error : " + e.getMessage());
                System.out.println("Please try again.\n");
            }
        }
    }

    private void login() {
        while (true) {
            System.out.println();
            System.out.println("========== LOGIN ==========");
            System.out.print("Email : ");
            String email = sc.nextLine();
            System.out.print("Password : ");
            String password = sc.nextLine();

            try {
                User user = authController.login(email, password);

                if (user == null) {
                    System.out.println("Invalid Email or Password.");
                    return;
                }

                if (!(user instanceof Customer)) {
                    System.out.println("Access Denied.");
                    return;
                }

                currentCustomer = (Customer) user;
                System.out.println();
                System.out.println("Welcome " + currentCustomer.getName());
                customerDashboard();
                return;

            }  catch (InvalidArgumentException | InvalidCredentialsException e) {
                System.out.println();
                System.out.println("Error : " + e.getMessage());
                System.out.println("Please try again.\n");
            }
        }
    }

    private void customerDashboard() {
        while (true) {
            String name = currentCustomer.getName();

            if (name.length() > 24) {
                name = name.substring(0, 21) + "...";
            }

            System.out.println();
            System.out.println("╔══════════════════════════════════════╗");
            System.out.printf ("║ 👤 %-29s║%n", name);
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║            MENU                      ║");
            System.out.println("║  1. View Menu                        ║");
            System.out.println("║  2. View Categories                  ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║            CART                      ║");
            System.out.println("║  3. Add Item To Cart                 ║");
            System.out.println("║  4. View Cart                        ║");
            System.out.println("║  5. Remove Item From Cart            ║");
            System.out.println("║  6. Update Quantity                  ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║          ADDRESS                     ║");
            System.out.println("║  7. Add Address                      ║");
            System.out.println("║  8. View Addresses                   ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║           ORDER                      ║");
            System.out.println("║  9. Place Order                      ║");
            System.out.println("║ 10. Order History                    ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  0. Logout                           ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Enter Choice : ");

            int choice = InputUtil.getIntInput(sc);

            switch (choice) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    viewCategories();
                    break;
                case 3:
                    addToCart();
                    break;
                case 4:
                    viewCart();
                    break;
                case 5:
                    removeFromCart();
                    break;
                case 6:
                    updateCartQuantity();
                    break;
                case 7:
                    addAddress();
                    break;
                case 8:
                    viewAddresses();
                    break;
                case 9:
                    placeOrder();
                    break;
                case 10:
                    viewOrderHistory();
                    break;
                case 0:
                    authController.logout();
                    currentCustomer = null;

                    System.out.println("Logout Successfully.");
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }

    private void viewMenu() {
        List<MenuItem> menuItems = customerController.getAvailableMenuItems();

        if (menuItems.isEmpty()) {
            System.out.println("\nNo Menu Items Available.");
            return;
        }

        System.out.println();
        System.out.println("=============================== MENU ===============================");
        System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Name", "Category", "Price");
        System.out.println("----------------------------------------------------------------------");

        for (MenuItem item : menuItems) {
            System.out.printf("%-5d %-20s %-15s ₹%-9.2f%n",
                    item.getId(), item.getName(), item.getCategory(), item.getPrice());
        }
    }

    private void viewCategories() {
        List<Category> categories = customerController.getMenuCategories();

        System.out.println();
        System.out.println("========== CATEGORIES ==========");

        for (Category category : categories) {
            System.out.println(category);
        }
    }

    private void addToCart() {
        viewMenu();

        System.out.println();
        System.out.print("Enter Menu Item Id : ");
        int id = InputUtil.getIntInput(sc);

        MenuItem selectedItem = null;
        List<MenuItem> menuItems = customerController.getAvailableMenuItems();

        for (MenuItem item : menuItems) {
            if (item.getId() == id) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null) {
            System.out.println("Invalid Menu Item.");
            return;
        }

        System.out.print("Enter Quantity : ");
        int quantity;
        while (true) {
            quantity = InputUtil.getIntInput(sc);
            if (quantity > 0 && quantity <= 20) {
                break;
            }
            System.out.println("Invalid quantity. Please enter between 1 and 20.");
            System.out.print("Enter Quantity : ");
        }

        customerController.addToCart(currentCustomer, selectedItem, quantity);

        System.out.println();
        System.out.println("Item Added To Cart Successfully.");
    }

    private void viewCart() {
        List<CartItem> cartItems = customerController.viewCart(currentCustomer);

        if (cartItems.isEmpty()) {
            System.out.println("\nCart is Empty.");
            return;
        }

        double total = 0;

        System.out.println();
        System.out.println("=============================== YOUR CART ===============================");
        System.out.printf("%-5s %-20s %-10s %-10s %-10s%n", "ID", "Item", "Price", "Quantity", "Subtotal");
        System.out.println("----------------------------------------------------------------------------");

        for (CartItem item : cartItems) {
            double subTotal = item.getSubTotal();
            total += subTotal;

            System.out.printf("%-5d %-20s ₹%-9.2f %-10d ₹%-9.2f%n",
                    item.getMenuItem().getId(), item.getMenuItem().getName(),
                    item.getMenuItem().getPrice(), item.getQuantity(), subTotal);
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.println("Total Amount : ₹" + total);
    }

    private void removeFromCart() {
        viewCart();

        List<CartItem> cartItems = customerController.viewCart(currentCustomer);

        if (cartItems.isEmpty()) {
            return;
        }

        System.out.print("\nEnter Menu Item Id : ");
        int id = InputUtil.getIntInput(sc);

        MenuItem selectedItem = null;

        for (CartItem item : cartItems) {
            if (item.getMenuItem().getId() == id) {
                selectedItem = item.getMenuItem();
                break;
            }
        }

        if (selectedItem == null) {
            System.out.println("Invalid Item.");
            return;
        }

        customerController.removeFromCart(currentCustomer, selectedItem);

        System.out.println("Item Removed Successfully.");
    }

    private void updateCartQuantity() {
        viewCart();

        List<CartItem> cartItems = customerController.viewCart(currentCustomer);

        if (cartItems.isEmpty()) {
            return;
        }

        System.out.print("\nEnter Menu Item Id : ");
        int id = InputUtil.getIntInput(sc);

        MenuItem selectedItem = null;

        for (CartItem item : cartItems) {
            if (item.getMenuItem().getId() == id) {
                selectedItem = item.getMenuItem();
                break;
            }
        }

        if (selectedItem == null) {
            System.out.println("Invalid Item.");
            return;
        }

        System.out.print("Enter New Quantity : ");
        int quantity = InputUtil.getIntInput(sc);

        customerController.updateCartQuantity(currentCustomer, selectedItem, quantity);

        System.out.println("Quantity Updated Successfully.");
    }

    private void addAddress() {
        System.out.println();
        System.out.print("Enter Address : ");
        String address = sc.nextLine();

        customerController.addAddress(currentCustomer, address);

        System.out.println("Address Added Successfully.");
    }

    private void viewAddresses() {
        List<Address> addresses = customerController.getAddresses(currentCustomer);

        if (addresses.isEmpty()) {
            System.out.println("\nNo Address Found.");
            return;
        }

        System.out.println();
        System.out.println("=============================== ADDRESSES ===============================");
        System.out.printf("%-5s %-40s%n", "ID", "Address");
        System.out.println("----------------------------------------------------------------------------");

        for (Address address : addresses) {
            System.out.printf("%-5d %-40s%n", address.getId(), address.getAddressName());
        }
    }

    private void placeOrder() {
        List<Address> addresses = customerController.getAddresses(currentCustomer);

        if (addresses.isEmpty()) {
            System.out.println("Please Add Address First.");
            return;
        }

        if (customerController.viewCart(currentCustomer).isEmpty()) {
            System.out.println("Cart is Empty.");
            return;
        }

        viewAddresses();

        System.out.println();
        System.out.print("Enter Address Id : ");
        int id = InputUtil.getIntInput(sc);

        Address selectedAddress = null;

        for (Address address : addresses) {
            if (address.getId() == id) {
                selectedAddress = address;
                break;
            }
        }

        if (selectedAddress == null) {
            System.out.println("Invalid Address.");
            return;
        }

        System.out.println();
        System.out.println("Payment Method");
        System.out.println("1. CASH");
        System.out.println("2. ONLINE");
        System.out.print("Choice : ");

        int choice = InputUtil.getIntInput(sc);

        PaymentMethod paymentMethod;

        switch (choice) {
            case 1:
                paymentMethod = PaymentMethod.CASH;
                break;
            case 2:
                paymentMethod = PaymentMethod.UPI;
                break;
            default:
                System.out.println("Invalid Choice");
                return;
        }

        Order order = customerController.placeOrder(currentCustomer, selectedAddress, paymentMethod);

        OrderQueueManager.getInstance().enqueueOrder(order);

        if (order == null) {
            System.out.println("Order Failed.");
        } else {
            System.out.println();
            System.out.println("Order Placed Successfully.");
            System.out.println("Order Id : " + order.getId());
            System.out.println("Total Amount : ₹" + order.getTotalAmount());
        }
    }

    private void viewOrderHistory() {
        List<Order> orders = customerController.viewOrderHistory(currentCustomer);

        if (orders.isEmpty()) {
            System.out.println("\nNo Orders Found.");
            return;
        }

        System.out.println();
        System.out.println("============= ORDER HISTORY =============");

        for (Order order : orders) {
            System.out.println("-----------------------------------------");
            System.out.println("Order Id : " + order.getId());
            System.out.println("Status   : " + order.getStatus());
            System.out.println("Amount   : ₹" + order.getTotalAmount());
            System.out.println("Payment  : " + order.getPaymentMethod());
            System.out.println("Address  : " + order.getAddress().getAddressName());
            System.out.println();

            for (OrderItem item : order.getOrderItems()) {
                System.out.println(item.getMenuItem().getName() + " x " + item.getQuantity()
                        + " = ₹" + item.getSubTotal());
            }
        }
    }

}