package com.freshmart.model;

public enum DeliveryTimeSlot {

    MORNING("08:00 AM - 11:00 AM"),
    MIDDAY("11:00 AM - 02:00 PM"),
    AFTERNOON("02:00 PM - 05:00 PM"),
    EVENING("05:00 PM - 08:00 PM");

    private final String displayName;

    DeliveryTimeSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}