package com.bankcore.service;

import com.bankcore.exception.BankCoreException;
import com.bankcore.exception.DuplicateKeyException;
import com.bankcore.model.Customer;
import com.bankcore.model.CustomerStatus;
import com.bankcore.model.Role;
import com.bankcore.repository.CustomerRepository;
import com.bankcore.repository.Database;
import com.bankcore.repository.UserRepository;
import com.bankcore.validation.CustomerValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerValidator validator = new CustomerValidator();

    public CustomerService(CustomerRepository customerRepository, UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    public Customer createCustomer(Customer customer, String loginUsername, String loginPassword)
            throws BankCoreException, SQLException {
        validator.validateNewCustomer(customer);
        if (loginUsername == null || loginUsername.isBlank()) {
            throw new BankCoreException("Customer login username is required.");
        }
        if (loginPassword == null || loginPassword.length() < 4) {
            throw new BankCoreException("Password must be at least 4 characters.");
        }
        if (customerRepository.existsEmail(customer.getEmail())) {
            throw new DuplicateKeyException("Email already registered.");
        }
        if (customerRepository.existsNationalId(customer.getNationalId())) {
            throw new DuplicateKeyException("National or student ID already in use.");
        }
        if (userRepository.existsByUsername(loginUsername)) {
            throw new DuplicateKeyException("Username taken.");
        }
        customer.setCreatedAt(LocalDateTime.now());
        if (customer.getStatus() == null) {
            customer.setStatus(CustomerStatus.ACTIVE);
        }

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long cid = customerRepository.insert(c, customer);
                customer.setId(cid);
                userRepository.insert(c, loginUsername.trim(), AuthService.hashPassword(loginPassword), Role.CUSTOMER, cid);
                c.commit();
                log.info("Customer created id={}", cid);
                return customer;
            } catch (Exception e) {
                c.rollback();
                log.error("Customer create failed: {}", e.getMessage());
                throw e;
            }
        }
    }

    public java.util.List<Customer> listAll() throws SQLException {
        return customerRepository.findAll();
    }

    public java.util.List<Customer> search(String q) throws SQLException {
        return customerRepository.search(q);
    }

    public void updateCustomer(Customer customer) throws BankCoreException, SQLException {
        validator.validateNewCustomer(customer);
        if (customerRepository.findById(customer.getId()).isEmpty()) {
            throw new BankCoreException("Customer not found.");
        }
        if (customerRepository.existsEmailExcept(customer.getId(), customer.getEmail())) {
            throw new DuplicateKeyException("Email belongs to another customer.");
        }
        if (customerRepository.existsNationalIdExcept(customer.getId(), customer.getNationalId())) {
            throw new DuplicateKeyException("National ID belongs to another customer.");
        }
        try (Connection c = Database.getConnection()) {
            customerRepository.update(c, customer);
        }
        log.info("Customer updated id={}", customer.getId());
    }
}
