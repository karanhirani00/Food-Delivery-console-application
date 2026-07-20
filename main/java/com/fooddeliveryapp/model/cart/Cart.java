package com.fooddeliveryapp.model.cart;

import com.fooddeliveryapp.model.user.Customer;

import java.util.ArrayList;
import java.util.List;

public class Cart {

    private Customer customer;

    private List<CartItem> items;

    private double totalAmount;

    public Cart() {
        items = new ArrayList<>();
    }

    public Cart(Customer customer) {
        this.customer = customer;
        this.items = new ArrayList<>();
        this.totalAmount = 0;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<CartItem> getItems() {
        return items;
    }


    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void addItem(CartItem item) {
        items.add(item);
    }


}