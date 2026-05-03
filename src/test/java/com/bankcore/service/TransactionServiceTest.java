package com.bankcore.service;

import com.bankcore.exception.BankCoreException;
import com.bankcore.exception.InsufficientFundsException;
import com.bankcore.model.Account;
import com.bankcore.model.AccountType;
import com.bankcore.model.Customer;
import com.bankcore.model.CustomerStatus;
import com.bankcore.repository.AccountRepository;
import com.bankcore.repository.CustomerRepository;
import com.bankcore.repository.TransactionRepository;
import com.bankcore.repository.UserRepository;
import com.bankcore.testutil.TestDatabaseExtension;
import com.bankcore.util.AccountNumberGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestDatabaseExtension.class)
class TransactionServiceTest {

    @Test
    void depositWithdrawTransfer() throws Exception {
        long a1 = seed("u1", "p1");
        long a2 = seed("u2", "p2");
        var ar = new AccountRepository();
        var tr = new TransactionRepository();
        var svc = new TransactionService(ar, tr);

        svc.deposit(a1, new BigDecimal("100"), "d");
        assertEquals(0, ar.findById(a1).get().getBalance().compareTo(new BigDecimal("100")));

        svc.withdraw(a1, new BigDecimal("30"), "w");
        assertEquals(0, ar.findById(a1).get().getBalance().compareTo(new BigDecimal("70")));

        svc.deposit(a2, new BigDecimal("10"), "d");
        svc.transfer(a1, a2, new BigDecimal("20"), "t");
        assertEquals(0, ar.findById(a1).get().getBalance().compareTo(new BigDecimal("50")));
        assertEquals(0, ar.findById(a2).get().getBalance().compareTo(new BigDecimal("30")));
    }

    @Test
    void insufficientFunds() throws Exception {
        long id = seed("u3", "p3");
        var svc = new TransactionService(new AccountRepository(), new TransactionRepository());
        svc.deposit(id, new BigDecimal("5"), "d");
        assertThrows(InsufficientFundsException.class, () ->
                svc.withdraw(id, new BigDecimal("10"), "w"));
    }

    @Test
    void frozenBlocksDeposit() throws Exception {
        long id = seed("u4", "p4");
        var ar = new AccountRepository();
        var svc = new TransactionService(ar, new TransactionRepository());
        var accSvc = new AccountService(ar, new CustomerRepository(), new AccountNumberGenerator(ar));
        accSvc.freeze(id);
        assertThrows(BankCoreException.class, () -> svc.deposit(id, BigDecimal.ONE, "d"));
    }

    @Test
    void uniqueAccountNumbers() throws Exception {
        var ar = new AccountRepository();
        var g = new AccountNumberGenerator(ar);
        assertNotEquals(g.nextUnique(), g.nextUnique());
    }

    @Test
    void sameAccountTransferRejected() throws Exception {
        long id = seed("u5", "p5");
        var svc = new TransactionService(new AccountRepository(), new TransactionRepository());
        svc.deposit(id, new BigDecimal("10"), "d");
        assertThrows(BankCoreException.class, () -> svc.transfer(id, id, BigDecimal.ONE, "x"));
    }

    private static long seed(String user, String nid) throws Exception {
        var cr = new CustomerRepository();
        var ur = new UserRepository();
        var ar = new AccountRepository();
        var gen = new AccountNumberGenerator(ar);
        var cs = new CustomerService(cr, ur);
        var as = new AccountService(ar, cr, gen);
        Customer c = new Customer();
        c.setFirstName("T");
        c.setLastName("U");
        c.setEmail(user + "@x.test");
        c.setPhone("1");
        c.setNationalId("N" + nid);
        c.setStatus(CustomerStatus.ACTIVE);
        cs.createCustomer(c, user, "pass1234");
        Account acc = as.createAccount(c.getId(), AccountType.CHECKING, "USD");
        return acc.getId();
    }
}
