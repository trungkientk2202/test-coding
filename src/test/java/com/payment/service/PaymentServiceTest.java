package com.payment.service;

import com.payment.model.Account;
import com.payment.model.Bill;
import com.payment.model.BillPaymentException;
import com.payment.model.Payment;
import com.payment.model.PaymentState;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    private static final LocalDate OCT_25 = LocalDate.of(2020, 10, 25);
    private static final LocalDate OCT_28 = LocalDate.of(2020, 10, 28);
    private final Account account = new Account();
    private LocalDate today = OCT_25;

    private final BillService billService = new BillService();
    private final PaymentService service = new PaymentService(account, billService, () -> today);

    private final Bill electric = createBill("ELECTRIC", "200000", OCT_25, "EVN HCMC");
    private final Bill water = createBill("WATER", "175000", LocalDate.of(2020, 10, 30), "SAVACO HCMC");
    private final Bill internet = createBill("INTERNET", "800000", LocalDate.of(2020, 11, 30), "VNPT");

    private Bill createBill(String type, String amount, LocalDate dueDate, String provider) {
        return billService.create(type, new BigDecimal(amount), dueDate, provider);
    }
    private void cashIn(String amount) {
        account.cashIn(new BigDecimal(amount));
    }

    @Test
    void paysBillFromBalance() {
        cashIn("1000000");

        List<Payment> payments = service.pay(List.of(1L));

        assertTrue(electric.isPaid());
        assertEquals(new BigDecimal("800000"), account.getBalance());
        Payment payment = payments.get(0);
        assertEquals(1, payment.getBillId());
        assertEquals(new BigDecimal("200000"), payment.getAmount());
        assertEquals(OCT_25, payment.getPaymentDate());
        assertEquals(PaymentState.PROCESSED, payment.getState());
    }
    @Test
    void waitsUntilTheScheduledDate() {
        cashIn("1000000");
        service.schedule(2, OCT_28);

        assertEquals(List.of(), service.processScheduledPayments());
        assertFalse(water.isPaid());
    }

    @Test
    void payWithoutEnoughFundsRecordsPendingPaymentsAtDueDate() {
        cashIn("100000");

        assertThrows(BillPaymentException.class, () -> service.pay(List.of(3L, 2L)));

        assertFalse(water.isPaid());
        assertFalse(internet.isPaid());
        assertEquals(new BigDecimal("100000"), account.getBalance());
        List<Payment> payments = service.getPayments();
        assertEquals(2, payments.size());
        assertPayment(payments.get(0), 2, LocalDate.of(2020, 10, 30), PaymentState.PENDING);
        assertPayment(payments.get(1), 3, LocalDate.of(2020, 11, 30), PaymentState.PENDING);
    }

    @Test
    void payingLaterTurnsPendingIntoProcessed() {
        cashIn("100000");
        assertThrows(BillPaymentException.class, () -> service.pay(List.of(2L)));
        cashIn("100000");

        service.pay(List.of(2L));

        List<Payment> payments = service.getPayments();
        assertEquals(1, payments.size());
        assertPayment(payments.get(0), 2, OCT_25, PaymentState.PROCESSED);
        assertEquals(new BigDecimal("25000"), account.getBalance());
    }

    @Test
    void scheduledPaymentRunsOnItsDate() {
        cashIn("1000000");
        service.schedule(2, OCT_28);
        assertEquals(List.of(), service.getPayments());

        today = OCT_28;
        List<Payment> made = service.processScheduledPayments();

        assertTrue(water.isPaid());
        assertEquals(1, made.size());
        assertPayment(made.get(0), 2, OCT_28, PaymentState.PROCESSED);
        assertEquals(1, service.getPayments().size());
        assertEquals(new BigDecimal("825000"), account.getBalance());
    }

    private static void assertPayment(Payment payment, long billId, LocalDate date, PaymentState state) {
        assertEquals(billId, payment.getBillId());
        assertEquals(date, payment.getPaymentDate());
        assertEquals(state, payment.getState());
    }
}