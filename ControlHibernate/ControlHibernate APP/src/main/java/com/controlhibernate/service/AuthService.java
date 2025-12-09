package com.controlhibernate.service;

/**
 * Auth service to validate admin access using UserService.
 */
public class AuthService {
    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public boolean isAdmin(String username, String password) {
        return userService.isValid(username, password) && userService.isAdmin(username);
    }
}
