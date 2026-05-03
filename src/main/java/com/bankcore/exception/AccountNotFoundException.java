package com.bankcore.exception;

public class AccountNotFoundException extends BankCoreException {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
