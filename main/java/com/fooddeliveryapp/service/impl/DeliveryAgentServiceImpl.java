package com.fooddeliveryapp.service.impl;

import com.fooddeliveryapp.enums.OrderStatus;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.service.IDeliveryAgentService;
import com.fooddeliveryapp.storage.DataStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeliveryAgentServiceImpl implements IDeliveryAgentService {

    @Override
    public List<Order> getAssignedOrders(DeliveryAgent agent) {

        List<Order> assignedOrders = new ArrayList<>();

        for (Order order : DataStore.orders) {

            if (order.getDeliveryAgent() != null
                    && order.getDeliveryAgent().getId() == agent.getId()
                    && order.getStatus() != OrderStatus.DELIVERED) {

                assignedOrders.add(order);

            }

        }

        return assignedOrders;

    }

    @Override
    public void acceptOrder(DeliveryAgent agent, int orderId) {

        for (Order order : DataStore.orders) {

            if (order.getId() == orderId
                    && order.getDeliveryAgent() != null
                    && order.getDeliveryAgent().getId() == agent.getId()) {

                order.setStatus(OrderStatus.CONFIRMED);

                agent.setOrderAssignTime(LocalDateTime.now());

                agent.setAvailable(false);

                System.out.println("Order Accepted Successfully.");

                return;

            }

        }

        System.out.println("Order Not Found.");

    }

    @Override
    public void markOrderDelivered(DeliveryAgent agent, int orderId) {

        for (Order order : DataStore.orders) {

            if (order.getId() == orderId
                    && order.getDeliveryAgent() != null
                    && order.getDeliveryAgent().getId() == agent.getId()) {

                order.setStatus(OrderStatus.DELIVERED);

                agent.setAvailable(true);

                agent.setLastFreeTime(LocalDateTime.now());

                System.out.println("Order Delivered Successfully.");

                return;

            }

        }

        System.out.println("Order Not Found.");

    }

    @Override
    public List<Order> getCompletedOrders(DeliveryAgent agent) {

        List<Order> completedOrders = new ArrayList<>();

        for (Order order : DataStore.orders) {

            if (order.getDeliveryAgent() != null && order.getDeliveryAgent().getId() == agent.getId() && order.getStatus() == OrderStatus.DELIVERED) {

                completedOrders.add(order);

            }

        }

        return completedOrders;

    }

}