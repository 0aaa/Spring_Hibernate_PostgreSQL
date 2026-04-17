package org.s21.tictactoe.domain.service;

import io.jsonwebtoken.Claims;
import org.s21.tictactoe.domain.model.JwtAuthentication;

public class JwtUtil {
    public JwtAuthentication getAuthentication(Claims claims) {
        return new JwtAuthentication(claims);
    }
}