package com.freshmart.controller;

import com.freshmart.model.Customer;
import com.freshmart.model.Invoice;
import com.freshmart.model.InvoiceModel;
import com.freshmart.model.User;

import java.sql.SQLException;
import java.util.List;

public class InvoiceController {

    private final AuthenticationController
            authenticationController;

    private final InvoiceModel invoiceModel;

    public InvoiceController(
            AuthenticationController authenticationController) {

        if (authenticationController == null) {

            throw new IllegalArgumentException(
                    "Authentication controller is required.");
        }

        this.authenticationController =
                authenticationController;

        this.invoiceModel = new InvoiceModel();
    }

    public Invoice getInvoiceDetails(String invoiceId)
            throws SQLException {

        requireLogin();

        if (invoiceId == null || invoiceId.isBlank()) {

            throw new IllegalArgumentException(
                    "Invoice ID is required.");
        }

        Invoice invoice = invoiceModel.findById(invoiceId);

        return validateInvoiceAccess(invoice);
    }

    public Invoice getInvoiceByOrderId(String orderId)
            throws SQLException {

        requireLogin();

        if (orderId == null || orderId.isBlank()) {

            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        Invoice invoice =
                invoiceModel.findByOrderId(orderId);

        return validateInvoiceAccess(invoice);
    }

    public List<Invoice> getCustomerInvoices()
            throws SQLException {

        Customer customer = requireCustomer();

        return invoiceModel.getInvoicesByCustomer(
                customer.getUserId());
    }

    public List<Invoice> getAllInvoices()
            throws SQLException {

        requireAdmin();

        return invoiceModel.getAllInvoices();
    }

    // Customers can only access their own invoices.
    private Invoice validateInvoiceAccess(Invoice invoice) {

        if (invoice == null) {

            throw new IllegalArgumentException(
                    "Invoice was not found.");
        }

        if (authenticationController.isAdmin()) {
            return invoice;
        }

        Customer customer = requireCustomer();

        if (!invoice.getCustomerDetails()
                .getCustomerId()
                .equals(customer.getUserId())) {

            throw new IllegalArgumentException(
                    "Invoice was not found.");
        }

        return invoice;
    }

    private void requireLogin() {

        if (!authenticationController.isLoggedIn()) {

            throw new IllegalStateException(
                    "Please log in to continue.");
        }
    }

    private Customer requireCustomer() {

        User currentUser =
                authenticationController.getCurrentUser();

        if (!(currentUser instanceof Customer customer)) {

            throw new IllegalStateException(
                    "Please log in as a customer.");
        }

        return customer;
    }

    private void requireAdmin() {

        if (!authenticationController.isAdmin()) {

            throw new IllegalStateException(
                    "Administrator access is required.");
        }
    }
}