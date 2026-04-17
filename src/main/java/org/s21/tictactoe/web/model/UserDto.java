package org.s21.tictactoe.web.model;

import java.util.UUID;

public record UserDto(UUID uuid, String login, String[] roles) {
}