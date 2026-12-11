package com.payment.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BillTest {

    private static final LocalDate DUE_DATE = LocalDate.of(2020, 10, 25);
    @Test
    void createNewBill(){
        Bill bill = new Bill(1, "electric", new BigDecimal("200000"), DUE_DATE, " EVN HCMC ");
        assertEquals(1, bill.getId());
        assertEquals("ELECTRIC", bill.getType());
        assertEquals(new BigDecimal("200000"), bill.getAmount());
        assertEquals(DUE_DATE, bill.getDueDate());
        assertEquals("EVN HCMC", bill.getProvider());
        assertEquals(BillState.NOT_PAID, bill.getState());
        assertFalse(bill.isPaid());
    }
    @Test
    void handleBill(){
        Bill bill = new Bill(1, "electric", new BigDecimal("200000"), DUE_DATE, " EVN HCMC ");
        bill.markPaid();
        assertTrue(bill.isPaid());
        assertEquals(BillState.PAID, bill.getState());
        BillPaymentException error = assertThrows(BillPaymentException.class, bill::markPaid);
        assertEquals("Bill with id 1 has already been paid.", error.getMessage());
    }
}