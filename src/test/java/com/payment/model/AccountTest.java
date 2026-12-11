package com.payment.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {
    private final Account account = new Account();

    @Test
    void cashInAddsToBalance(){
        account.cashIn(new BigDecimal("1000000"));
        assertEquals(new BigDecimal("1000000"), account.getBalance());
        account.cashIn(new BigDecimal("500"));
        assertEquals(new BigDecimal("1000500"), account.getBalance());
    }
    @Test
    void cashInWithZeroOrNegativeAmount() {
        assertThrows(BillPaymentException.class, () -> account.cashIn(BigDecimal.ZERO));
        assertThrows(BillPaymentException.class, () -> account.cashIn(new BigDecimal("-1")));
        assertEquals(BigDecimal.ZERO, account.getBalance());
    }
    @Test
    void withdrawAmount() {
        account.cashIn(new BigDecimal("1000000"));

        account.withdraw(new BigDecimal("200000"));

        assertEquals(new BigDecimal("800000"), account.getBalance());
    }

    @Test
    void canPayAmount() {
        account.cashIn(new BigDecimal("100"));
        BillPaymentException error =
                assertThrows(BillPaymentException.class, () -> account.withdraw(new BigDecimal("101")));

        assertEquals("Not enough funds to proceed with payment.", error.getMessage());
        assertEquals(new BigDecimal("100"), account.getBalance());

        assertTrue(account.canPay(new BigDecimal("100.00")));
        assertFalse(account.canPay(new BigDecimal("100.01")));
    }
}