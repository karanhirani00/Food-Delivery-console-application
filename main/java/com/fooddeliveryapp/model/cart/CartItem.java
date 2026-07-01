package com.fooddeliveryapp.model.cart;

import com.fooddeliveryapp.model.menu.MenuItem;

import java.io.Serializable;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MenuItem menuItem;
    private int quantity;

    public CartItem() {

    }

    public CartItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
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

    public double getSubTotal() {
        return menuItem.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "menuItem=" + menuItem.getName() +
                ", quantity=" + quantity +
                ", subTotal=" + getSubTotal() +
                '}';
    }
}