package com.bankcore.repository;

import com.bankcore.model.Account;
import com.bankcore.model.AccountStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountRepository {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public boolean existsByAccountNumber(String number) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM accounts WHERE account_number = ?")) {
            ps.setString(1, number);
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public long insert(Connection c, Account a) throws SQLException {
        var ps = c.prepareStatement("""
                        INSERT INTO accounts (account_number, customer_id, account_type, balance, currency, status, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                PreparedStatement.RETURN_GENERATED_KEYS);
        ps.setString(1, a.getAccountNumber());
        ps.setLong(2, a.getCustomerId());
        ps.setString(3, a.getAccountType().name());
        ps.setString(4, a.getBalance().toPlainString());
        ps.setString(5, a.getCurrency());
        ps.setString(6, a.getStatus().name());
        ps.setString(7, a.getCreatedAt().format(ISO));
        ps.executeUpdate();
        var keys = ps.getGeneratedKeys();
        keys.next();
        return keys.getLong(1);
    }

    public Optional<Account> findById(long id) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return findById(c, id);
        }
    }

    public Optional<Account> findById(Connection c, long id) throws SQLException {
        var ps = c.prepareStatement(
                "SELECT id, account_number, customer_id, account_type, balance, currency, status, created_at FROM accounts WHERE id = ?");
        ps.setLong(1, id);
        var rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }
        return Optional.of(RowMappers.account(rs));
    }

    public Optional<Account> findByAccountNumber(String number) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return findByAccountNumber(c, number);
        }
    }

    public Optional<Account> findByAccountNumber(Connection c, String number) throws SQLException {
        var ps = c.prepareStatement(
                "SELECT id, account_number, customer_id, account_type, balance, currency, status, created_at FROM accounts WHERE account_number = ?");
        ps.setString(1, number.trim());
        var rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }
        return Optional.of(RowMappers.account(rs));
    }

    public List<Account> findByCustomerId(long customerId) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(
                     "SELECT id, account_number, customer_id, account_type, balance, currency, status, created_at FROM accounts WHERE customer_id = ? ORDER BY id")) {
            ps.setLong(1, customerId);
            var rs = ps.executeQuery();
            List<Account> list = new ArrayList<>();
            while (rs.next()) {
                list.add(RowMappers.account(rs));
            }
            return list;
        }
    }

    public List<Account> findAll() throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(
                     "SELECT id, account_number, customer_id, account_type, balance, currency, status, created_at FROM accounts ORDER BY id");
             var rs = ps.executeQuery()) {
            List<Account> list = new ArrayList<>();
            while (rs.next()) {
                list.add(RowMappers.account(rs));
            }
            return list;
        }
    }

    public List<Account> searchByAccountNumber(String part) throws SQLException {
        String p = part == null ? "" : part.trim();
        if (p.isEmpty()) {
            return findAll();
        }
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(
                     "SELECT id, account_number, customer_id, account_type, balance, currency, status, created_at FROM accounts WHERE account_number LIKE ? ORDER BY id")) {
            ps.setString(1, "%" + p + "%");
            var rs = ps.executeQuery();
            List<Account> list = new ArrayList<>();
            while (rs.next()) {
                list.add(RowMappers.account(rs));
            }
            return list;
        }
    }

    public void updateBalance(Connection c, long accountId, BigDecimal newBalance) throws SQLException {
        var ps = c.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?");
        ps.setString(1, newBalance.toPlainString());
        ps.setLong(2, accountId);
        if (ps.executeUpdate() != 1) {
            throw new SQLException("Balance update expected 1 row");
        }
    }

    public void updateStatus(long accountId, AccountStatus status) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("UPDATE accounts SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(Connection c, long accountId, AccountStatus status) throws SQLException {
        var ps = c.prepareStatement("UPDATE accounts SET status = ? WHERE id = ?");
        ps.setString(1, status.name());
        ps.setLong(2, accountId);
        ps.executeUpdate();
    }
}
