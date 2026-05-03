package com.bankcore.service;

import com.bankcore.exception.BankCoreException;
import com.bankcore.model.AccountStatus;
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
class AccountServiceCloseTest {

    @Test
    void closesAtZeroBalance() throws Exception {
        long aid = seedAcc("c1", "n1");
        var ar = new AccountRepository();
        var cr = new CustomerRepository();
        AccountService as = new AccountService(ar, cr, new AccountNumberGenerator(ar));
        as.closeAccount(aid);
        assertEquals(AccountStatus.CLOSED, ar.findById(aid).get().getStatus());
    }

    @Test
    void rejectsCloseWithBalance() throws Exception {
        long aid = seedAcc("c2", "n2");
        var ar = new AccountRepository();
        var tr = new TransactionRepository();
        var cr = new CustomerRepository();
        AccountService as = new AccountService(ar, cr, new AccountNumberGenerator(ar));
        new TransactionService(ar, tr).deposit(aid, new BigDecimal("10"), "d");
        assertThrows(BankCoreException.class, () -> as.closeAccount(aid));
    }

    private static long seedAcc(String user, String nid) throws Exception {
        var cr = new CustomerRepository();
        var ur = new UserRepository();
        var ar = new AccountRepository();
        var gen = new AccountNumberGenerator(ar);
        var cs = new CustomerService(cr, ur);
        var as = new AccountService(ar, cr, gen);
        Customer c = new Customer();
        c.setFirstName("A");
        c.setLastName("B");
        c.setEmail(user + "@t.test");
        c.setPhone("1");
        c.setNationalId(nid);
        c.setStatus(CustomerStatus.ACTIVE);
        cs.createCustomer(c, user, "pass1234");
        return as.createAccount(c.getId(), AccountType.CHECKING, "USD").getId();
    }
}
