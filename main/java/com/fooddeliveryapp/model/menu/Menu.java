package com.fooddeliveryapp.model.menu;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Menu implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<MenuItem> menuItems;

    public Menu() {
        menuItems = new ArrayList<>();
    }

    public List<MenuItem> getMenuItems() {
        return menuItems;
    }

    public void setMenuItems(List<MenuItem> menuItems) {
        this.menuItems = menuItems;
    }

    public void addMenuItem(MenuItem menuItem) {
        menuItems.add(menuItem);
    }

    public void removeMenuItem(MenuItem menuItem) {
        menuItems.remove(menuItem);
    }

    public MenuItem getMenuItemById(int id) {

        for (MenuItem item : menuItems) {

            if (item.getId() == id) {
                return item;
            }

        }

        return null;
    }

    public void displayMenu() {

        if (menuItems.isEmpty()) {

            System.out.println("Menu is Empty.");
            return;

        }

        System.out.println("\n========== MENU ==========");

        for (MenuItem item : menuItems) {

            System.out.println(item);

        }

    }
}