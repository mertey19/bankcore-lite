package com.bankcore.exception;

public class AccountFrozenException extends BankCoreException {

    public AccountFrozenException(String message) {
        super(message);
    }
}
