package com.payment;

import com.payment.cli.CommandShell;
import com.payment.model.Account;
import com.payment.service.BillService;
import com.payment.service.PaymentService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args)  throws IOException{
        Account account = new Account();
        BillService billService = new BillService();
        LocalDate sampleDate = LocalDate.of(2020, 10, 25);
        PaymentService paymentService = new PaymentService(account, billService, () -> sampleDate);
        addSampleBills(billService);

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        new CommandShell(account, billService, paymentService).run(in, System.out, true);
    }
    private static void addSampleBills(BillService billService) {
        billService.create("ELECTRIC", new BigDecimal("200000"), LocalDate.of(2020, 10, 25), "EVN HCMC");
        billService.create("WATER", new BigDecimal("175000"), LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        billService.create("INTERNET", new BigDecimal("800000"), LocalDate.of(2020, 11, 30), "VNPT");
    }
}