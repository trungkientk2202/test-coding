package com.payment.model;

import java.math.BigDecimal;

public class Account {
    private long id;
    private BigDecimal balance = BigDecimal.ZERO;

    public Account() {
    }

    public Account(long id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void cashIn(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new BillPaymentException("Amount must be greater than 0.");
        }
        balance = balance.add(amount);
    }

    public boolean canPay(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }
    public void withdraw(BigDecimal amount) {
        if (!canPay(amount)) {
            throw new BillPaymentException("Not enough funds to proceed with payment.");
        }
        balance = balance.subtract(amount);
    }
}
