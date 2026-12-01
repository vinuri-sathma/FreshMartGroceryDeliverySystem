package com.freshmart.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BillingCalculatorTest {

    private final BillingCalculator calculator =
            new BillingCalculator();

    private OrderItem createItem(String id,
                                 ProductCategory category,
                                 String price,
                                 int quantity) {

        return new OrderItem(
                id,
                "Test Product",
                category,
                new BigDecimal(price),
                quantity
        );
    }

    @Test
    void testOrderWithoutDiscount() {
        List<OrderItem> items = List.of(
                createItem("PRD-0001",
                        ProductCategory.VEGETABLES,
                        "500", 4)
        );

        BillSummary bill = calculator.calculate(items);

        assertEquals(new BigDecimal("2000.00"),
                bill.getProductTotal());

        assertEquals(new BigDecimal("0.00"),
                bill.getDiscount());

        assertEquals(new BigDecimal("300.00"),
                bill.getDeliveryFee());

        assertEquals(new BigDecimal("100.00"),
                bill.getTax());

        assertEquals(new BigDecimal("2400.00"),
                bill.getFinalAmount());
    }

    @Test
    void testDiscountThreshold() {
        List<OrderItem> items = List.of(
                createItem("PRD-0001",
                        ProductCategory.VEGETABLES,
                        "1000", 10)
        );

        BillSummary bill = calculator.calculate(items);

        assertEquals(new BigDecimal("0.00"),
                bill.getDiscount());
    }

    @Test
    void testOrderWithDiscount() {
        List<OrderItem> items = List.of(
                createItem("PRD-0001",
                        ProductCategory.VEGETABLES,
                        "1000", 12)
        );

        BillSummary bill = calculator.calculate(items);

        assertEquals(new BigDecimal("600.00"),
                bill.getDiscount());

        assertEquals(new BigDecimal("570.00"),
                bill.getTax());

        assertEquals(new BigDecimal("12270.00"),
                bill.getFinalAmount());
    }

    @Test
    void testMultipleCategories() {
        List<OrderItem> items = List.of(
                createItem("PRD-0001",
                        ProductCategory.VEGETABLES,
                        "1000", 3),

                createItem("PRD-0002",
                        ProductCategory.FRUITS,
                        "1000", 4),

                createItem("PRD-0003",
                        ProductCategory.DAIRY,
                        "1000", 5),

                createItem("PRD-0004",
                        ProductCategory.HOUSEHOLD_ESSENTIALS,
                        "1000", 6)
        );

        BillSummary bill = calculator.calculate(items);

        assertEquals(new BigDecimal("18000.00"),
                bill.getProductTotal());

        assertEquals(new BigDecimal("1350.00"),
                bill.getDiscount());

        assertEquals(new BigDecimal("1550.00"),
                bill.getDeliveryFee());

        assertEquals(new BigDecimal("1240.50"),
                bill.getTax());

        assertEquals(new BigDecimal("19440.50"),
                bill.getFinalAmount());
    }

    @Test
    void testBelowMinimumOrderValue() {
        List<OrderItem> items = List.of(
                createItem("PRD-0001",
                        ProductCategory.VEGETABLES,
                        "500", 3)
        );

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(items));
    }

    @Test
    void testEmptyOrder() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(List.of()));
    }
}
