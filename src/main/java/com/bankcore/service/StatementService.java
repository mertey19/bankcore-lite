package com.bankcore.service;

import com.bankcore.dto.StatementData;
import com.bankcore.dto.StatementExportOptions;
import com.bankcore.exception.AccountNotFoundException;
import com.bankcore.exception.BankCoreException;
import com.bankcore.exception.CustomerNotFoundException;
import com.bankcore.model.Account;
import com.bankcore.model.Customer;
import com.bankcore.model.Transaction;
import com.bankcore.repository.AccountRepository;
import com.bankcore.repository.CustomerRepository;
import com.bankcore.repository.Database;
import com.bankcore.repository.TransactionRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StatementService {

    private static final DateTimeFormatter DISP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public StatementService(AccountRepository accountRepository, CustomerRepository customerRepository,
                            TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    public StatementData buildStatement(long accountId, LocalDate from, LocalDate to)
            throws SQLException, BankCoreException {
        if (to.isBefore(from)) {
            throw new BankCoreException("Invalid date range.");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found."));
        Customer customer = customerRepository.findById(account.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found."));
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.atTime(LocalTime.MAX);

        try (Connection c = Database.getConnection()) {
            BigDecimal opening = transactionRepository.computeBalanceBefore(c, accountId, from.atStartOfDay());
            List<Transaction> rows = transactionRepository.findForAccountInRange(c, accountId, fromDt, toDt);
            BigDecimal closing = transactionRepository.computeBalanceBefore(c, accountId, to.plusDays(1).atStartOfDay());
            return new StatementData(customer, account, from, to, opening, closing, rows);
        }
    }

    public void export(StatementData data, StatementExportOptions options, Path targetFile) throws IOException {
        Path parent = targetFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        switch (options.format()) {
            case CSV -> writeCsv(data, targetFile);
            case TXT -> writeTxt(data, targetFile);
            case PDF -> writePdf(data, targetFile);
        }
    }

    private void writeCsv(StatementData d, Path path) throws IOException {
        try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            w.write("BankCore Lite - Account Statement (CSV)\n");
            w.write("Customer," + esc(d.customer().getFullName()) + "\n");
            w.write("Email," + esc(d.customer().getEmail()) + "\n");
            w.write("Account," + d.account().getAccountNumber() + "\n");
            w.write("Period," + d.periodFrom() + " to " + d.periodTo() + "\n");
            w.write("Opening," + d.openingBalance().toPlainString() + "\n");
            w.write("Closing," + d.closingBalance().toPlainString() + "\n\n");
            w.write("DateTime,Type,Amount,Description\n");
            for (Transaction t : d.transactions()) {
                w.write(esc(t.getOccurredAt().format(DISP)) + "," + t.getTransactionType() + ","
                        + t.getAmount().toPlainString() + "," + esc(n(t.getDescription())) + "\n");
            }
        }
    }

    private void writeTxt(StatementData d, Path path) throws IOException {
        try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            w.write("BankCore Lite - Account Statement\n");
            w.write("Customer: " + d.customer().getFullName() + "\n");
            w.write("Account:  " + d.account().getAccountNumber() + "\n");
            w.write("Period:   " + d.periodFrom() + " to " + d.periodTo() + "\n");
            w.write("Opening:  " + d.openingBalance() + "\n");
            w.write("Closing:  " + d.closingBalance() + "\n\n");
            for (Transaction t : d.transactions()) {
                w.write(String.format("%s  %s  %s  %s%n",
                        t.getOccurredAt().format(DISP), t.getTransactionType(),
                        t.getAmount().toPlainString(), n(t.getDescription())));
            }
        }
    }

    private void writePdf(StatementData d, Path path) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            float margin = 48;
            float lh = 12;
            float top = PDRectangle.A4.getHeight() - margin;
            PDType1Font font = PDType1Font.HELVETICA;
            PDType1Font bold = PDType1Font.HELVETICA_BOLD;
            float fs = 10;

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            float y = top;

            y = line(cs, bold, 13, margin, y, "BankCore Lite - Account Statement");
            y -= lh;
            y = line(cs, font, fs, margin, y, "(Educational simulation)");
            y -= lh * 2;
            y = line(cs, font, fs, margin, y, "Customer: " + safe(d.customer().getFullName()));
            y -= lh;
            y = line(cs, font, fs, margin, y, "Account: " + safe(d.account().getAccountNumber()));
            y -= lh;
            y = line(cs, font, fs, margin, y, "Period: " + d.periodFrom() + " to " + d.periodTo());
            y -= lh;
            y = line(cs, font, fs, margin, y, "Opening: " + d.openingBalance() + " " + safe(d.account().getCurrency()));
            y -= lh;
            y = line(cs, font, fs, margin, y, "Closing: " + d.closingBalance() + " " + safe(d.account().getCurrency()));
            y -= lh * 2;
            y = line(cs, bold, fs, margin, y, "Transactions");
            y -= lh * 1.5f;

            for (Transaction t : d.transactions()) {
                String row = String.format("%s  %-12s  %12s  %s",
                        t.getOccurredAt().format(DISP), t.getTransactionType().name(),
                        t.getAmount().toPlainString(), safe(n(t.getDescription())));
                if (row.length() > 400) {
                    row = row.substring(0, 397) + "...";
                }
                if (y < margin + lh * 3) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    cs = new PDPageContentStream(doc, page);
                    y = top;
                }
                y = line(cs, font, fs, margin, y, row);
                y -= lh;
            }
            cs.close();
            doc.save(path.toFile());
        }
    }

    private static float line(PDPageContentStream cs, PDType1Font font, float sz, float x, float y, String text)
            throws IOException {
        cs.beginText();
        cs.setFont(font, sz);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y;
    }

    private static String safe(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            b.append(ch >= 32 && ch <= 126 ? ch : '?');
        }
        return b.toString();
    }

    private static String esc(String s) {
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String n(String s) {
        return s == null ? "" : s;
    }
}
