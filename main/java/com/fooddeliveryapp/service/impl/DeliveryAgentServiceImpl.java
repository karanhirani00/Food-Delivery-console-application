package com.fooddeliveryapp.service.impl;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.repository.OrderRepository;
import com.fooddeliveryapp.repository.UserRepository;
import com.fooddeliveryapp.service.IDeliveryAgentService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeliveryAgentServiceImpl implements IDeliveryAgentService {

    private final OrderRepository orderRepository = new OrderRepository();
    private final UserRepository userRepository = new UserRepository();

    @Override
    public List<Order> getAssignedOrders(DeliveryAgent agent) {
        List<Order> assigned = new ArrayList<>();
        for (Order order : ordersFor(agent)) {
            if (order.getStatus() != OrderStatus.DELIVERED) {
                assigned.add(order);
            }
        }
        return assigned;
    }

    @Override
    public void acceptOrder(DeliveryAgent agent, int orderId) {
        try {
            Order order = orderRepository.findById(orderId);
            if (order == null || order.getDeliveryAgent() == null || order.getDeliveryAgent().getId() != agent.getId()) {
                System.out.println("Order Not Found.");
                return;
            }

            orderRepository.updateStatus(orderId, OrderStatus.CONFIRMED);

            agent.setAvailable(false);
            userRepository.update(agent);

            System.out.println("Order Accepted Successfully.");
        } catch (SQLException e) {
            System.out.println("Could not accept order: " + e.getMessage());
        }
    }

    @Override
    public void markOrderDelivered(DeliveryAgent agent, int orderId) {
        try {
            Order order = orderRepository.findById(orderId);
            if (order == null || order.getDeliveryAgent() == null || order.getDeliveryAgent().getId() != agent.getId()) {
                System.out.println("Order Not Found.");
                return;
            }

            orderRepository.updateStatus(orderId, OrderStatus.DELIVERED);

            agent.setAvailable(true);
            userRepository.update(agent);

            System.out.println("Order Delivered Successfully.");
        } catch (SQLException e) {
            System.out.println("Could not update order: " + e.getMessage());
        }
    }

    @Override
    public List<Order> getCompletedOrders(DeliveryAgent agent) {
        List<Order> completed = new ArrayList<>();
        for (Order order : ordersFor(agent)) {
            if (order.getStatus() == OrderStatus.DELIVERED) {
                completed.add(order);
            }
        }
        return completed;
    }

    private List<Order> ordersFor(DeliveryAgent agent) {
        try {
            return orderRepository.findByDeliveryAgent(agent.getId());
        } catch (SQLException e) {
            System.out.println("Could not fetch orders: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
