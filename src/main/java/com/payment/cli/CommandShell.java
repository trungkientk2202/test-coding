package com.payment.cli;


import com.payment.model.Account;
import com.payment.model.Bill;
import com.payment.model.BillPaymentException;
import com.payment.model.Payment;
import com.payment.service.BillService;
import com.payment.service.PaymentService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CommandShell {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final String BILL_HEADER =
            String.join("\t", "Bill No.", "Type", "Amount", "Due Date", "State", "PROVIDER");
    private static final String PAYMENT_HEADER =
            String.join("\t", "No.", "Amount", "Payment Date", "State", "Bill Id");

    private final Account account;
    private final BillService billService;
    private final PaymentService paymentService;

    public CommandShell(Account account, BillService billService, PaymentService paymentService) {
        this.account = account;
        this.billService = billService;
        this.paymentService = paymentService;
    }

    public void run(BufferedReader in, PrintStream out, boolean showPrompt) throws IOException {
        while (true) {
            if (showPrompt) {
                out.print("$ ");
            }
            String line = in.readLine();
            if (line == null) {
                return;
            }
            if (!line.isBlank()) {
                out.println(execute(line));
            }
            if (isExit(line)) {
                return;
            }
        }
    }

    private static boolean isExit(String line) {
        return line.trim().split("\\s+")[0].equalsIgnoreCase("EXIT");
    }

    public String execute(String line) {
        List<String> output = new ArrayList<>(processScheduledPayments());
        List<String> words = List.of(line.trim().split("\\s+"));
        String command = words.get(0).toUpperCase(Locale.ROOT);
        List<String> args = words.subList(1, words.size());
        try {
            output.add(
                switch (command) {
                    case "CASH_IN" -> cashIn(args);
                    case "LIST_BILL" -> formatBills(billService.getAll());
                    case "VIEW_BILL" -> viewBill(args);
                    case "CREATE_BILL" -> createBill(args);
                    case "UPDATE_BILL" -> updateBill(args);
                    case "DELETE_BILL" -> deleteBill(args);
                    case "SEARCH_BILL_BY_PROVIDER" -> searchBillByProvider(args);
                    case "PAY" -> pay(args);
                    case "DUE_DATE" -> formatBills(billService.getUnpaidByDueDate());
                    case "SCHEDULE" -> schedule(args);
                    case "LIST_PAYMENT" -> formatPayments(paymentService.getPayments());
                    case "EXIT" -> "Good bye!";
                    default -> "Sorry! Unknown command: " + command;
                }
            );
        } catch (BillPaymentException e) {
            output.add("Sorry! " + e.getMessage());
        }
        return String.join("\n", output);
    }

    private String cashIn(List<String> args) {
        requireArgs(args, 1, "CASH_IN <amount>");
        account.cashIn(parseAmount(args.get(0)));
        return "Your available balance: " + account.getBalance().toPlainString();
    }

    private String viewBill(List<String> args) {
        requireArgs(args, 1, "VIEW_BILL <bill id>");
        return formatBills(List.of(billService.get(parseId(args.get(0)))));
    }

    private String createBill(List<String> args) {
        requireArgs(args, 4, "CREATE_BILL <type> <amount> <dd/MM/yyyy> <provider>");
        Bill bill = billService.create(args.get(0), parseAmount(args.get(1)), parseDate(args.get(2)),
                String.join(" ", args.subList(3, args.size())));
        return "Bill has been created with id " + bill.getId() + ".";
    }

    private String updateBill(List<String> args) {
        requireArgs(args, 5, "UPDATE_BILL <bill id> <type> <amount> <dd/MM/yyyy> <provider>");
        long id = parseId(args.get(0));
        billService.update(id, args.get(1), parseAmount(args.get(2)), parseDate(args.get(3)),
                String.join(" ", args.subList(4, args.size())));
        return "Bill with id " + id + " has been updated.";
    }

    private String deleteBill(List<String> args) {
        requireArgs(args, 1, "DELETE_BILL <bill id>");
        long id = parseId(args.get(0));
        billService.delete(id);
        return "Bill with id " + id + " has been deleted.";
    }

    private String searchBillByProvider(List<String> args) {
        requireArgs(args, 1, "SEARCH_BILL_BY_PROVIDER <provider>");
        return formatBills(billService.searchByProvider(String.join(" ", args)));
    }

    private String pay(List<String> args) {
        requireArgs(args, 1, "PAY <bill id> [<bill id> ...]");
        List<Long> billIds = args.stream().map(CommandShell::parseId).toList();
        List<String> lines = new ArrayList<>();
        for (Payment payment : paymentService.pay(billIds)) {
            lines.add("Payment has been completed for Bill with id " + payment.getBillId() + ".");
        }
        lines.add("Your current balance is: " + account.getBalance().toPlainString());
        return String.join("\n", lines);
    }

    private String schedule(List<String> args) {
        requireArgs(args, 2, "SCHEDULE <bill id> <dd/MM/yyyy>");
        long id = parseId(args.get(0));
        LocalDate date = parseDate(args.get(1));
        paymentService.schedule(id, date);
        return "Payment for bill id " + id + " is scheduled on " + DATE_FORMAT.format(date);
    }

    private List<String> processScheduledPayments() {
        List<Payment> made = paymentService.processScheduledPayments();
        List<String> lines = new ArrayList<>();
        for (Payment payment : made) {
            lines.add("Scheduled payment for bill id " + payment.getBillId() + " has been completed.");
        }
        if (!made.isEmpty()) {
            lines.add("Your current balance is: " + account.getBalance().toPlainString());
        }
        return lines;
    }

    private static String formatBills(List<Bill> bills) {
        if (bills.isEmpty()) {
            return "No bills found.";
        }
        return Stream.concat(Stream.of(BILL_HEADER), bills.stream().map(bill -> String.join("\t",
                        bill.getId() + ".",
                        bill.getType(),
                        bill.getAmount().toPlainString(),
                        DATE_FORMAT.format(bill.getDueDate()),
                        bill.getState().name(),
                        bill.getProvider())))
                .collect(Collectors.joining("\n"));
    }

    private static String formatPayments(List<Payment> payments) {
        if (payments.isEmpty()) {
            return "No payments found.";
        }
        return Stream.concat(Stream.of(PAYMENT_HEADER), payments.stream().map(payment -> String.join("\t",
                        payment.getId() + ".",
                        payment.getAmount().toPlainString(),
                        DATE_FORMAT.format(payment.getPaymentDate()),
                        payment.getState().name(),
                        String.valueOf(payment.getBillId()))))
                .collect(Collectors.joining("\n"));
    }

    private static void requireArgs(List<String> args, int minimum, String usage) {
        if (args.size() < minimum) {
            throw new BillPaymentException("Missing arguments. Usage: " + usage);
        }
    }

    private static long parseId(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new BillPaymentException("Invalid bill id: " + text);
        }
    }

    private static BigDecimal parseAmount(String text) {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new BillPaymentException("Invalid amount: " + text);
        }
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BillPaymentException("Invalid date: " + text + ". Expected dd/MM/yyyy, e.g. 25/10/2020.");
        }
    }
}
