package org.s21.tictactoe.domain.service;

import org.s21.tictactoe.datasource.mapper.Mapper;
import org.s21.tictactoe.datasource.repository.RoleRepository;
import org.s21.tictactoe.datasource.repository.UserRepository;
import org.s21.tictactoe.domain.model.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.ArrayList;
import java.util.Base64;
import java.util.UUID;
import java.util.stream.StreamSupport;

public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final Mapper mapper;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        passwordEncoder = new BCryptPasswordEncoder();
        mapper = new Mapper();
    }

    public User signIn(JwtRequest header) {
        var login = new String(Base64.getDecoder().decode(header.login()));
        var password = new String(Base64.getDecoder().decode(header.password()));
        var user = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .filter(u -> u.getLogin().equals(login) &&
                        passwordEncoder.matches(password, u.getPassword())).findFirst().orElse(null);
        return user == null ? null : mapper.userToDomain(user);
    }

    public User getUser(UUID uuid) {
        var user = userRepository.findById(uuid).orElse(null);
        return user == null ? null : mapper.userToDomain(user);
    }

    public void signUp(SignUpRequest signUpRequest) {
        var roles = new ArrayList<Role>();
        StreamSupport.stream(roleRepository.findAll().spliterator(), false)
                .filter(r -> r.getRole().name().equals(UserRole.USER.name()))
                .findFirst().ifPresent(role -> roles.add(mapper.roleToDomain(role)));
        userRepository.save(mapper.userToDatasource(new User(signUpRequest.login(),
                passwordEncoder.encode(signUpRequest.password()), roles)));
    }
}