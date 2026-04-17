package org.s21.tictactoe.datasource.model;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    private final UUID id;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<RoleEntity> roles;
    @Column(unique = true)
    private String login;
    private String password;

    public UserEntity() {
        id = UUID.randomUUID();
    }

    public UserEntity(UUID uuid, String login, String password, List<RoleEntity> roles) {
        id = uuid;
        this.login = login;
        this.password = password;
        this.roles = roles;
    }

    public UUID getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public List<RoleEntity> getRoles() {
        return roles;
    }
}