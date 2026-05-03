package com.bankcore.service;

import com.bankcore.dto.TransactionFilter;
import com.bankcore.exception.*;
import com.bankcore.model.*;
import com.bankcore.repository.AccountRepository;
import com.bankcore.repository.Database;
import com.bankcore.repository.TransactionRepository;
import com.bankcore.util.MoneyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public void deposit(long accountId, BigDecimal amount, String description) throws BankCoreException, SQLException {
        BigDecimal amt = MoneyUtil.normalize(amount);
        if (!MoneyUtil.isPositive(amt)) {
            throw new InvalidAmountException("Amount must be positive.");
        }
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Account acc = requireTransactional(c, accountId);
                accountRepository.updateBalance(c, accountId, acc.getBalance().add(amt));
                saveSuccess(c, TransactionType.DEPOSIT, null, accountId, amt, descOr("Deposit", description));
                c.commit();
                log.info("Deposit acc={} amt={}", accountId, amt);
            } catch (Exception e) {
                c.rollback();
                logFail("deposit", e);
                throw e;
            }
        }
    }

    public void withdraw(long accountId, BigDecimal amount, String description) throws BankCoreException, SQLException {
        BigDecimal amt = MoneyUtil.normalize(amount);
        if (!MoneyUtil.isPositive(amt)) {
            throw new InvalidAmountException("Amount must be positive.");
        }
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Account acc = requireTransactional(c, accountId);
                if (acc.getBalance().compareTo(amt) < 0) {
                    throw new InsufficientFundsException("Insufficient funds.");
                }
                accountRepository.updateBalance(c, accountId, acc.getBalance().subtract(amt));
                saveSuccess(c, TransactionType.WITHDRAW, accountId, null, amt, descOr("Withdrawal", description));
                c.commit();
                log.info("Withdraw acc={} amt={}", accountId, amt);
            } catch (Exception e) {
                c.rollback();
                logFail("withdraw", e);
                throw e;
            }
        }
    }

    public void transfer(long fromId, long toId, BigDecimal amount, String description) throws BankCoreException, SQLException {
        BigDecimal amt = MoneyUtil.normalize(amount);
        if (!MoneyUtil.isPositive(amt)) {
            throw new InvalidAmountException("Amount must be positive.");
        }
        if (fromId == toId) {
            throw new InvalidAmountException("Cannot transfer to the same account.");
        }
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Account from = requireTransactional(c, fromId);
                Account to = requireTransactional(c, toId);
                if (!from.getCurrency().equalsIgnoreCase(to.getCurrency())) {
                    throw new BankCoreException("Different currencies.");
                }
                if (from.getBalance().compareTo(amt) < 0) {
                    throw new InsufficientFundsException("Insufficient funds.");
                }
                accountRepository.updateBalance(c, fromId, from.getBalance().subtract(amt));
                accountRepository.updateBalance(c, toId, to.getBalance().add(amt));
                String base = descOr("Transfer", description);
                saveSuccess(c, TransactionType.TRANSFER_OUT, fromId, toId, amt, base + " (out)");
                saveSuccess(c, TransactionType.TRANSFER_IN, fromId, toId, amt, base + " (in)");
                c.commit();
                log.info("Transfer {} -> {} amt={}", fromId, toId, amt);
            } catch (Exception e) {
                c.rollback();
                logFail("transfer", e);
                throw e;
            }
        }
    }

    private Account requireTransactional(Connection c, long accountId)
            throws SQLException, AccountNotFoundException, AccountFrozenException, AccountClosedException {
        Account a = accountRepository.findById(c, accountId).orElseThrow(() ->
                new AccountNotFoundException("Account not found."));
        if (a.getStatus() == AccountStatus.CLOSED) {
            throw new AccountClosedException("Account closed.");
        }
        if (a.getStatus() == AccountStatus.FROZEN) {
            throw new AccountFrozenException("Account frozen.");
        }
        return a;
    }

    private void saveSuccess(Connection c, TransactionType type, Long src, Long tgt, BigDecimal amt, String desc)
            throws SQLException {
        com.bankcore.model.Transaction t = new com.bankcore.model.Transaction();
        t.setTransactionType(type);
        t.setSourceAccountId(src);
        t.setTargetAccountId(tgt);
        t.setAmount(MoneyUtil.normalize(amt));
        t.setOccurredAt(LocalDateTime.now());
        t.setDescription(desc);
        t.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.insert(c, t);
    }

    private static String descOr(String def, String d) {
        return (d == null || d.isBlank()) ? def : d.trim();
    }

    private void logFail(String op, Exception e) {
        if (e instanceof InsufficientFundsException || e instanceof AccountFrozenException
                || e instanceof AccountClosedException || e instanceof InvalidAmountException
                || e instanceof AccountNotFoundException) {
            log.warn("{} failed: {}", op, e.getMessage());
        } else {
            log.error("{} failed", op, e);
        }
    }

    public List<com.bankcore.model.Transaction> listSystemTransactions() throws SQLException {
        return transactionRepository.findAll();
    }

    public List<com.bankcore.model.Transaction> listFiltered(TransactionFilter filter) throws SQLException {
        return transactionRepository.findFiltered(filter);
    }

    public List<com.bankcore.model.Transaction> listForCustomerAccount(long accountId) throws SQLException {
        return transactionRepository.findForAccount(accountId);
    }

    public List<com.bankcore.model.Transaction> listForCustomerAccountFiltered(long accountId, LocalDate from, LocalDate to,
                                                                               TransactionType type) throws SQLException {
        return transactionRepository.findForAccountFiltered(accountId, from, to, type);
    }
}
