package com.fooddeliveryapp.controller;

import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.service.AuthService;
import com.fooddeliveryapp.service.IDeliveryAgentService;

import java.util.List;

public class DeliveryAgentController {

    private final AuthService authService;
    private final IDeliveryAgentService deliveryAgentService;

    public DeliveryAgentController(AuthService authService, IDeliveryAgentService deliveryAgentService) {

        this.authService = authService;
        this.deliveryAgentService = deliveryAgentService;

    }



    public User login(String email, String password) {

        return authService.login(email, password);

    }

    public void logout() {

        authService.logout();

    }



    public List<Order> getAssignedOrders(DeliveryAgent agent) {

        return deliveryAgentService.getAssignedOrders(agent);

    }

    public void acceptOrder(DeliveryAgent agent,
                            int orderId) {

        deliveryAgentService.acceptOrder(agent, orderId);

    }

    public void markOrderDelivered(DeliveryAgent agent,
                                   int orderId) {

        deliveryAgentService.markOrderDelivered(agent, orderId);

    }

    public List<Order> getCompletedOrders(DeliveryAgent agent) {

        return deliveryAgentService.getCompletedOrders(agent);

    }

}