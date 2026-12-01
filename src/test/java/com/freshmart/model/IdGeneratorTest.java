package com.freshmart.model;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class IdGeneratorTest {

    @Test
    void testIdPrefix() {

        assertEquals("ADM", IdType.ADMIN.getPrefix());
        assertEquals("CUS", IdType.CUSTOMER.getPrefix());
        assertEquals("PRD", IdType.PRODUCT.getPrefix());
        assertEquals("ORD", IdType.ORDER.getPrefix());
        assertEquals("INV", IdType.INVOICE.getPrefix());
    }

    @Test
    void testCustomerIdFormat() throws SQLException {

        String id = IdGenerator.generateId(
                IdType.CUSTOMER);

        assertTrue(id.matches("CUS-[0-9]{4,}"));
    }

    @Test
    void testUniqueProductIds() throws SQLException {

        String firstId = IdGenerator.generateId(
                IdType.PRODUCT);

        String secondId = IdGenerator.generateId(
                IdType.PRODUCT);

        assertNotEquals(firstId, secondId);
    }

    @Test
    void testSequentialIds() throws SQLException {

        String firstId = IdGenerator.generateId(
                IdType.ORDER);

        String secondId = IdGenerator.generateId(
                IdType.ORDER);

        long firstNumber = Long.parseLong(
                firstId.substring(4));

        long secondNumber = Long.parseLong(
                secondId.substring(4));

        assertEquals(firstNumber + 1, secondNumber);
    }

    @Test
    void testInvalidIdType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> IdGenerator.generateId(null));
    }
}
