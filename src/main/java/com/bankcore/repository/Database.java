package com.bankcore.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    private static final Logger log = LoggerFactory.getLogger(Database.class);

    private static String jdbcUrl = initUrl();

    private Database() {
    }

    private static String initUrl() {
        String p = System.getProperty("bankcore.db.url");
        if (p != null && !p.isBlank()) {
            return p;
        }
        return "jdbc:sqlite:" + Path.of("data", "bankcore.db").toAbsolutePath();
    }

    public static void setJdbcUrlForTests(String url) {
        jdbcUrl = url;
    }

    public static void resetJdbcUrlToDefault() {
        jdbcUrl = "jdbc:sqlite:" + Path.of("data", "bankcore.db").toAbsolutePath();
    }

    public static String getJdbcUrl() {
        return jdbcUrl;
    }

    public static Connection getConnection() throws SQLException {
        ensureDirs();
        Connection c = DriverManager.getConnection(jdbcUrl);
        try (var st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    private static void ensureDirs() {
        try {
            if (jdbcUrl.contains(":memory:")) {
                return;
            }
            String path = jdbcUrl.replace("jdbc:sqlite:", "");
            if (path.isBlank()) {
                return;
            }
            Path p = Path.of(path);
            if (p.getParent() != null) {
                Files.createDirectories(p.getParent());
            }
        } catch (IOException e) {
            log.error("Failed to create database parent directory", e);
        }
    }

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            log.error("SQLite driver missing", e);
        }
    }
}
