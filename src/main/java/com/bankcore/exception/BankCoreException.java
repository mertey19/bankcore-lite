package com.bankcore.exception;

public class BankCoreException extends Exception {

    public BankCoreException(String message) {
        super(message);
    }

    public BankCoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
