package com.payment.service;


import com.payment.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class PaymentService {

    private final Account account;
    private final BillService billService;
    private final Supplier<LocalDate> today;
    private final List<Payment> payments = new ArrayList<>();
    private final Map<Long, LocalDate> schedules = new LinkedHashMap<>();
    private int nextId = 1;

    public PaymentService(Account account, BillService billService, Supplier<LocalDate> today) {
        this.account = account;
        this.billService = billService;
        this.today = today;
    }

    public List<Payment> pay(List<Long> billIds) {
        List<Bill> bills = billIds.stream().distinct().map(billService::get)
                .sorted(Comparator.comparing(Bill::getDueDate)).toList();
        bills.forEach(Bill::requireNotPaid);
        BigDecimal total = bills.stream().map(Bill::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!account.canPay(total)) {
            bills.forEach(this::addPendingIfMissing);
            throw new BillPaymentException("Not enough funds to proceed with payment.");
        }

        List<Payment> made = new ArrayList<>();
        for (Bill bill : bills) {
            made.add(payBill(bill, today.get()));
        }
        return made;
    }

    public void schedule(long billId, LocalDate date) {
        billService.get(billId).requireNotPaid();
        if (date.isBefore(today.get())) {
            throw new BillPaymentException("Cannot schedule a payment in the past.");
        }
        schedules.put(billId, date);
    }
    public List<Payment> processScheduledPayments() {
        schedules.keySet().removeIf(billId -> !isUnpaidBill(billId));
        payments.removeIf(payment -> payment.isPending() && !billService.exists(payment.getBillId()));

        LocalDate now = today.get();
        List<Bill> due = schedules.entrySet().stream()
                .filter(schedule -> !schedule.getValue().isAfter(now))
                .map(schedule -> billService.get(schedule.getKey()))
                .sorted(Comparator.comparing(Bill::getDueDate))
                .toList();

        List<Payment> made = new ArrayList<>();
        for (Bill bill : due) {
            if (account.canPay(bill.getAmount())) {
                made.add(payBill(bill, now));
                schedules.remove(bill.getId());
            }
        }
        return made;
    }

    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    private boolean isUnpaidBill(long billId) {
        return billService.exists(billId) && !billService.get(billId).isPaid();
    }

    private Payment payBill(Bill bill, LocalDate date) {
        account.withdraw(bill.getAmount());
        bill.markPaid();
        Payment pending = findPending(bill.getId());
        if (pending != null) {
            pending.markProcessed(bill.getAmount(), date);
            return pending;
        }
        return addPayment(bill, date, PaymentState.PROCESSED);
    }

    private void addPendingIfMissing(Bill bill) {
        if (findPending(bill.getId()) == null) {
            addPayment(bill, bill.getDueDate(), PaymentState.PENDING);
        }
    }

    private Payment findPending(long billId) {
        return payments.stream()
                .filter(payment -> payment.isPending() && payment.getBillId() == billId)
                .findFirst()
                .orElse(null);
    }

    private Payment addPayment(Bill bill, LocalDate date, PaymentState state) {
        Payment payment = new Payment(nextId++, bill.getId(), bill.getAmount(), date, state);
        payments.add(payment);
        return payment;
    }
}
