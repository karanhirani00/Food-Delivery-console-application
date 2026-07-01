package com.fooddeliveryapp.service;

import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;

import java.util.List;

public interface IAdminService {


    void updateMenuItemAvailability(int menuItemId, boolean available);

    void addMenuItem(MenuItem item);

    void removeMenuItem(int menuItemId);

    List<MenuItem> getAllMenuItems();

    List<Customer> getAllCustomers();

    List<DeliveryAgent> getAllDeliveryAgents();

    List<Order> getAllOrders();

    List<Order> getUnassignedOrders();

    List<DeliveryAgent> getAvailableAgents();

    void manualAssignAgent(int orderId, int agentId);
}