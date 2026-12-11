# Bill Payment

## Requirements

JDK 17 or newer (`java` and `javac` on the `PATH`). No build tool is needed: JUnit 5 is included in `lib/`.

## Run the tests

```sh
sh test.sh
```

## Run the program

```sh
sh run.sh
```

Type one command per line. `EXIT` prints `Good bye!` and quits.

## Assumptions

1. Dates are typed and shown as `dd/MM/yyyy`, for example `28/10/2020`.
2. A `PAY` that the balance cannot cover pays nothing. Each of its bills is recorded in the payment history as
   `PENDING` on its due date. When the bill is paid later, that payment becomes `PROCESSED`.
3. `SCHEDULE` only stores the date. A schedule is not a payment: it shows in `LIST_PAYMENT` once it runs, on or
   after its date, before the next command.
