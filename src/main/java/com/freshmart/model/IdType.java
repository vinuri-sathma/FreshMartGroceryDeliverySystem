package com.freshmart.model;

public enum IdType {

    ADMIN("ADM"),
    CUSTOMER("CUS"),
    PRODUCT("PRD"),
    ORDER("ORD"),
    INVOICE("INV");

    private final String prefix;

    IdType(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}
