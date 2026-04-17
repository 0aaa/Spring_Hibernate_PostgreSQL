package org.s21.tictactoe.web.model;

import java.util.UUID;

public record GameDto(UUID uuid, char[][] board, String state, UserDto x, UserDto o) {
}