package org.s21.tictactoe.datasource.mapper;

import org.s21.tictactoe.datasource.model.*;
import org.s21.tictactoe.domain.model.*;
import org.s21.tictactoe.domain.model.UserRole;
import tools.jackson.databind.ObjectMapper;

public class Mapper {
    private final ObjectMapper mapper;

    public Mapper() {
        mapper = new ObjectMapper();
    }

    public Game gameToDomain(GameEntity gameEntity) {
        return new Game(gameEntity.getId(), mapper.readValue(gameEntity.getBoard(), int[][].class),
                gameEntity.getState(), userToDomain(gameEntity.getX()), userToDomain(gameEntity.getO()));
    }

    public GameEntity gameToDatasource(Game game) {
        return new GameEntity(game.getUuid(), mapper.writeValueAsString(game.getBoard()), game.getState(),
                userToDatasource(game.getX()), userToDatasource(game.getO()));
    }

    public User userToDomain(UserEntity userEntity) {
        return userEntity == null ? null : new User(userEntity.getId(), userEntity.getLogin(),
                userEntity.getRoles().stream().map(this::roleToDomain).toList());
    }

    public UserEntity userToDatasource(User user) {
        return user == null ? null : new UserEntity(user.getUuid(), user.getLogin(), user.getPassword(),
                user.getRoles().stream().map(this::roleToDatasource).toList());
    }

    public Role roleToDomain(RoleEntity role) {
        return new Role(role.getId(), UserRole.valueOf(role.getRole().name()));
    }

    public RoleEntity roleToDatasource(Role role) {
        return new RoleEntity(role.uuid(), org.s21.tictactoe.datasource.model.UserRole.valueOf(role.role().name()));
    }

    public RefreshToken refreshTokenToDomain(RefreshTokenEntity refreshToken) {
        return new RefreshToken(userToDomain(refreshToken.getUser()), refreshToken.getRefreshToken());
    }

    public RefreshTokenEntity refreshTokenToDatasource(RefreshToken refreshToken) {
        return new RefreshTokenEntity(userToDatasource(refreshToken.getUser()), refreshToken.getRefreshToken());
    }

    public Win winToDomain(User user, float ratio) {
        return new Win(user, ratio);
    }
}