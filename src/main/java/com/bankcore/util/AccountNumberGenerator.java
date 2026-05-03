package com.bankcore.util;

import com.bankcore.repository.AccountRepository;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

public class AccountNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int LEN = 10;

    private final AccountRepository accountRepository;

    public AccountNumberGenerator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String nextUnique() throws java.sql.SQLException {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String n = randomDigits();
            if (!seen.add(n)) {
                continue;
            }
            if (!accountRepository.existsByAccountNumber(n)) {
                return n;
            }
        }
        throw new IllegalStateException("Could not allocate unique account number");
    }

    private static String randomDigits() {
        StringBuilder sb = new StringBuilder(LEN);
        sb.append(1 + RANDOM.nextInt(9));
        for (int i = 1; i < LEN; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
