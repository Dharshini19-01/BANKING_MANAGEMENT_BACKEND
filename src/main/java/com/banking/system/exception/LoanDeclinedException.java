package com.banking.system.exception;

public class LoanDeclinedException extends RuntimeException {
    public LoanDeclinedException(String message) {
        super(message);
    }
}
