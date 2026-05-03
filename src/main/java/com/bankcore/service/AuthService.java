package com.bankcore.service;

import com.bankcore.dto.LoginResult;
import com.bankcore.exception.AuthenticationException;
import com.bankcore.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResult login(String username, String password) throws AuthenticationException, SQLException {
        if (username == null || username.isBlank()) {
            throw new AuthenticationException("Username is required.");
        }
        if (password == null || password.isEmpty()) {
            throw new AuthenticationException("Password is required.");
        }
        var opt = userRepository.findByUsername(username.trim());
        if (opt.isEmpty()) {
            log.warn("Login failed: unknown user");
            throw new AuthenticationException("Invalid username or password.");
        }
        var user = opt.get();
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            log.warn("Login failed: bad password");
            throw new AuthenticationException("Invalid username or password.");
        }
        log.info("Login ok: {}", username);
        return new LoginResult(user, user.getRole());
    }

    public static String hashPassword(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt());
    }

    public static boolean verifyPassword(String plain, String hash) {
        return BCrypt.checkpw(plain, hash);
    }
}
