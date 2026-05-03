package com.bankcore.exception;

public class AccountClosedException extends BankCoreException {

    public AccountClosedException(String message) {
        super(message);
    }
}
