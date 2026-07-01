package com.fooddeliveryapp.service.impl;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Admin;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.service.IAdminService;
import com.fooddeliveryapp.storage.DataStore;

import java.util.ArrayList;
import java.util.List;

import static com.fooddeliveryapp.enums.Role.CUSTOMER;

public class AdminServiceImpl implements IAdminService {

    @Override
    public void updateMenuItemAvailability(int menuItemId, boolean available) {

        MenuItem selectedItem = null;
        for (MenuItem item : DataStore.menuItems) {
            if (item.getId() == menuItemId) {
                selectedItem = item;
                break;
            }
        }

        if (selectedItem == null) {
            System.out.println("Menu Item Not Found.");
            return;
        }
        selectedItem.setAvailable(available);
        System.out.println("Menu Item '" + selectedItem.getName() + "' availability updated to " + available);
        if(!available) {
            DataStore.users.stream().filter(user -> user instanceof Customer).map(user -> (Customer) user)
                    .forEach(customer -> {
                        customer.getCart().getItems().removeIf(cartItem -> cartItem.getMenuItem().getId() == menuItemId);
                    });
        }
    }

    @Override
    public void addMenuItem(MenuItem item) {
        DataStore.menuItems.add(item);

    }

    @Override
    public void removeMenuItem(int menuItemId) {

        DataStore.menuItems.removeIf(item -> item.getId() == menuItemId);

        DataStore.users.stream().filter(user -> user instanceof Customer).map(user -> (Customer) user)
                .forEach(customer -> {customer.getCart().getItems().removeIf(cartItem -> cartItem.getMenuItem().getId() == menuItemId);});


    }

    @Override
    public List<MenuItem> getAllMenuItems() {

        return DataStore.menuItems;

    }

    @Override
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        for (User user : DataStore.users) {
            if (user instanceof Customer) {
                customers.add((Customer) user);
            }
        }

        return customers;
    }

    @Override
    public List<DeliveryAgent> getAllDeliveryAgents() {
        List<DeliveryAgent> agents = new ArrayList<>();
        for (User user : DataStore.users) {
            if (user instanceof DeliveryAgent) {
                agents.add((DeliveryAgent) user);
            }
        }
        return agents;
    }

    @Override
    public List<Order> getAllOrders() {
        return DataStore.orders;

    }

    @Override
    public List<Order> getUnassignedOrders() {
        List<Order> orders = new ArrayList<>();
        for (Order order : DataStore.orders) {
            if (order.getDeliveryAgent() == null) {
                orders.add(order);

            }
        }
        return orders;
    }

    @Override
    public List<DeliveryAgent> getAvailableAgents() {

        List<DeliveryAgent> agents = new ArrayList<>();
        for (User user : DataStore.users) {
            if (user instanceof DeliveryAgent) {
                DeliveryAgent agent = (DeliveryAgent) user;
                if (agent.isAvailable()) {
                    agents.add(agent);

                }
            }
        }

        return agents;
    }

    @Override
    public void manualAssignAgent(int orderId, int agentId) {

        Order selectedOrder = null;
        DeliveryAgent selectedAgent = null;

        for (Order order : DataStore.orders) {
            if (order.getId() == orderId) {
                selectedOrder = order;
                break;

            }
        }

        for (User user : DataStore.users) {
            if (user instanceof DeliveryAgent) {
                DeliveryAgent agent = (DeliveryAgent) user;

                if (agent.getId() == agentId) {
                    selectedAgent = agent;
                    break;

                }
            }
        }

        if (selectedOrder == null || selectedAgent == null) {
            System.out.println("Order or Delivery Agent Not Found.");
            return;

        }

        if (!selectedAgent.isAvailable()) {
            System.out.println("Delivery Agent is Busy.");
            return;

        }

        selectedOrder.setDeliveryAgent(selectedAgent);
        selectedOrder.setStatus(OrderStatus.CONFIRMED);
        selectedAgent.setAvailable(false);
        System.out.println("Delivery Agent Assigned Successfully.");

    }

}