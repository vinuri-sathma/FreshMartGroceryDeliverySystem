package com.freshmart.model;

import java.math.BigDecimal;

public class BillSummary {

    private final BigDecimal productTotal;
    private final BigDecimal discount;
    private final BigDecimal deliveryFee;
    private final BigDecimal tax;
    private final BigDecimal finalAmount;

    public BillSummary(BigDecimal productTotal,
                       BigDecimal discount,
                       BigDecimal deliveryFee,
                       BigDecimal tax,
                       BigDecimal finalAmount) {

        this.productTotal = productTotal;
        this.discount = discount;
        this.deliveryFee = deliveryFee;
        this.tax = tax;
        this.finalAmount = finalAmount;
    }

    public BigDecimal getProductTotal() {
        return productTotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }
}
