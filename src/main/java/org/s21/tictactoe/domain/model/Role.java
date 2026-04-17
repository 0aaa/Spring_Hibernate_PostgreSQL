package org.s21.tictactoe.domain.model;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

import java.util.UUID;

public record Role(UUID uuid, UserRole role) implements GrantedAuthority {

    @Override
    public @Nullable String getAuthority() {
        return role.toString();
    }
}