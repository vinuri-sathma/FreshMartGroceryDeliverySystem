package com.freshmart.model;

import java.util.Locale;

public class Customer extends User {

    private final String nic;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    public Customer(String userId, String fullName,
                    String passwordHash, String nic,
                    String contactNumber, String deliveryAddress,
                    String email) {

        super(userId, fullName, passwordHash);

        if (nic == null ||
                !nic.trim().toUpperCase(Locale.ROOT)
                        .matches("([0-9]{9}[VX]|[0-9]{12})")) {
            throw new IllegalArgumentException("Invalid NIC number.");
        }

        this.nic = nic.trim().toUpperCase(Locale.ROOT);

        setContactNumber(contactNumber);
        setDeliveryAddress(deliveryAddress);
        setEmail(email);
    }

    public String getNic() {
        return nic;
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

    public void setContactNumber(String contactNumber) {

        if (contactNumber == null) {
            throw new IllegalArgumentException(
                    "Contact number is required.");
        }

        String number = contactNumber.replaceAll("\\s+", "");

        if (!number.matches("(0[0-9]{9}|\\+94[0-9]{9})")) {
            throw new IllegalArgumentException(
                    "Invalid contact number.");
        }

        if (number.startsWith("+94")) {
            number = "0" + number.substring(3);
        }

        this.contactNumber = number;
    }

    public void setDeliveryAddress(String deliveryAddress) {

        if (deliveryAddress == null ||
                deliveryAddress.isBlank() ||
                deliveryAddress.trim().length() > 250) {

            throw new IllegalArgumentException(
                    "Invalid delivery address.");
        }

        this.deliveryAddress = deliveryAddress.trim();
    }

    public void setEmail(String email) {

        if (email == null ||
                email.trim().length() > 254 ||
                !email.trim().matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Invalid email address.");
        }

        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
