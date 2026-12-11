
package com.payment.model;

public class BillPaymentException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BillPaymentException(String message) {
        super(message);
    }
}
