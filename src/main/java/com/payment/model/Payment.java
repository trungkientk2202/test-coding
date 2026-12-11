package com.payment.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Payment {

    private final long id;
    private final long billId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private PaymentState state;

    public Payment(long id, long billId, BigDecimal amount, LocalDate paymentDate, PaymentState state) {
        this.id = id;
        this.billId = billId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.state = state;
    }

    public boolean isPending() {
        return state == PaymentState.PENDING;
    }

    /**
     * Records that the pending payment was made, for the amount the bill had on that day.
     */
    public void markProcessed(BigDecimal paidAmount, LocalDate date) {
        amount = paidAmount;
        paymentDate = date;
        state = PaymentState.PROCESSED;
    }

    public long getId() {
        return id;
    }

    public long getBillId() {
        return billId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public PaymentState getState() {
        return state;
    }
}
