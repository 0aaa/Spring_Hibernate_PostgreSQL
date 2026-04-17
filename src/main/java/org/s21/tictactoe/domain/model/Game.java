package org.s21.tictactoe.domain.model;

import org.s21.tictactoe.domain.service.DomainService;

import java.util.UUID;

public class Game {
    private final UUID uuid;
    private final int[][] board;
    private String state;
    private User x;
    private User o;

    public Game() {
        this.uuid = UUID.randomUUID();
        board = new int[DomainService.DIM][DomainService.DIM];
        state = "Waiting for players";
    }

    public Game(UUID uuid, int[][] board, String state, User x, User o) {
        this.uuid = uuid;
        this.board = board;
        this.state = state;
        this.x = x;
        this.o = o;
    }

    public UUID getUuid() {
        return uuid;
    }

    public int[][] getBoard() {
        return board;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public User getX() {
        return x;
    }

    public void setX(User x) {
        this.x = x;
    }

    public User getO() {
        return o;
    }

    public void setO(User o) {
        this.o = o;
    }
}