package com.freshmart.model;

public final class PasswordValidator {

    private PasswordValidator() {
    }

    // Validate password strength.
    public static void validate(String password) {

        if (password == null ||
                password.length() < 8 ||
                password.length() > 128) {

            throw new IllegalArgumentException(
                    "Password must contain 8 to 128 characters.");
        }

        if (!password.matches("(?s).*[A-Z].*")) {
            throw new IllegalArgumentException(
                    "Password must contain an uppercase letter.");
        }

        if (!password.matches("(?s).*[a-z].*")) {
            throw new IllegalArgumentException(
                    "Password must contain a lowercase letter.");
        }

        if (!password.matches("(?s).*[0-9].*")) {
            throw new IllegalArgumentException(
                    "Password must contain a number.");
        }

        if (!password.matches("(?s).*[^a-zA-Z0-9\\s].*")) {
            throw new IllegalArgumentException(
                    "Password must contain a special character.");
        }
    }

    public static void validateConfirmation(
            String password, String confirmation) {

        validate(password);

        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }
    }
}
