package com.fooddeliveryapp.service;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.storage.DataStore;

import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class OrderQueueManager {


    private static final OrderQueueManager instance = new OrderQueueManager();

    private final BlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>();

    private OrderQueueManager() { }

    public static OrderQueueManager getInstance() {
        return instance;
    }


    public void enqueueOrder(Order order) {
        orderQueue.add(order);
        System.out.println("[Queue] Order #" + order.getId() + " added to assignment queue.");
    }

    public void startProcessing() {
        Thread worker = new Thread(this::processQueue);
        worker.setName("OrderAssignmentThread");
        worker.setDaemon(true);
        worker.start();
    }

    private void processQueue() {
        while (true) {
            try {
                Order order = orderQueue.take();

                DeliveryAgent agent = findAvailableAgent();

                if (agent != null) {
                    assignAgent(order, agent);
                } else {
                 //   System.out.println("[Queue] No agent free for Order #" + order.getId() + ". Retrying in 3 sec...");
                    Thread.sleep(3000);
                    orderQueue.put(order);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private DeliveryAgent findAvailableAgent() {
        for (User user : DataStore.users) {
            if (user instanceof DeliveryAgent agent && agent.isAvailable()) {
                return agent;
            }
        }
        return null;
    }

    private void assignAgent(Order order, DeliveryAgent agent) {
        order.setDeliveryAgent(agent);
        order.setStatus(OrderStatus.CONFIRMED);

        agent.setAvailable(false);
        agent.setOrderAssignTime(LocalDateTime.now());

        System.out.println("[Queue] Order #" + order.getId() + " auto-assigned to Agent " + agent.getName());
    }


}