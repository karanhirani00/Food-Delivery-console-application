package com.fooddeliveryapp.service;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.repository.OrderRepository;
import com.fooddeliveryapp.repository.UserRepository;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class OrderQueueManager {

    private static final OrderQueueManager instance = new OrderQueueManager();

    private final BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>();
    private final UserRepository userRepository = new UserRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private OrderQueueManager() {
    }

    public static OrderQueueManager getInstance() {
        return instance;
    }

    public void enqueueOrder(Order order) {
        orderQueue.add(order);
        System.out.println("[Queue] Order #" + order.getId() + " added to assignment queue.");
    }
    public void requeuePendingOrders() {
        for (Order order : findPendingOrders()) {
            enqueueOrder(order);
        }
    }

    public void startProcessing() {
        Thread worker = new Thread(this::processQueue);
        worker.setDaemon(true);
        worker.start();
    }

    private void processQueue() {
        while (true) {
            try {
                Order order = orderQueue.take();
                DeliveryAgent agent = findAvailableAgent();

                if (agent == null) {

                    Thread.sleep(3000);
                    orderQueue.add(order);
                } else {
                    assignAgent(order, agent);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private DeliveryAgent findAvailableAgent() {
        try {
            List<DeliveryAgent> available = userRepository.findAvailableAgents();
            return available.isEmpty() ? null : available.get(0);
        } catch (SQLException e) {
            System.out.println("Could not fetch available agents: " + e.getMessage());
            return null;
        }
    }

    private List<Order> findPendingOrders() {
        try {
            return orderRepository.findPending();
        } catch (SQLException e) {
            System.out.println("Could not fetch pending orders: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private void assignAgent(Order order, DeliveryAgent agent) {
        try {
            orderRepository.assignDeliveryAgent(order.getId(), agent.getId());
            orderRepository.updateStatus(order.getId(), OrderStatus.CONFIRMED);

            agent.setAvailable(false);
            userRepository.update(agent);

            System.out.println("[Queue] Order #" + order.getId() + " auto-assigned to Agent " + agent.getName());
        } catch (SQLException e) {
            System.out.println("Could not assign agent: " + e.getMessage());
        }
    }
}
