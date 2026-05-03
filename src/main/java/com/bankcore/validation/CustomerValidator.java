package com.bankcore.validation;

import com.bankcore.exception.BankCoreException;
import com.bankcore.model.Customer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CustomerValidator {

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public void validateNewCustomer(Customer c) throws BankCoreException {
        List<String> e = new ArrayList<>();
        if (blank(c.getFirstName())) {
            e.add("First name is required");
        }
        if (blank(c.getLastName())) {
            e.add("Last name is required");
        }
        if (blank(c.getEmail())) {
            e.add("Email is required");
        } else if (!EMAIL.matcher(c.getEmail().trim()).matches()) {
            e.add("Invalid email format");
        }
        if (blank(c.getPhone())) {
            e.add("Phone is required");
        }
        if (blank(c.getNationalId())) {
            e.add("National or student ID is required");
        }
        if (c.getStatus() == null) {
            e.add("Status is required");
        }
        if (!e.isEmpty()) {
            throw new BankCoreException(String.join("; ", e));
        }
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
