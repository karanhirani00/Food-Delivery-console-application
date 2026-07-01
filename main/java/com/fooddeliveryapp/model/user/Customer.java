package com.fooddeliveryapp.model.user;

import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.model.cart.Cart;
import com.fooddeliveryapp.model.order.Order;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {

    private Cart cart;

    private List<Address> addresses;

    private List<Order> orders;

    public Customer() {

        super();

        this.cart = new Cart(this);

        this.addresses = new ArrayList<>();

        this.orders = new ArrayList<>();

    }

    public Customer(String name,
                    String email,
                    String phone,
                    String password,
                    Role role) {

        super(name, email, phone, password, role);

        this.cart = new Cart(this);

        this.addresses = new ArrayList<>();

        this.orders = new ArrayList<>();

    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public List<Address> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

}