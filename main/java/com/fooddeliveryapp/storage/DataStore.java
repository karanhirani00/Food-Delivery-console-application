package com.fooddeliveryapp.storage;

import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;

import com.fooddeliveryapp.model.user.User;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    public static List<User> users = new ArrayList<>();


    public static List<MenuItem> menuItems = new ArrayList<>();


    public static List<Order> orders = new ArrayList<>();


}
