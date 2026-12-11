package com.payment.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

public class Bill {
    private long id;
    private String type;
    private BigDecimal amount;
    private LocalDate dueDate;
    private BillState billState = BillState.NOT_PAID;
    private String provider;

    public Bill() {
    }

    public Bill(long id, String type, BigDecimal amount, LocalDate dueDate, String provider) {
        this.id = id;
        update(type, amount, dueDate, provider);
    }

    public void update(String type, BigDecimal amount, LocalDate dueDate, String provider) {
        requireNotPaid();
        if (amount.signum() <= 0) {
            throw new BillPaymentException("Amount must be greater than 0.");
        }
        this.type = type.toUpperCase(Locale.ROOT);
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider.trim();
    }

    public void markPaid() {
        requireNotPaid();
        billState = BillState.PAID;
    }

    public void requireNotPaid() {
        if (isPaid()) {
            throw new BillPaymentException("Bill with id " + id + " has already been paid.");
        }
    }

    public boolean isPaid() {
        return billState == BillState.PAID;
    }


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BillState getState() {
        return billState;
    }

    public void setState(BillState billState) {
        this.billState = billState;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}
