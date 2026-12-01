package com.freshmart.model;

public abstract class User {

    private final String userId;
    private String fullName;
    private String passwordHash;

    protected User(String userId, String fullName,
                   String passwordHash) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required.");
        }

        this.userId = userId;
        setFullName(fullName);
        setPasswordHash(passwordHash);
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setFullName(String fullName) {
        if (fullName == null ||
                fullName.trim().length() < 2 ||
                fullName.trim().length() > 100 ||
                !fullName.trim().matches("[\\p{L}\\p{M} .'-]+") ||
                !fullName.matches(".*\\p{L}.*")) {

            throw new IllegalArgumentException("Invalid full name.");
        }

        this.fullName = fullName.trim();
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash is required.");
        }

        this.passwordHash = passwordHash;
    }

    public abstract String getRole();
}