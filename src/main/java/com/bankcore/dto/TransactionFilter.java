package com.bankcore.dto;

import com.bankcore.model.TransactionType;

import java.time.LocalDate;

public record TransactionFilter(
        Long accountId,
        LocalDate fromDate,
        LocalDate toDate,
        TransactionType type
) {
    public static TransactionFilter empty() {
        return new TransactionFilter(null, null, null, null);
    }
}
