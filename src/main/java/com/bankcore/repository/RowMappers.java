package com.bankcore.repository;

import com.bankcore.model.*;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

final class RowMappers {

    private RowMappers() {
    }

    static User user(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(Role.valueOf(rs.getString("role")));
        long cid = rs.getLong("customer_id");
        if (!rs.wasNull()) {
            u.setCustomerId(cid);
        }
        return u;
    }

    static Customer customer(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getLong("id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setNationalId(rs.getString("national_id"));
        c.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        c.setStatus(CustomerStatus.valueOf(rs.getString("status")));
        return c;
    }

    static Account account(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setId(rs.getLong("id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setCustomerId(rs.getLong("customer_id"));
        a.setAccountType(AccountType.valueOf(rs.getString("account_type")));
        a.setBalance(new BigDecimal(rs.getString("balance")));
        a.setCurrency(rs.getString("currency"));
        a.setStatus(AccountStatus.valueOf(rs.getString("status")));
        a.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        return a;
    }

    static Transaction transaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type")));
        long src = rs.getLong("source_account_id");
        if (!rs.wasNull()) {
            t.setSourceAccountId(src);
        }
        long tgt = rs.getLong("target_account_id");
        if (!rs.wasNull()) {
            t.setTargetAccountId(tgt);
        }
        t.setAmount(new BigDecimal(rs.getString("amount")));
        t.setOccurredAt(LocalDateTime.parse(rs.getString("occurred_at")));
        t.setDescription(rs.getString("description"));
        t.setStatus(TransactionStatus.valueOf(rs.getString("status")));
        return t;
    }
}
