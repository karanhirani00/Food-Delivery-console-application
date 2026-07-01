package com.fooddeliveryapp.service.impl;

import com.fooddeliveryapp.enums.Category;
import com.fooddeliveryapp.enums.PaymentMethod;
import com.fooddeliveryapp.enums.PaymentStatus;
import com.fooddeliveryapp.model.cart.Cart;
import com.fooddeliveryapp.model.cart.CartItem;
import com.fooddeliveryapp.model.menu.MenuItem;
import com.fooddeliveryapp.model.order.Order;
import com.fooddeliveryapp.model.order.OrderItem;
import com.fooddeliveryapp.model.payment.IPaymentStrategy;
import com.fooddeliveryapp.model.payment.PaymentFactory;
import com.fooddeliveryapp.model.payment.PaymentResult;
import com.fooddeliveryapp.model.user.Address;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.service.ICustomerService;
import com.fooddeliveryapp.storage.DataStore;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CustomerServiceImpl implements ICustomerService {

    public CustomerServiceImpl() {
    }



    @Override
    public List<MenuItem> getAvailableMenuItems() {

        List<MenuItem> availableItems = new ArrayList<>();

        for (MenuItem item : DataStore.menuItems) {
            if (item.isAvailable()) {
                availableItems.add(item);

            }

        }

        return availableItems;

    }

    @Override
    public List<Category> getMenuCategories() {

        return Arrays.asList(Category.values());
    }



    @Override
    public void addToCart(Customer customer, MenuItem menuItem, int quantity) {

        Cart cart = customer.getCart();

        for (CartItem item : cart.getItems()) {
            if (item.getMenuItem().getId() == menuItem.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                updateCartTotal(cart);

                return;
            }
        }

        cart.addItem(new CartItem(menuItem, quantity));
        updateCartTotal(cart);
    }

    @Override
    public void removeFromCart(Customer customer, MenuItem menuItem) {

        Cart cart = customer.getCart();
        cart.getItems().removeIf(item -> item.getMenuItem().getId() == menuItem.getId());
        updateCartTotal(cart);
    }

    @Override
    public void updateCartQuantity(Customer customer, MenuItem menuItem, int quantity) {

        Cart cart = customer.getCart();

        for (CartItem item : cart.getItems()) {
            if (item.getMenuItem().getId() == menuItem.getId()) {
                item.setQuantity(quantity);

                break;
            }
        }
        updateCartTotal(cart);
    }
    @Override
    public List<CartItem> viewCart(Customer customer) {
        return customer.getCart().getItems();

    }

    private void updateCartTotal(Cart cart) {

        double total = 0;

        for (CartItem item : cart.getItems()) {
            total += item.getSubTotal();

        }
        cart.setTotalAmount(total);

    }


    @Override
    public void addAddress(Customer customer, String addressName) {

        Address address = new Address(addressName, customer.getId());
        customer.getAddresses().add(address);

    }


    @Override
    public List<Address> getAddresses(Customer customer) {

        return customer.getAddresses();

    }




    @Override
    public Order placeOrder(Customer customer, Address address, PaymentMethod paymentMethod) {
        Cart cart = customer.getCart();
        if (cart.getItems().isEmpty()) {
            System.out.println("Cart is Empty.");
            return null;
        }
        Order order = new Order();
        order.setCustomer(customer);
        order.setAddress(address);
        order.setPaymentMethod(paymentMethod);
        double total = 0;
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem(cartItem.getMenuItem(),
                    cartItem.getQuantity(),
                    cartItem.getMenuItem().getPrice());
            order.addItem(orderItem);
            total += orderItem.getSubTotal();
        }
        order.setTotalAmount(total);

        IPaymentStrategy strategy = PaymentFactory.getStrategy(paymentMethod);
        PaymentResult result = strategy.pay(total);

        if (result.isSuccess()) {
            order.setPaymentStatus(PaymentStatus.SUCCESS);
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
            System.out.println("Payment Failed: " + result.getMessage());
            return null;
        }

        System.out.println(result.getMessage());

        DataStore.orders.add(order);
        customer.getOrders().add(order);
        cart.getItems().clear();
        cart.setTotalAmount(0);

        return order;
    }

    @Override
    public List<Order> viewOrderHistory(Customer customer) {
        return customer.getOrders();

    }






}