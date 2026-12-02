package com.freshmart.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {

    private Order order;
    private Invoice invoice;
    private LocalDateTime orderDate;

    @BeforeEach
    void setUp() {

        orderDate = LocalDateTime.of(
                2026, 12, 2, 10, 0);

        CustomerDetails customer = new CustomerDetails(
                "CUS-0001",
                "200012345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "customer@example.com"
        );

        OrderItem item = new OrderItem(
                "PRD-0001",
                "Carrots",
                ProductCategory.VEGETABLES,
                new BigDecimal("500.00"),
                4
        );

        BillSummary bill = new BillingCalculator()
                .calculate(List.of(item));

        order = new Order(
                "ORD-0001",
                customer,
                List.of(item),
                orderDate,
                orderDate.toLocalDate().plusDays(1),
                DeliveryTimeSlot.MORNING,
                bill,
                OrderStatus.PENDING
        );

        invoice = new Invoice(
                "INV-0001",
                order,
                orderDate
        );
    }

    @Test
    void shouldStoreInvoiceId() {

        assertEquals(
                "INV-0001",
                invoice.getInvoiceId());
    }

    @Test
    void shouldStoreOrderDetails() {

        assertSame(order, invoice.getOrder());
    }

    @Test
    void shouldStoreIssuedDate() {

        assertEquals(
                orderDate,
                invoice.getIssuedDate());
    }

    @Test
    void shouldReturnCustomerDetails() {

        CustomerDetails customer =
                invoice.getCustomerDetails();

        assertEquals("CUS-0001", customer.getCustomerId());
        assertEquals("200012345678", customer.getNic());
        assertEquals("Test Customer", customer.getFullName());
        assertEquals("0771234567", customer.getContactNumber());
        assertEquals("Colombo, Sri Lanka", customer.getDeliveryAddress());
        assertEquals("customer@example.com", customer.getEmail());
    }

    @Test
    void shouldReturnProductDetails() {

        assertEquals(1, invoice.getItems().size());

        OrderItem item = invoice.getItems().getFirst();

        assertEquals("PRD-0001", item.getProductId());
        assertEquals("Carrots", item.getProductName());
        assertEquals(ProductCategory.VEGETABLES, item.getCategory());
        assertEquals(new BigDecimal("500.00"), item.getUnitPrice());
        assertEquals(4, item.getQuantity());
    }

    @Test
    void shouldReturnProductTotal() {

        assertEquals(
                new BigDecimal("2000.00"),
                invoice.getProductTotal());
    }

    @Test
    void shouldReturnDiscount() {

        assertEquals(
                new BigDecimal("0.00"),
                invoice.getDiscount());
    }

    @Test
    void shouldReturnDeliveryFee() {

        assertEquals(
                new BigDecimal("300.00"),
                invoice.getDeliveryFee());
    }

    @Test
    void shouldReturnTax() {

        assertEquals(
                new BigDecimal("100.00"),
                invoice.getTax());
    }

    @Test
    void shouldReturnFinalAmount() {

        assertEquals(
                new BigDecimal("2400.00"),
                invoice.getFinalAmount());
    }

    @Test
    void shouldRejectNullInvoiceId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invoice(null, order, orderDate)
        );
    }

    @Test
    void shouldRejectBlankInvoiceId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invoice(" ", order, orderDate)
        );
    }

    @Test
    void shouldRejectMissingOrder() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invoice("INV-0002", null, orderDate)
        );
    }

    @Test
    void shouldRejectMissingIssuedDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invoice("INV-0002", order, null)
        );
    }

    @Test
    void shouldRejectDateBeforeOrderDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Invoice(
                        "INV-0002",
                        order,
                        orderDate.minusSeconds(1))
        );
    }

    @Test
    void shouldAcceptDateAfterOrderDate() {

        LocalDateTime issuedDate =
                orderDate.plusMinutes(1);

        Invoice laterInvoice = new Invoice(
                "INV-0002",
                order,
                issuedDate
        );

        assertEquals(
                issuedDate,
                laterInvoice.getIssuedDate());
    }
}