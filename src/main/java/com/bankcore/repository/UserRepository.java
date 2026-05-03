package com.bankcore.repository;

import com.bankcore.model.Role;
import com.bankcore.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {

    public boolean existsByUsername(String username) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?")) {
            ps.setString(1, username.trim());
            var rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return findByUsername(c, username);
        }
    }

    public Optional<User> findByUsername(Connection c, String username) throws SQLException {
        var ps = c.prepareStatement("SELECT id, username, password_hash, role, customer_id FROM users WHERE username = ?");
        ps.setString(1, username.trim());
        var rs = ps.executeQuery();
        if (!rs.next()) {
            return Optional.empty();
        }
        return Optional.of(RowMappers.user(rs));
    }

    public long insert(Connection c, String username, String passwordHash, Role role, Long customerId) throws SQLException {
        var ps = c.prepareStatement(
                "INSERT INTO users (username, password_hash, role, customer_id) VALUES (?, ?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS);
        ps.setString(1, username);
        ps.setString(2, passwordHash);
        ps.setString(3, role.name());
        if (customerId == null) {
            ps.setNull(4, java.sql.Types.INTEGER);
        } else {
            ps.setLong(4, customerId);
        }
        ps.executeUpdate();
        var keys = ps.getGeneratedKeys();
        keys.next();
        return keys.getLong(1);
    }
}
