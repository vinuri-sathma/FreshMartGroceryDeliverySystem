package com.freshmart.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void testPasswordHashing() {

        String password = "FreshMart@123";

        String hash =
                PasswordHasher.hashPassword(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);
    }

    @Test
    void testCorrectPassword() {

        String password = "FreshMart@123";

        String hash =
                PasswordHasher.hashPassword(password);

        assertTrue(PasswordHasher.verifyPassword(
                password, hash));
    }

    @Test
    void testIncorrectPassword() {

        String hash = PasswordHasher.hashPassword(
                "FreshMart@123");

        assertFalse(PasswordHasher.verifyPassword(
                "WrongPassword", hash));
    }

    @Test
    void testRandomSalt() {

        String password = "FreshMart@123";

        String firstHash =
                PasswordHasher.hashPassword(password);

        String secondHash =
                PasswordHasher.hashPassword(password);

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void testEmptyPassword() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordHasher.hashPassword(""));
    }

    @Test
    void testInvalidStoredHash() {

        assertFalse(PasswordHasher.verifyPassword(
                "FreshMart@123", "invalid-hash"));
    }
}
