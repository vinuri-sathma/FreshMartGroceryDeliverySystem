package com.freshmart.view;

import com.freshmart.controller.InvoiceController;

public class AdminInvoicePanel extends CustomerInvoicePanel {

    public AdminInvoicePanel(
            InvoiceController invoiceController) {

        super(invoiceController, true);
    }
}
