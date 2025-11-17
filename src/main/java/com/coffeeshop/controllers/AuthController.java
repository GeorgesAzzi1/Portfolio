package com.coffeeshop.controllers;

import com.coffeeshop.models.User;
import com.coffeeshop.utils.AppContext;

import java.util.Optional;

public class AuthController {
    private final AppContext context;

    public AuthController(AppContext context) {
        this.context = context;
    }

    public Optional<User> login(String username, String password) {
        return context.getUsers().stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(username))
                .filter(user -> user.getPassword().equals(password))
                .findFirst();
    }

    public void logout() {
        context.setCurrentUser(null);
    }
}
