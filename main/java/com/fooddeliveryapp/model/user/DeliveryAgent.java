package com.fooddeliveryapp.model.user;

import com.fooddeliveryapp.enums.Role;

import java.time.LocalDateTime;

public class DeliveryAgent extends User {
    private boolean available;
    private LocalDateTime orderAssignTime;
    private LocalDateTime lastFreeTime;

    public DeliveryAgent() {
        super();
    }

    public DeliveryAgent(String name, String email, String phone, String password, Role role) {
        super(name, email, phone, password, role);
        this.available = true;
        this.lastFreeTime = LocalDateTime.now();
        this.orderAssignTime = null;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public LocalDateTime getOrderAssignTime() {
        return orderAssignTime;
    }

    public void setOrderAssignTime(LocalDateTime orderAssignTime) {
        this.orderAssignTime = orderAssignTime;
    }

    public LocalDateTime getLastFreeTime() {
        return lastFreeTime;
    }

    public void setLastFreeTime(LocalDateTime lastFreeTime) {
        this.lastFreeTime = lastFreeTime;
    }
}