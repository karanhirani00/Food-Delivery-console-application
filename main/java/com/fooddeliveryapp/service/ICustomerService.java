package com.fooddeliveryapp.service;

import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.cart.CartItem;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.enums.PaymentMethod;

import java.util.List;

public interface ICustomerService {



    // Menu
    List<MenuItem> getAvailableMenuItems();

    List<Category> getMenuCategories();

    // Cart
    void addToCart(Customer customer,
                   MenuItem menuItem,
                   int quantity);

    void removeFromCart(Customer customer,
                        MenuItem menuItem);

    void updateCartQuantity(Customer customer,
                            MenuItem menuItem,
                            int quantity);

    List<CartItem> viewCart(Customer customer);

    // Address
    void addAddress(Customer customer,
                    String address);

    List<Address> getAddresses(Customer customer);

    // Order
    Order placeOrder(Customer customer,
                     Address address,
                     PaymentMethod paymentMethod);

    List<Order> viewOrderHistory(Customer customer);

}