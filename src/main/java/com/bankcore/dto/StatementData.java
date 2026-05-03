package com.bankcore.dto;

import com.bankcore.model.Account;
import com.bankcore.model.Customer;
import com.bankcore.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StatementData(
        Customer customer,
        Account account,
        LocalDate periodFrom,
        LocalDate periodTo,
        BigDecimal openingBalance,
        BigDecimal closingBalance,
        List<Transaction> transactions
) {
}
