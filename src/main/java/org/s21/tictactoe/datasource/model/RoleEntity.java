package org.s21.tictactoe.datasource.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.s21.tictactoe.domain.model.UserRole;

import java.util.UUID;

@Entity
@Table(name = "roles")
public class RoleEntity {
    @Id
    @GeneratedValue
    private UUID id;
    private UserRole role;

    public RoleEntity() {
    }

    public RoleEntity(UserRole role) {
        this.role = role;
    }

    public RoleEntity(UUID uuid, UserRole role) {
        id = uuid;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public UserRole getRole() {
        return role;
    }
}