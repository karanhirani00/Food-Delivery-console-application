package com.fooddeliveryapp.controller;

import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.service.AuthService;
import com.fooddeliveryapp.service.IAdminService;

import java.util.List;

public class AdminController {

    private final AuthService authService;
    private final IAdminService adminService;

    public AdminController(AuthService authService, IAdminService adminService) {
        this.authService = authService;
        this.adminService = adminService;
    }

    public User login(String email, String password) {
        return authService.login(email, password);

    }

    public void logout() {
        authService.logout();

    }



    public void addMenuItem(MenuItem item) {
        adminService.addMenuItem(item);

    }
    public void updateMenuItemAvailability(int menuItemId, boolean available) {
        adminService.updateMenuItemAvailability(menuItemId, available);
    }

    public void removeMenuItem(int id) {
        adminService.removeMenuItem(id);

    }

    public List<MenuItem> getAllMenuItems() {
        return adminService.getAllMenuItems();

    }


    public List<Customer> getAllCustomers() {

        return adminService.getAllCustomers();

    }

    public List<DeliveryAgent> getAllDeliveryAgents() {

        return adminService.getAllDeliveryAgents();

    }


    public List<DeliveryAgent> getAvailableAgents() {

        return adminService.getAvailableAgents();

    }
    public void addDeliveryAgent(DeliveryAgent agent) {
        authService.registerDeliveryAgent(agent);

    }

    public void assignAgent(int orderId, int agentId) {
        adminService.manualAssignAgent(orderId, agentId);

    }



    public List<Order> getAllOrders() {
        return adminService.getAllOrders();

    }

    public List<Order> getPendingOrders() {
        return adminService.getUnassignedOrders();

    }

}