package com.bankcore.app;

import com.bankcore.model.User;

import java.util.Optional;

public final class SessionContext {

    private static User current;

    private SessionContext() {
    }

    public static void setCurrentUser(User u) {
        current = u;
    }

    public static Optional<User> getCurrentUser() {
        return Optional.ofNullable(current);
    }

    public static void clear() {
        current = null;
    }
}
