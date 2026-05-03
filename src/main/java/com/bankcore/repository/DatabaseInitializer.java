package com.bankcore.repository;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    public static final String DEFAULT_ADMIN_USER = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    public void initialize() throws SQLException {
        try (Connection c = Database.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        phone TEXT NOT NULL,
                        national_id TEXT NOT NULL UNIQUE,
                        created_at TEXT NOT NULL,
                        status TEXT NOT NULL
                    )
                    """);
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL,
                        customer_id INTEGER,
                        FOREIGN KEY (customer_id) REFERENCES customers(id)
                    )
                    """);
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        account_number TEXT NOT NULL UNIQUE,
                        customer_id INTEGER NOT NULL,
                        account_type TEXT NOT NULL,
                        balance TEXT NOT NULL,
                        currency TEXT NOT NULL,
                        status TEXT NOT NULL,
                        created_at TEXT NOT NULL,
                        FOREIGN KEY (customer_id) REFERENCES customers(id)
                    )
                    """);
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        transaction_type TEXT NOT NULL,
                        source_account_id INTEGER,
                        target_account_id INTEGER,
                        amount TEXT NOT NULL,
                        occurred_at TEXT NOT NULL,
                        description TEXT,
                        status TEXT NOT NULL,
                        FOREIGN KEY (source_account_id) REFERENCES accounts(id),
                        FOREIGN KEY (target_account_id) REFERENCES accounts(id)
                    )
                    """);
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts(customer_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_trx_src ON transactions(source_account_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_trx_tgt ON transactions(target_account_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_trx_time ON transactions(occurred_at)");
            seedAdmin(c);
        }
        log.info("Database ready: {}", Database.getJdbcUrl());
    }

    private void seedAdmin(Connection c) throws SQLException {
        var q = c.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?");
        q.setString(1, DEFAULT_ADMIN_USER);
        var rs = q.executeQuery();
        rs.next();
        if (rs.getInt(1) > 0) {
            return;
        }
        String hash = BCrypt.hashpw(DEFAULT_ADMIN_PASSWORD, BCrypt.gensalt());
        var ins = c.prepareStatement(
                "INSERT INTO users (username, password_hash, role, customer_id) VALUES (?, ?, 'ADMIN', NULL)");
        ins.setString(1, DEFAULT_ADMIN_USER);
        ins.setString(2, hash);
        ins.executeUpdate();
        log.info("Seeded default admin (change password in real use)");
    }
}
