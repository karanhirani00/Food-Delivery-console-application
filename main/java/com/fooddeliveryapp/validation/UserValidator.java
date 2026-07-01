package com.fooddeliveryapp.validation;

import com.fooddeliveryapp.exceptions.InvalidArgumentException;

import com.fooddeliveryapp.model.user.User;

import java.util.regex.Pattern;

public class UserValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[6-9][0-9]{9}$");

    public static void validate(User user) {
        validateName(user.getName());
        validateEmail(user.getEmail());
        validatePhone(user.getPhone());
        validatePassword(user.getPassword());
    }

    public static void validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new InvalidArgumentException("Name cannot be empty.");
        }

        if (name.trim().length() < 3) {
            throw new InvalidArgumentException("Name must be at least 3 characters long.");
        }
    }

    public static void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new InvalidArgumentException("Email cannot be empty.");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidArgumentException("Invalid email format.");
        }
    }

    public static void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new InvalidArgumentException("Password cannot be empty.");
        }

        if (password.length() < 6) {
            throw new InvalidArgumentException("Password must be at least 6 characters.");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new InvalidArgumentException("Phone number cannot be empty.");
        }

        phone = phone.trim();

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidArgumentException("Invalid phone number. It must be 10 digits and start with 6-9."
            );
        }
    }
}