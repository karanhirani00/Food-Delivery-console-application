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
import com.fooddeliveryapp.repository.CartRepository;
import com.fooddeliveryapp.repository.MenuItemRepository;
import com.fooddeliveryapp.repository.OrderRepository;
import com.fooddeliveryapp.repository.UserRepository;
import com.fooddeliveryapp.service.ICustomerService;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CustomerServiceImpl implements ICustomerService {

    private final MenuItemRepository menuItemRepository = new MenuItemRepository();
    private final CartRepository cartRepository = new CartRepository();
    private final OrderRepository orderRepository = new OrderRepository();
    private final UserRepository userRepository = new UserRepository();

    @Override
    public List<MenuItem> getAvailableMenuItems() {
        try {
            return menuItemRepository.findAvailable();
        } catch (SQLException e) {
            System.out.println("Could not fetch menu items: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<Category> getMenuCategories() {
        return Arrays.asList(Category.values());
    }

    @Override
    public void addToCart(Customer customer, MenuItem menuItem, int quantity) {
        try {
            cartRepository.addItem(customer.getId(), menuItem, quantity);
            customer.setCart(cartRepository.loadCart(customer));
        } catch (SQLException e) {
            System.out.println("Could not add item to cart: " + e.getMessage());
        }
    }

    @Override
    public void removeFromCart(Customer customer, MenuItem menuItem) {
        try {
            cartRepository.removeItem(customer.getId(), menuItem.getId());
            customer.setCart(cartRepository.loadCart(customer));
        } catch (SQLException e) {
            System.out.println("Could not remove item from cart: " + e.getMessage());
        }
    }

    @Override
    public void updateCartQuantity(Customer customer, MenuItem menuItem, int quantity) {
        try {
            cartRepository.updateItemQuantity(customer.getId(), menuItem.getId(), quantity);
            customer.setCart(cartRepository.loadCart(customer));
        } catch (SQLException e) {
            System.out.println("Could not update cart: " + e.getMessage());
        }
    }

    @Override
    public List<CartItem> viewCart(Customer customer) {
        return customer.getCart().getItems();
    }

    @Override
    public void addAddress(Customer customer, String addressName) {
        try {
            Address address = new Address(addressName, customer.getId());
            userRepository.saveAddress(address);
            customer.getAddresses().add(address);
        } catch (SQLException e) {
            System.out.println("Could not save address: " + e.getMessage());
        }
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
            OrderItem orderItem = new OrderItem(cartItem.getMenuItem(), cartItem.getQuantity(), cartItem.getMenuItem().getPrice());
            order.addItem(orderItem);
            total += orderItem.getSubTotal();
        }
        order.setTotalAmount(total);

        IPaymentStrategy strategy = PaymentFactory.getStrategy(paymentMethod);
        PaymentResult result = strategy.pay(total);
        System.out.println(result.getMessage());

        if (!result.isSuccess()) {
            order.setPaymentStatus(PaymentStatus.FAILED);
            return null;
        }
        order.setPaymentStatus(PaymentStatus.SUCCESS);

        try {
            orderRepository.save(order);
            customer.getOrders().add(order);
            cartRepository.clearCart(customer.getId());
            customer.setCart(cartRepository.loadCart(customer));
        } catch (SQLException e) {
            System.out.println("Could not place order: " + e.getMessage());
            return null;
        }

        return order;
    }

    @Override
    public List<Order> viewOrderHistory(Customer customer) {
        try {
            return orderRepository.findByCustomer(customer.getId());
        } catch (SQLException e) {
            System.out.println("Could not fetch order history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

}
