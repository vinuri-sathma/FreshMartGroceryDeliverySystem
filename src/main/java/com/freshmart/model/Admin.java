package com.freshmart.model;

public class Admin extends User {

    private final String username;

    public Admin(String userId, String fullName,
                 String passwordHash, String username) {

        super(userId, fullName, passwordHash);

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username is required.");
        }

        this.username = username.trim();
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}