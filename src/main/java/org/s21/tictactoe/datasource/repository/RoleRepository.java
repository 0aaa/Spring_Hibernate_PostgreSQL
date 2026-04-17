package org.s21.tictactoe.datasource.repository;

import org.s21.tictactoe.datasource.model.RoleEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface RoleRepository extends CrudRepository<RoleEntity, UUID> {
}