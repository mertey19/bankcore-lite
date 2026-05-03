package com.bankcore.service;

import com.bankcore.dto.StatementExportOptions;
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

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestDatabaseExtension.class)
class StatementPdfExportTest {

    @Test
    void pdfFileWritten() throws Exception {
        var cr = new CustomerRepository();
        var ur = new UserRepository();
        var ar = new AccountRepository();
        var tr = new TransactionRepository();
        var cs = new CustomerService(cr, ur);
        var as = new AccountService(ar, cr, new AccountNumberGenerator(ar));
        Customer c = new Customer();
        c.setFirstName("P");
        c.setLastName("D");
        c.setEmail("pdf@t.local");
        c.setPhone("1");
        c.setNationalId("NPDF");
        c.setStatus(CustomerStatus.ACTIVE);
        cs.createCustomer(c, "pdfu", "pass1234");
        var acc = as.createAccount(c.getId(), AccountType.CHECKING, "USD");
        var stmt = new StatementService(ar, cr, tr);
        LocalDate d = LocalDate.now();
        var data = stmt.buildStatement(acc.getId(), d, d);
        Path out = Files.createTempFile("s", ".pdf");
        stmt.export(data, new StatementExportOptions(acc.getId(), d, d, StatementExportOptions.StatementFormat.PDF), out);
        assertTrue(Files.size(out) > 150);
        Files.deleteIfExists(out);
    }
}
