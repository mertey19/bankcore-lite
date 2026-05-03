package com.bankcore.repository;

import com.bankcore.dto.TransactionFilter;
import com.bankcore.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransactionRepository {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public long insert(Connection c, com.bankcore.model.Transaction t) throws SQLException {
        var ps = c.prepareStatement("""
                        INSERT INTO transactions (transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                PreparedStatement.RETURN_GENERATED_KEYS);
        ps.setString(1, t.getTransactionType().name());
        if (t.getSourceAccountId() == null) {
            ps.setNull(2, java.sql.Types.INTEGER);
        } else {
            ps.setLong(2, t.getSourceAccountId());
        }
        if (t.getTargetAccountId() == null) {
            ps.setNull(3, java.sql.Types.INTEGER);
        } else {
            ps.setLong(3, t.getTargetAccountId());
        }
        ps.setString(4, t.getAmount().toPlainString());
        ps.setString(5, t.getOccurredAt().format(ISO));
        ps.setString(6, t.getDescription());
        ps.setString(7, t.getStatus().name());
        ps.executeUpdate();
        var keys = ps.getGeneratedKeys();
        keys.next();
        return keys.getLong(1);
    }

    public List<com.bankcore.model.Transaction> findAll() throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(
                     "SELECT id, transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status FROM transactions ORDER BY occurred_at DESC");
             var rs = ps.executeQuery()) {
            return map(rs);
        }
    }

    public List<com.bankcore.model.Transaction> findForAccount(long accountId) throws SQLException {
        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement("""
                     SELECT id, transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status FROM transactions
                     WHERE source_account_id = ? OR target_account_id = ?
                     ORDER BY occurred_at DESC
                     """)) {
            ps.setLong(1, accountId);
            ps.setLong(2, accountId);
            var rs = ps.executeQuery();
            return map(rs);
        }
    }

    public List<com.bankcore.model.Transaction> findForAccountFiltered(long accountId, LocalDate from, LocalDate to,
                                                                       com.bankcore.model.TransactionType type)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status FROM transactions
                WHERE (source_account_id = ? OR target_account_id = ?)
                """);
        List<Object> params = new ArrayList<>();
        params.add(accountId);
        params.add(accountId);
        if (from != null) {
            sql.append(" AND occurred_at >= ?");
            params.add(from.atStartOfDay().format(ISO));
        }
        if (to != null) {
            sql.append(" AND occurred_at <= ?");
            params.add(to.atTime(LocalTime.MAX).format(ISO));
        }
        if (type != null) {
            sql.append(" AND transaction_type = ?");
            params.add(type.name());
        }
        sql.append(" ORDER BY occurred_at DESC");

        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            var rs = ps.executeQuery();
            return map(rs);
        }
    }

    public List<com.bankcore.model.Transaction> findFiltered(TransactionFilter f) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status FROM transactions
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (f.accountId() != null) {
            sql.append(" AND (source_account_id = ? OR target_account_id = ?)");
            params.add(f.accountId());
            params.add(f.accountId());
        }
        if (f.fromDate() != null) {
            sql.append(" AND occurred_at >= ?");
            params.add(f.fromDate().atStartOfDay().format(ISO));
        }
        if (f.toDate() != null) {
            sql.append(" AND occurred_at <= ?");
            params.add(f.toDate().atTime(LocalTime.MAX).format(ISO));
        }
        if (f.type() != null) {
            sql.append(" AND transaction_type = ?");
            params.add(f.type().name());
        }
        sql.append(" ORDER BY occurred_at DESC");

        try (Connection c = Database.getConnection();
             var ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            var rs = ps.executeQuery();
            return map(rs);
        }
    }

    public BigDecimal computeBalanceBefore(Connection c, long accountId, LocalDateTime beforeExclusive)
            throws SQLException {
        var ps = c.prepareStatement("""
                SELECT transaction_type, source_account_id, target_account_id, amount FROM transactions
                WHERE status = 'SUCCESS' AND occurred_at < ? AND (source_account_id = ? OR target_account_id = ?)
                """);
        ps.setString(1, beforeExclusive.format(ISO));
        ps.setLong(2, accountId);
        ps.setLong(3, accountId);
        var rs = ps.executeQuery();
        BigDecimal bal = BigDecimal.ZERO;
        while (rs.next()) {
            TransactionType tt = TransactionType.valueOf(rs.getString("transaction_type"));
            BigDecimal amt = new BigDecimal(rs.getString("amount"));
            Long src = rs.getObject("source_account_id") != null ? rs.getLong("source_account_id") : null;
            Long tgt = rs.getObject("target_account_id") != null ? rs.getLong("target_account_id") : null;
            if (tt == TransactionType.DEPOSIT && Objects.equals(tgt, accountId)) {
                bal = bal.add(amt);
            } else if (tt == TransactionType.WITHDRAW && Objects.equals(src, accountId)) {
                bal = bal.subtract(amt);
            } else if (tt == TransactionType.TRANSFER_IN && Objects.equals(tgt, accountId)) {
                bal = bal.add(amt);
            } else if (tt == TransactionType.TRANSFER_OUT && Objects.equals(src, accountId)) {
                bal = bal.subtract(amt);
            }
        }
        return bal;
    }

    public List<com.bankcore.model.Transaction> findForAccountInRange(Connection c, long accountId,
                                                                       LocalDateTime fromInc, LocalDateTime toInc)
            throws SQLException {
        var ps = c.prepareStatement("""
                SELECT id, transaction_type, source_account_id, target_account_id, amount, occurred_at, description, status FROM transactions
                WHERE status = 'SUCCESS' AND occurred_at >= ? AND occurred_at <= ?
                  AND (source_account_id = ? OR target_account_id = ?)
                ORDER BY occurred_at ASC
                """);
        ps.setString(1, fromInc.format(ISO));
        ps.setString(2, toInc.format(ISO));
        ps.setLong(3, accountId);
        ps.setLong(4, accountId);
        var rs = ps.executeQuery();
        return map(rs);
    }

    private static List<com.bankcore.model.Transaction> map(ResultSet rs) throws SQLException {
        List<com.bankcore.model.Transaction> list = new ArrayList<>();
        while (rs.next()) {
            list.add(RowMappers.transaction(rs));
        }
        return list;
    }
}
