package org.s21.tictactoe.domain.model;

public final class JwtResponse {
    private final String accessToken;
    private final String refreshToken;
    private String type;

    public JwtResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        type = "Bearer";
    }

    public String accessToken() {
        return accessToken;
    }

    public String refreshToken() {
        return refreshToken;
    }
}