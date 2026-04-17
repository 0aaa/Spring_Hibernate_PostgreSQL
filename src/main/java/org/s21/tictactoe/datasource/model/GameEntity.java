package org.s21.tictactoe.datasource.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "games")
public class GameEntity {
    private final Instant creationTime;
    private final String state;// Waiting for players, Turn of the player with the UUID, Draw, Win by the player with the UUID.
    @Id
    private UUID id;
    @ManyToOne
    private UserEntity x;
    @ManyToOne
    private UserEntity o;
    private String board;

    public GameEntity() {
        creationTime = Instant.now();
        state = "Waiting for players";
    }

    public GameEntity(UUID uuid, String board, String state, UserEntity x, UserEntity o) {
        this.id = uuid;
        creationTime = Instant.now();
        this.board = board;
        this.state = state;
        this.x = x;
        this.o = o;
    }

    public UUID getId() {
        return id;
    }

    public String getBoard() {
        return board;
    }

    public String getState() {
        return state;
    }

    public UserEntity getX() {
        return x;
    }

    public UserEntity getO() {
        return o;
    }
}