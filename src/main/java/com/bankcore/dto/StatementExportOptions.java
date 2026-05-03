package com.bankcore.dto;

import java.time.LocalDate;

public record StatementExportOptions(
        long accountId,
        LocalDate from,
        LocalDate to,
        StatementFormat format
) {
    public enum StatementFormat {
        CSV,
        TXT,
        PDF
    }
}
