package com.freshmart.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class BillingCalculator {

    private static final BigDecimal DISCOUNT_THRESHOLD =
            new BigDecimal("10000.00");

    public BillSummary calculate(List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one product.");
        }

        Map<ProductCategory, BigDecimal> categoryTotals =
                new EnumMap<>(ProductCategory.class);

        BigDecimal productTotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalDeliveryFee = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;

        // Group product subtotals by category.
        for (OrderItem item : items) {

            BigDecimal subtotal = item.getSubtotal();

            productTotal = productTotal.add(subtotal);

            categoryTotals.merge(
                    item.getCategory(),
                    subtotal,
                    BigDecimal::add
            );
        }

        boolean discountEligible =
                productTotal.compareTo(DISCOUNT_THRESHOLD) > 0;

        // Calculate charges for each selected category.
        for (Map.Entry<ProductCategory, BigDecimal> entry
                : categoryTotals.entrySet()) {

            ProductCategory category = entry.getKey();
            BigDecimal categoryTotal = entry.getValue();

            if (categoryTotal.compareTo(
                    category.getMinimumOrderValue()) < 0) {

                throw new IllegalArgumentException(
                        "Minimum order value not met for "
                                + category.name()
                                + ". Required: LKR "
                                + category.getMinimumOrderValue());
            }

            BigDecimal categoryDiscount = BigDecimal.ZERO;

            if (discountEligible) {
                categoryDiscount = round(
                        categoryTotal.multiply(
                                category.getDiscountRate()));
            }

            BigDecimal taxableAmount =
                    categoryTotal.subtract(categoryDiscount);

            BigDecimal categoryTax = round(
                    taxableAmount.multiply(category.getTaxRate()));

            totalDiscount = totalDiscount.add(categoryDiscount);

            totalDeliveryFee = totalDeliveryFee.add(
                    category.getDeliveryFee());

            totalTax = totalTax.add(categoryTax);
        }

        BigDecimal finalAmount = productTotal
                .subtract(totalDiscount)
                .add(totalDeliveryFee)
                .add(totalTax);

        return new BillSummary(
                round(productTotal),
                round(totalDiscount),
                round(totalDeliveryFee),
                round(totalTax),
                round(finalAmount)
        );
    }

    private BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
