package com.payment.service;

import com.payment.model.Bill;
import com.payment.model.BillPaymentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BillServiceTest {
    private final BillService service = new BillService();
    private final Bill electric = create("ELECTRIC", "200000", LocalDate.of(2020, 10, 25), "EVN HCMC");
    private final Bill water = create("WATER", "175000", LocalDate.of(2020, 10, 30), "SAVACO HCMC");
    private final Bill internet = create("INTERNET", "800000", LocalDate.of(2020, 11, 30), "VNPT");

    private Bill create(String type, String amount, LocalDate dueDate, String provider) {
        return service.create(type, new BigDecimal(amount), dueDate, provider);
    }
    @Test
    void getsBillById() {
        assertSame(water, service.get(2));
        assertTrue(service.exists(2));
    }
    @Test
    void updatesBill() {
        service.update(2, "WATER", new BigDecimal("180000"), LocalDate.of(2020, 11, 2), "SAVACO");

        assertEquals(new BigDecimal("180000"), water.getAmount());
        assertEquals("SAVACO", water.getProvider());
    }

    @Test
    void deletesBill() {
        service.delete(2);

        assertEquals(List.of(electric, internet), service.getAll());
        assertThrows(BillPaymentException.class, () -> service.delete(2));
    }
}