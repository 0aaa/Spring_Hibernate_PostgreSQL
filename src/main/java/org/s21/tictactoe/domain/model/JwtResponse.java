package org.s21.tictactoe.domain.model;

public record JwtResponse(int type, String accessToken, String refreshToken) {
}