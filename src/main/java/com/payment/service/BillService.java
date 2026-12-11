package com.payment.service;


import com.payment.model.Bill;
import com.payment.model.BillPaymentException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class BillService {

    private final Map<Long, com.payment.model.Bill> bills = new LinkedHashMap<>();
    private long nextId = 1;

    public Bill create(String type, BigDecimal amount, LocalDate dueDate, String provider) {
        Bill bill = new Bill(nextId, type, amount, dueDate, provider);
        bills.put(bill.getId(), bill);
        nextId++;
        return bill;
    }

    public Bill get(long id) {
        Bill bill = bills.get(id);
        if (bill == null) {
            throw new BillPaymentException("Not found a bill with such id");
        }
        return bill;
    }

    public boolean exists(long id) {
        return bills.containsKey(id);
    }

    public Bill update(long id, String type, BigDecimal amount, LocalDate dueDate, String provider) {
        Bill bill = get(id);
        bill.update(type, amount, dueDate, provider);
        return bill;
    }

    public void delete(long id) {
        get(id);
        bills.remove(id);
    }

    public List<Bill> getAll() {
        return new ArrayList<>(bills.values());
    }

    public List<Bill> searchByProvider(String provider) {
        String query = provider.trim().toUpperCase(Locale.ROOT);
        return bills.values().stream()
                .filter(bill -> bill.getProvider().toUpperCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Bill> getUnpaidByDueDate() {
        return bills.values().stream()
                .filter(bill -> !bill.isPaid())
                .sorted(Comparator.comparing(Bill::getDueDate))
                .toList();
    }
}
