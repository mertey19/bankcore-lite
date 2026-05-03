package com.bankcore.service;

import com.bankcore.exception.AuthenticationException;
import com.bankcore.repository.DatabaseInitializer;
import com.bankcore.repository.UserRepository;
import com.bankcore.testutil.TestDatabaseExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestDatabaseExtension.class)
class AuthServiceTest {

    private final UserRepository users = new UserRepository();
    private final AuthService auth = new AuthService(users);

    @Test
    void adminLoginWorks() throws Exception {
        var r = auth.login(DatabaseInitializer.DEFAULT_ADMIN_USER, DatabaseInitializer.DEFAULT_ADMIN_PASSWORD);
        assertNotNull(r.user().getId());
        assertTrue(AuthService.verifyPassword(DatabaseInitializer.DEFAULT_ADMIN_PASSWORD, r.user().getPasswordHash()));
    }

    @Test
    void wrongPasswordFails() {
        assertThrows(AuthenticationException.class, () ->
                auth.login(DatabaseInitializer.DEFAULT_ADMIN_USER, "bad"));
    }

    @Test
    void bcryptProducesNonPlainHash() {
        String h = AuthService.hashPassword("x");
        assertNotEquals("x", h);
        assertTrue(h.length() > 15);
    }
}
