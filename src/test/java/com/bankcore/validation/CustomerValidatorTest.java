package com.bankcore.validation;

import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Customer;
import com.bankcore.model.CustomerStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CustomerValidatorTest {

    private final CustomerValidator v = new CustomerValidator();

    @Test
    void rejectsBadEmail() {
        Customer c = ok();
        c.setEmail("x");
        assertThrows(BankCoreException.class, () -> v.validateNewCustomer(c));
    }

    @Test
    void acceptsOk() throws BankCoreException {
        v.validateNewCustomer(ok());
    }

    private static Customer ok() {
        Customer c = new Customer();
        c.setFirstName("A");
        c.setLastName("B");
        c.setEmail("a@b.co");
        c.setPhone("1");
        c.setNationalId("ID1");
        c.setCreatedAt(LocalDateTime.now());
        c.setStatus(CustomerStatus.ACTIVE);
        return c;
    }
}
