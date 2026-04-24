package org.s21.tictactoe.domain.model;

import io.jsonwebtoken.Claims;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class JwtAuthentication implements Authentication {
    private final Claims claims;
    private boolean status;

    public JwtAuthentication(Claims claims) {
        this.claims = claims;
        status = true;
    }

    @Override
    @NullMarked
    public Collection<? extends GrantedAuthority> getAuthorities() {
        var roles = new ArrayList<Role>();
        var claim = claims.get("roles", List.class);
        for (Object o : claim)
            if (o instanceof Role)
                roles.add((Role) o);
        return roles;
    }

    @Override
    public @Nullable Object getCredentials() {
        return claims.getSubject();
    }

    @Override
    public @Nullable Object getDetails() {
        return claims.getSubject();
    }

    @Override
    public @Nullable Object getPrincipal() {
        return claims.get("uuid");
    }

    @Override
    public boolean isAuthenticated() {
        return status;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        status = isAuthenticated;
    }

    @Override
    public String getName() {
        return claims.get("uuid").toString();
    }
}