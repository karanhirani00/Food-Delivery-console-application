package com.fooddeliveryapp.service;

import com.fooddeliveryapp.enums.Role;
import com.fooddeliveryapp.exceptions.InvalidCredentialsException;
import com.fooddeliveryapp.exceptions.UserAlreadyExistsException;
import com.fooddeliveryapp.model.user.Admin;
import com.fooddeliveryapp.model.user.Customer;
import com.fooddeliveryapp.model.user.DeliveryAgent;
import com.fooddeliveryapp.model.user.User;
import com.fooddeliveryapp.repository.UserRepository;
import com.fooddeliveryapp.validation.UserValidator;

import java.sql.SQLException;

public class AuthService {

    private User currentUser;
    private final UserRepository userRepository = new UserRepository();

    public AuthService() {
        try {

            if (userRepository.findByEmail("admin@gmail.com") == null) {
                userRepository.save(new Admin("Admin", "admin@gmail.com", "9999999999", "admin123", Role.ADMIN));
            }
        } catch (SQLException e) {
            System.out.println("DB Error while setting up admin: " + e.getMessage());
        }
    }

    public Customer registerCustomer(String name, String email, String phone, String password) {
        Customer customer = new Customer(name, email, phone, password, Role.CUSTOMER);
        UserValidator.validate(customer);
        checkUserExists(email);
        try {
            userRepository.save(customer);
        } catch (SQLException e) {
            throw new RuntimeException("Could not register customer: " + e.getMessage(), e);
        }
        return customer;
    }

    public DeliveryAgent registerDeliveryAgent(DeliveryAgent agent) {
        UserValidator.validate(agent);
        checkUserExists(agent.getEmail());
        try {
            userRepository.save(agent);
        } catch (SQLException e) {
            throw new RuntimeException("Could not register delivery agent: " + e.getMessage(), e);
        }
        return agent;
    }

    private void checkUserExists(String email) {
        try {
            if (userRepository.findByEmail(email) != null) {
                throw new UserAlreadyExistsException("User already exists with this email.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB Error: " + e.getMessage());
        }
    }

    public User login(String email, String password) {
        UserValidator.validateEmail(email);

        if (password == null || password.isBlank()) {
            throw new InvalidCredentialsException("Password cannot be empty.");
        }

        try {
            User user = userRepository.findByEmail(email);
            if (user != null && user.getPassword().equals(password)) {
                currentUser = user;
                return user;
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB Error: " + e.getMessage(), e);
        }

        throw new InvalidCredentialsException("Invalid email or password.");
    }

    public void logout() {
        currentUser = null;
    }

}
