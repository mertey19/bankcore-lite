package com.bankcore.testutil;

import com.bankcore.repository.Database;
import com.bankcore.repository.DatabaseInitializer;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.nio.file.Files;
import java.nio.file.Path;

public class TestDatabaseExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        Path t = Files.createTempFile("bankcore-", ".db");
        t.toFile().deleteOnExit();
        Database.setJdbcUrlForTests("jdbc:sqlite:" + t.toAbsolutePath().toString().replace('\\', '/'));
        new DatabaseInitializer().initialize();
    }

    @Override
    public void afterEach(ExtensionContext context) {
        Database.resetJdbcUrlToDefault();
    }
}
