package com.fooddeliveryapp.service;

import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.exceptions.InvalidCredentialsException;
import com.fooddeliveryapp.exceptions.UserAlreadyExistsException;
import com.fooddeliveryapp.model.user.Admin;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.storage.DataStore;
import com.fooddeliveryapp.validation.UserValidator;

public class AuthService {

    private User currentUser;

    public AuthService() {
        if (DataStore.users.isEmpty()) {
            DataStore.users.add(new Admin("Admin", "admin@gmail.com", "9999999999", "admin123", Role.ADMIN));
        }
    }

    public Customer registerCustomer(String name, String email, String phone, String password) {
        Customer customer = new Customer(name, email, phone, password, Role.CUSTOMER);
        UserValidator.validate(customer);
        checkUserExists(email,phone);
        DataStore.users.add(customer);
        return customer;
    }

    public DeliveryAgent registerDeliveryAgent( DeliveryAgent agent ) {

        UserValidator.validate(agent);
        checkUserExists(agent.getEmail() , agent.getPhone());
        DataStore.users.add(agent);
        return agent;
    }

    private void checkUserExists(String email , String phone) {
        for (User user : DataStore.users) {
            if (user.getEmail().equalsIgnoreCase(email)  || user.getPhone().equalsIgnoreCase(phone)) {
                throw new UserAlreadyExistsException("User already exists with this email.");
            }
        }
    }

    public User login(String email, String password) {
        UserValidator.validateEmail(email);

        if (password == null || password.isBlank()) {
            throw new InvalidCredentialsException("Password cannot be empty.");
        }

        for (User user : DataStore.users) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPassword().equals(password)) {
                currentUser = user;
                return user;
            }
        }

        throw new InvalidCredentialsException("Invalid email or password.");
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}