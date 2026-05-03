package com.bankcore.app;

import com.bankcore.repository.*;
import com.bankcore.service.*;
import com.bankcore.util.AccountNumberGenerator;

public class AppContext {

    private final UserRepository userRepository = new UserRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final AccountNumberGenerator accountNumberGenerator = new AccountNumberGenerator(accountRepository);

    private final AuthService authService = new AuthService(userRepository);
    private final CustomerService customerService = new CustomerService(customerRepository, userRepository);
    private final AccountService accountService = new AccountService(
            accountRepository, customerRepository, accountNumberGenerator);
    private final TransactionService transactionService = new TransactionService(
            accountRepository, transactionRepository);
    private final StatementService statementService = new StatementService(
            accountRepository, customerRepository, transactionRepository);

    public AuthService getAuthService() {
        return authService;
    }

    public CustomerService getCustomerService() {
        return customerService;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public StatementService getStatementService() {
        return statementService;
    }
}
