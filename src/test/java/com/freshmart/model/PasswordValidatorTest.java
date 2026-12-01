package com.freshmart.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {

    @Test
    void shouldAcceptValidPassword() {

        assertDoesNotThrow(
                () -> PasswordValidator.validate(
                        "TestPass123!")
        );
    }

    @Test
    void shouldRejectShortPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate("Ab1!")
        );
    }

    @Test
    void shouldRejectPasswordWithoutUppercase() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate(
                        "testpass123!")
        );
    }

    @Test
    void shouldRejectPasswordWithoutLowercase() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate(
                        "TESTPASS123!")
        );
    }

    @Test
    void shouldRejectPasswordWithoutNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate(
                        "TestPassword!")
        );
    }

    @Test
    void shouldRejectPasswordWithoutSpecialCharacter() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate(
                        "TestPass123")
        );
    }

    @Test
    void shouldRejectNullPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validate(null)
        );
    }

    @Test
    void shouldAcceptMatchingConfirmation() {

        assertDoesNotThrow(
                () -> PasswordValidator.validateConfirmation(
                        "TestPass123!",
                        "TestPass123!")
        );
    }

    @Test
    void shouldRejectMismatchedConfirmation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordValidator.validateConfirmation(
                        "TestPass123!",
                        "WrongPass123!")
        );
    }
}
