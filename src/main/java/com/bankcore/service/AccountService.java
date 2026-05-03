package com.bankcore.service;

import com.bankcore.exception.AccountNotFoundException;
import com.bankcore.exception.BankCoreException;
import com.bankcore.exception.CustomerNotFoundException;
import com.bankcore.model.Account;
import com.bankcore.model.AccountStatus;
import com.bankcore.model.AccountType;
import com.bankcore.repository.AccountRepository;
import com.bankcore.repository.CustomerRepository;
import com.bankcore.repository.Database;
import com.bankcore.util.AccountNumberGenerator;
import com.bankcore.util.MoneyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountNumberGenerator generator;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository,
                          AccountNumberGenerator generator) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.generator = generator;
    }

    public Account createAccount(long customerId, AccountType type, String currency) throws BankCoreException, SQLException {
        if (customerRepository.findById(customerId).isEmpty()) {
            throw new CustomerNotFoundException("Customer not found.");
        }
        if (currency == null || currency.isBlank()) {
            throw new BankCoreException("Currency is required.");
        }
        Account a = new Account();
        a.setAccountNumber(generator.nextUnique());
        a.setCustomerId(customerId);
        a.setAccountType(type);
        a.setBalance(MoneyUtil.normalize(BigDecimal.ZERO));
        a.setCurrency(currency.trim().toUpperCase());
        a.setStatus(AccountStatus.ACTIVE);
        a.setCreatedAt(LocalDateTime.now());
        try (Connection c = Database.getConnection()) {
            long id = accountRepository.insert(c, a);
            a.setId(id);
        }
        log.info("Account {} for customer {}", a.getAccountNumber(), customerId);
        return a;
    }

    public List<Account> findAccountsForCustomer(long customerId) throws SQLException {
        return accountRepository.findByCustomerId(customerId);
    }

    public List<Account> findActiveAccountsForCustomer(long customerId) throws SQLException {
        return accountRepository.findByCustomerId(customerId).stream()
                .filter(x -> x.getStatus() == AccountStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public List<Account> listAllAccounts() throws SQLException {
        return accountRepository.findAll();
    }

    public List<Account> searchAccounts(String part) throws SQLException {
        return accountRepository.searchByAccountNumber(part);
    }

    public Account requireAccount(long id) throws AccountNotFoundException, SQLException {
        return accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException("Account not found."));
    }

    public Account findByAccountNumber(String num) throws SQLException {
        return accountRepository.findByAccountNumber(num).orElse(null);
    }

    public void freeze(long accountId) throws SQLException, BankCoreException, AccountNotFoundException {
        Account a = requireAccount(accountId);
        if (a.getStatus() == AccountStatus.CLOSED) {
            throw new BankCoreException("Cannot freeze a closed account.");
        }
        if (a.getStatus() == AccountStatus.FROZEN) {
            return;
        }
        accountRepository.updateStatus(accountId, AccountStatus.FROZEN);
        log.info("Frozen account {}", accountId);
    }

    public void unfreeze(long accountId) throws SQLException, BankCoreException, AccountNotFoundException {
        Account a = requireAccount(accountId);
        if (a.getStatus() == AccountStatus.CLOSED) {
            throw new BankCoreException("Cannot unfreeze a closed account.");
        }
        accountRepository.updateStatus(accountId, AccountStatus.ACTIVE);
        log.info("Unfrozen account {}", accountId);
    }

    public void closeAccount(long accountId) throws BankCoreException, SQLException, AccountNotFoundException {
        Account a = requireAccount(accountId);
        if (a.getStatus() == AccountStatus.CLOSED) {
            throw new BankCoreException("Account already closed.");
        }
        if (a.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BankCoreException("Balance must be zero to close.");
        }
        accountRepository.updateStatus(accountId, AccountStatus.CLOSED);
        log.info("Closed account {}", accountId);
    }
}
