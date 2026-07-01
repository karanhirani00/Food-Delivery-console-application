package com.fooddeliveryapp.service;

import com.fooddeliveryapp.model.user.User;

public interface UserService {

    User login(String email, String password);

    void logout();

    User getCurrentUser();
}