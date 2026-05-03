package com.bankcore.dto;

import com.bankcore.model.Role;
import com.bankcore.model.User;

public record LoginResult(User user, Role role) {
}
