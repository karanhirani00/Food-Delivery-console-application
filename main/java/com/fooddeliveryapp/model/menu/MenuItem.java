package com.fooddeliveryapp.model.menu;
import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.storage.DataStore;

import java.io.Serializable;


public class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private  int id;
    private String name;
    private double price;
    private Category category;
    private boolean available;
    public  static   int counter ;

    public MenuItem() {

    }

    public MenuItem(String name, double price, Category category) {
        this.id = ++counter;
        this.name = name;
        this.price = price;
        this.category = category;
        this.available = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {

        return "MenuItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category=" + category +
                ", available=" + available +
                '}';
    }
}