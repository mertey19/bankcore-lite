package com.bankcore.exception;

public class CustomerNotFoundException extends BankCoreException {

    public CustomerNotFoundException(String message) {
        super(message);
    }
}
