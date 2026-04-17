package org.s21.tictactoe.datasource.repository;

import org.s21.tictactoe.datasource.model.RefreshTokenEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface RefreshTokenRepository extends CrudRepository<RefreshTokenEntity, UUID> {
}