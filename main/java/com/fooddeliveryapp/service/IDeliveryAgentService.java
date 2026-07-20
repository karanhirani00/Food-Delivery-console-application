package com.fooddeliveryapp.service;

import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.DeliveryAgent;

import java.util.List;

public interface IDeliveryAgentService {

    List<Order> getAssignedOrders(DeliveryAgent agent);

    void acceptOrder(DeliveryAgent agent, int orderId);

    void markOrderDelivered(DeliveryAgent agent, int orderId);

    List<Order> getCompletedOrders(DeliveryAgent agent);

}