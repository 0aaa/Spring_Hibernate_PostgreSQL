package org.s21.tictactoe.web.controller;

import jakarta.servlet.ServletRequest;
import org.s21.tictactoe.domain.service.UserService;
import org.s21.tictactoe.web.mapper.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService service;
    private final Mapper mapper;

    public UserController(UserService userService) {
        this.service = userService;
        mapper = new Mapper();
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<?> get(@PathVariable(name = "uuid") String uuid) {
        return ResponseEntity.ok(mapper.userToWeb(service.getUser(UUID.fromString(uuid))));
    }

    @GetMapping
    public ResponseEntity<?> get(ServletRequest request) {
        return ResponseEntity.ok(mapper.userToWeb(service.getUser(
                UUID.fromString(request.getAttribute("userId").toString()))));
    }
}