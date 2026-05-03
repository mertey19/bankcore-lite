package com.bankcore.exception;

public class InsufficientFundsException extends BankCoreException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
