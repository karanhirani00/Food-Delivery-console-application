package com.fooddeliveryapp.model.order;

import com.fooddeliveryapp.model.menu.MenuItem;

import java.io.Serializable;

public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MenuItem menuItem;

    private int quantity;

    private double priceAtOrder;

    public OrderItem() {

    }

    public OrderItem(MenuItem menuItem,
                     int quantity,
                     double priceAtOrder) {

        this.menuItem = menuItem;
        this.quantity = quantity;
        this.priceAtOrder = priceAtOrder;

    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        this.menuItem = menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPriceAtOrder() {
        return priceAtOrder;
    }

    public void setPriceAtOrder(double priceAtOrder) {
        this.priceAtOrder = priceAtOrder;
    }

    public double getSubTotal() {
        return priceAtOrder * quantity;
    }
}