package com.packageimport.backend.security;

public class AuthenticatedUser {

    private final String userId;
    private final String username;

    public AuthenticatedUser(String userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
