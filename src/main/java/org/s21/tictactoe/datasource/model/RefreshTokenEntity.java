package org.s21.tictactoe.datasource.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "tokens")
public class RefreshTokenEntity {
    @Id
    private UUID id;
    private String refreshToken;
    @OneToOne
    @MapsId
    private UserEntity user;

    public RefreshTokenEntity() {
    }

    public RefreshTokenEntity(UserEntity user, String refreshToken) {
        id = user.getId();
        this.user = user;
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public UserEntity getUser() {
        return user;
    }
}