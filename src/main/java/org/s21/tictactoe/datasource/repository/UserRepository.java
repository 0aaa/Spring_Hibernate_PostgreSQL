package org.s21.tictactoe.datasource.repository;

import org.s21.tictactoe.datasource.model.UserEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface UserRepository extends CrudRepository<UserEntity, UUID> {}