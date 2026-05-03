package com.bankcore.repository;

import com.bankcore.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public long insert(Connection c, Customer customer) throws SQLException {
        var ps = c.prepareStatement("""
                        INSERT INTO customers (first_name, last_name, email, phone, national_id, created_at, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                PreparedStatement.RETURN_GENERATED_KEYS);
        ps.setString(1, customer.getFirstName().trim());
        ps.setString(2, customer.getLastName().trim());
        ps.setString(3, customer.getEmail().trim().toLowerCase());
        ps.setString(4, customer.getPhone().trim());
        ps.setString(5, customer.getNationalId().trim());
        ps.setString(6, customer.getCreatedAt().format(ISO));
        ps.setString(7, customer.getStatus().name());
        ps.executeUpdate();
        var keys = ps.getGeneratedKeys();
        keys.next();
        return keys.getLong(1);
    }

    public Optional<Customer> findById(long id) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return findById(c, id);
        }
    }

    public Optional<Customer> findById(Connection c, long id) throws SQLException {
        var ps = c.prepareStatement(
                "SELECT id, first_name, last_name, email, phone, national_id, created_at, status FROM customers WHERE id = ?");
        ps.setLong(1, id);
        var rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }
        return Optional.of(RowMappers.customer(rs));
    }

    public List<Customer> findAll() throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(
                     "SELECT id, first_name, last_name, email, phone, national_id, created_at, status FROM customers ORDER BY id");
             var rs = ps.executeQuery()) {
            List<Customer> list = new ArrayList<>();
            while (rs.next()) {
                list.add(RowMappers.customer(rs));
            }
            return list;
        }
    }

    public List<Customer> search(String raw) throws SQLException {
        String q = raw == null ? "" : raw.trim();
        if (q.isEmpty()) {
            return findAll();
        }
        try (Connection c = Database.getConnection()) {
            try {
                long id = Long.parseLong(q);
                var opt = findById(c, id);
                if (opt.isPresent()) {
                    List<Customer> one = new ArrayList<>();
                    one.add(opt.get());
                    return one;
                }
            } catch (NumberFormatException ignored) {
            }
            var ps = c.prepareStatement("""
                    SELECT id, first_name, last_name, email, phone, national_id, created_at, status FROM customers
                    WHERE LOWER(first_name) LIKE LOWER(?) OR LOWER(last_name) LIKE LOWER(?)
                       OR LOWER(email) LIKE LOWER(?) OR national_id LIKE ? OR phone LIKE ?
                    ORDER BY id
                    """);
            String like = "%" + q + "%";
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, like);
            }
            var rs = ps.executeQuery();
            List<Customer> list = new ArrayList<>();
            while (rs.next()) {
                list.add(RowMappers.customer(rs));
            }
            return list;
        }
    }

    public void update(Connection c, Customer customer) throws SQLException {
        var ps = c.prepareStatement("""
                UPDATE customers SET first_name=?, last_name=?, email=?, phone=?, national_id=?, status=? WHERE id=?
                """);
        ps.setString(1, customer.getFirstName().trim());
        ps.setString(2, customer.getLastName().trim());
        ps.setString(3, customer.getEmail().trim().toLowerCase());
        ps.setString(4, customer.getPhone().trim());
        ps.setString(5, customer.getNationalId().trim());
        ps.setString(6, customer.getStatus().name());
        ps.setLong(7, customer.getId());
        ps.executeUpdate();
    }

    public boolean existsEmail(String email) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM customers WHERE email = ?")) {
            ps.setString(1, email.trim().toLowerCase());
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public boolean existsNationalId(String nationalId) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM customers WHERE national_id = ?")) {
            ps.setString(1, nationalId.trim());
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public boolean existsEmailExcept(long excludeId, String email) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM customers WHERE email = ? AND id <> ?")) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setLong(2, excludeId);
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public boolean existsNationalIdExcept(long excludeId, String nationalId) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM customers WHERE national_id = ? AND id <> ?")) {
            ps.setString(1, nationalId.trim());
            ps.setLong(2, excludeId);
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }
}
