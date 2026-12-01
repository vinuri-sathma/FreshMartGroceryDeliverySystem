package com.freshmart.model;

public class CustomerDetails {

    private final String customerId;
    private final String nic;
    private final String fullName;
    private final String contactNumber;
    private final String deliveryAddress;
    private final String email;

    public CustomerDetails(String customerId, String nic,
                           String fullName, String contactNumber,
                           String deliveryAddress, String email) {

        this.customerId = customerId;
        this.nic = nic;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.email = email;
    }

    // Keep the original customer details for the order.
    public CustomerDetails(Customer customer) {
        this(
                customer.getUserId(),
                customer.getNic(),
                customer.getFullName(),
                customer.getContactNumber(),
                customer.getDeliveryAddress(),
                customer.getEmail()
        );
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getEmail() {
        return email;
    }
}
