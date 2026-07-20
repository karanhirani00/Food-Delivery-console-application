package com.fooddeliveryapp.controller;

import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.enums.PaymentMethod;
import com.fooddeliveryapp.model.cart.CartItem;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.service.ICustomerService;

import java.util.List;

public class CustomerController {

    private final ICustomerService customerService;

    public CustomerController(ICustomerService customerService) {
        this.customerService = customerService;
    }



    public List<MenuItem> getAvailableMenuItems() {

        return customerService.getAvailableMenuItems();

    }

    public List<Category> getMenuCategories() {

        return customerService.getMenuCategories();

    }


    public void addToCart(Customer customer,
                          MenuItem menuItem,
                          int quantity) {

        customerService.addToCart(
                customer,
                menuItem,
                quantity
        );

    }

    public void removeFromCart(Customer customer,
                               MenuItem menuItem) {

        customerService.removeFromCart(
                customer,
                menuItem
        );

    }

    public void updateCartQuantity(Customer customer,
                                   MenuItem menuItem,
                                   int quantity) {

        customerService.updateCartQuantity(
                customer,
                menuItem,
                quantity
        );

    }

    public List<CartItem> viewCart(Customer customer) {

        return customerService.viewCart(customer);

    }



    public void addAddress(Customer customer,
                           String address) {

        customerService.addAddress(
                customer,
                address
        );

    }

    public List<Address> getAddresses(Customer customer) {

        return customerService.getAddresses(customer);

    }


    public Order placeOrder(Customer customer,
                            Address address,
                            PaymentMethod paymentMethod) {

        return customerService.placeOrder(
                customer,
                address,
                paymentMethod
        );

    }

    public List<Order> viewOrderHistory(Customer customer) {

        return customerService.viewOrderHistory(customer);

    }

}
