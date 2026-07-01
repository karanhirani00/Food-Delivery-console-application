package com.fooddeliveryapp.model.cart;

import com.fooddeliveryapp.model.user.Customer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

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

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void addItem(CartItem item) {
        items.add(item);
    }

    public void clearCart() {
        items.clear();
        totalAmount = 0;
    }
}