package com.fooddeliveryapp.model.user;

import com.fooddeliveryapp.enums.Role;

public class DeliveryAgent extends User {
    private boolean available;

    public DeliveryAgent() {
        super();
    }

    public DeliveryAgent(String name, String email, String phone, String password, Role role) {
        super(name, email, phone, password, role);
        this.available = true;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
