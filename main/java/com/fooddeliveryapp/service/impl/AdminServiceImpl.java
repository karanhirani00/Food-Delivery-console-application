package com.fooddeliveryapp.service.impl;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.repository.MenuItemRepository;
import com.fooddeliveryapp.repository.OrderRepository;
import com.fooddeliveryapp.repository.UserRepository;
import com.fooddeliveryapp.service.IAdminService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminServiceImpl implements IAdminService {

    private final MenuItemRepository menuItemRepository = new MenuItemRepository();
    private final UserRepository userRepository = new UserRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    @Override
    public void updateMenuItemAvailability(int menuItemId, boolean available) {
        try {
            MenuItem item = menuItemRepository.findById(menuItemId);
            if (item == null) {
                System.out.println("Menu Item Not Found.");
                return;
            }
            item.setAvailable(available);
            menuItemRepository.update(item);
            System.out.println("Menu Item '" + item.getName() + "' availability updated to " + available);
        } catch (SQLException e) {
            System.out.println("Could not update menu item: " + e.getMessage());
        }
    }

    @Override
    public void addMenuItem(MenuItem item) {
        try {
            menuItemRepository.save(item);
        } catch (SQLException e) {
            System.out.println("Could not add menu item: " + e.getMessage());
        }
    }

    @Override
    public void removeMenuItem(int menuItemId) {
        try {
            menuItemRepository.delete(menuItemId);
        } catch (SQLException e) {
            System.out.println("Could not remove menu item: " + e.getMessage());
        }
    }

    @Override
    public List<MenuItem> getAllMenuItems() {
        try {
            return menuItemRepository.findAll();
        } catch (SQLException e) {
            System.out.println("Could not fetch menu items: " + e.getMessage());
            return Collections.emptyList();
        }
    }




    @Override
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        try {
            for (User user : userRepository.findAll()) {
                if (user instanceof Customer) {
                    customers.add((Customer) user);
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not fetch customers: " + e.getMessage());
        }
        return customers;
    }

    @Override
    public List<DeliveryAgent> getAllDeliveryAgents() {
        List<DeliveryAgent> agents = new ArrayList<>();
        try {
            for (User user : userRepository.findAll()) {
                if (user instanceof DeliveryAgent) {
                    agents.add((DeliveryAgent) user);
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not fetch delivery agents: " + e.getMessage());
        }
        return agents;
    }

    @Override
    public List<Order> getAllOrders() {
        try {
            return orderRepository.findAll();
        } catch (SQLException e) {
            System.out.println("Could not fetch orders: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Order> getUnassignedOrders() {
        List<Order> unassigned = new ArrayList<>();
        for (Order order : getAllOrders()) {
            if (order.getDeliveryAgent() == null) {
                unassigned.add(order);
            }
        }
        return unassigned;
    }

    @Override
    public List<DeliveryAgent> getAvailableAgents() {
        try {
            return userRepository.findAvailableAgents();
        } catch (SQLException e) {
            System.out.println("Could not fetch available agents: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public void manualAssignAgent(int orderId, int agentId) {
        try {
            Order order = orderRepository.findById(orderId);
            User agentUser = userRepository.findById(agentId);
            DeliveryAgent agent = (agentUser instanceof DeliveryAgent) ? (DeliveryAgent) agentUser : null;

            if (order == null || agent == null) {
                System.out.println("Order or Delivery Agent Not Found.");
                return;
            }
            if (!agent.isAvailable()) {
                System.out.println("Delivery Agent is Busy.");
                return;
            }

            orderRepository.assignDeliveryAgent(orderId, agentId);
            orderRepository.updateStatus(orderId, OrderStatus.CONFIRMED);

            agent.setAvailable(false);
            userRepository.update(agent);

            System.out.println("Delivery Agent Assigned Successfully.");
        } catch (SQLException e) {
            System.out.println("Could not assign delivery agent: " + e.getMessage());
        }
    }
}
