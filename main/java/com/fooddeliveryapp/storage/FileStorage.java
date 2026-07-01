package com.fooddeliveryapp.storage;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;

import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.service.OrderQueueManager;


import java.io.*;
import java.util.*;

public class FileStorage {
    private static final String FILE_NAME = "datastore.ser";


    public static void saveData() {

        Map<String, List<?>> dataDump = new HashMap<>();
        dataDump.put("users", DataStore.users);
        dataDump.put("menuItems", DataStore.menuItems);
        dataDump.put("orders", DataStore.orders);


        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(dataDump);

        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static void loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists() || file.length() == 0) {
            System.out.println("No saved data found. Starting fresh.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Map<String, List<?>> dataDump = (Map<String, List<?>>) ois.readObject();


            if (dataDump.containsKey("users")) DataStore.users = (List<User>) dataDump.get("users");
            if (dataDump.containsKey("menuItems")) DataStore.menuItems = (List<MenuItem>) dataDump.get("menuItems");
            if (dataDump.containsKey("orders")) DataStore.orders = (List<Order>) dataDump.get("orders");

            syncMenuItemCounter();
            syncOrderCounter();
            syncUserCounter();
            syncAddressCounter();
            requeuePendingOrders();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());

        }
    }

    private static void syncMenuItemCounter() {
        int maxId = DataStore.menuItems.stream()
                .mapToInt(MenuItem::getId)
                .max()
                .orElse(0);

        MenuItem.counter = maxId;
    }

    private static void syncOrderCounter() {
        int maxId = DataStore.orders.stream()
                .mapToInt(Order::getId)
                .max()
                .orElse(0);

        Order.counter = maxId;
    }

    private static void syncUserCounter() {
        int maxId = DataStore.users.stream()
                .mapToInt(User::getId)
                .max()
                .orElse(0);
         User.counter = maxId;
    }

    private static void syncAddressCounter() {
        int maxId = DataStore.users.stream()
                .filter(user -> user instanceof Customer)
                .map(user -> (Customer) user)
                .flatMap(customer -> customer.getAddresses().stream())
                .mapToInt(Address::getId)
                .max()
                .orElse(0);

        Address.setCounter(maxId);
    }

    private static void requeuePendingOrders() {
        for (Order order : DataStore.orders) {
            if (order.getStatus() == OrderStatus.PENDING) {
                OrderQueueManager.getInstance().enqueueOrder(order);
            }
        }
    }
}