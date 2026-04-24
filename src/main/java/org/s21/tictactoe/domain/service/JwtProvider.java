package org.s21.tictactoe.domain.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.s21.tictactoe.domain.model.Role;
import org.s21.tictactoe.domain.model.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

public class JwtProvider {
    private final SecretKey key;

    public JwtProvider(SecretKey key) {
        this.key = key;
    }

    public String getAccessToken(User user) {
        return Jwts.builder().subject(user.getLogin())
                .expiration(Date.from(Instant.now().plusSeconds(900)))
                .claim("uuid", user.getUuid())
                .claim("roles", user.getRoles().stream().map(Role::getAuthority).toArray())
                .signWith(key).compact();
    }

    public String getRefreshToken(User user) {
        return Jwts.builder().subject(user.getLogin())
                .expiration(Date.from(Instant.now().plusSeconds(604800)))// 1 week.
                .claim("uuid", user.getUuid()).signWith(key).compact();
    }

    public boolean validateAccessToken(String token) {
        var claims = retrieveClaims(token);
        return claims != null && claims.getPayload().getExpiration().toInstant().isAfter(Instant.now());
    }

    public boolean validateRefreshToken(String token) {
        var claims = retrieveClaims(token);
        return claims != null && claims.getPayload().getExpiration().toInstant().isAfter(Instant.now());
    }

    public Jws<Claims> retrieveClaims(String token) {
        try {
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        } catch (JwtException e) {
            return null;
        }
    }
}