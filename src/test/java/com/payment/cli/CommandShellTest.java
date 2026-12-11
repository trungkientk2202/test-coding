package com.payment.cli;

import com.payment.model.Account;
import com.payment.service.BillService;
import com.payment.service.PaymentService;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CommandShellTest {
    private LocalDate today = LocalDate.of(2020, 10, 25);
    private final CommandShell shell;

    CommandShellTest() {
        Account account = new Account();
        BillService billService = new BillService();
        PaymentService paymentService = new PaymentService(account, billService, () -> today);
        billService.create("ELECTRIC", new BigDecimal("200000"), LocalDate.of(2020, 10, 25), "EVN HCMC");
        billService.create("WATER", new BigDecimal("175000"), LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        billService.create("INTERNET", new BigDecimal("800000"), LocalDate.of(2020, 11, 30), "VNPT");
        shell = new CommandShell(account, billService, paymentService);
    }
    @Test
    void sampleStatement() {
        assertEquals("Your available balance: 1000000", shell.execute("CASH_IN 1000000"));
        assertEquals("""
                Bill No.\tType\tAmount\tDue Date\tState\tPROVIDER
                1.\tELECTRIC\t200000\t25/10/2020\tNOT_PAID\tEVN HCMC
                2.\tWATER\t175000\t30/10/2020\tNOT_PAID\tSAVACO HCMC
                3.\tINTERNET\t800000\t30/11/2020\tNOT_PAID\tVNPT""", shell.execute("LIST_BILL"));

        assertEquals("""
                Payment has been completed for Bill with id 1.
                Your current balance is: 800000""", shell.execute("PAY 1"));
        assertEquals("Sorry! Not found a bill with such id", shell.execute("PAY 10"));
        assertEquals("Sorry! Not enough funds to proceed with payment.", shell.execute("PAY 2 3"));
        assertEquals("""
                Bill No.\tType\tAmount\tDue Date\tState\tPROVIDER
                2.\tWATER\t175000\t30/10/2020\tNOT_PAID\tSAVACO HCMC
                3.\tINTERNET\t800000\t30/11/2020\tNOT_PAID\tVNPT""", shell.execute("DUE_DATE"));
        assertEquals("Payment for bill id 2 is scheduled on 28/10/2020",
                shell.execute("SCHEDULE 2 28/10/2020"));
        assertEquals("""
                No.\tAmount\tPayment Date\tState\tBill Id
                1.\t200000\t25/10/2020\tPROCESSED\t1
                2.\t175000\t30/10/2020\tPENDING\t2
                3.\t800000\t30/11/2020\tPENDING\t3""", shell.execute("LIST_PAYMENT"));
        assertEquals("""
                Bill No.\tType\tAmount\tDue Date\tState\tPROVIDER
                3.\tINTERNET\t800000\t30/11/2020\tNOT_PAID\tVNPT""",
                shell.execute("SEARCH_BILL_BY_PROVIDER VNPT"));
    }

    @Test
    void exitSaysGoodByeAndStops() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        shell.run(new BufferedReader(new StringReader("EXIT\nCASH_IN 100\n")),
                new PrintStream(out, true, StandardCharsets.UTF_8), false);

        assertEquals("Good bye!" + System.lineSeparator(), out.toString(StandardCharsets.UTF_8));
    }
}