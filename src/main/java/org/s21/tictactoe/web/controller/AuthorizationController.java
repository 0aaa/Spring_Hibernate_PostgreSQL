package org.s21.tictactoe.web.controller;

import org.s21.tictactoe.domain.service.AuthorizationService;
import org.s21.tictactoe.web.mapper.Mapper;
import org.s21.tictactoe.web.model.JwtRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.*;
import org.s21.tictactoe.web.model.SignUpRequestDto;

@RestController
@RequestMapping("/authorization")
public class AuthorizationController {
    private final AuthorizationService service;
    private final Mapper mapper;

    public AuthorizationController(AuthorizationService service) {
        this.service = service;
        mapper = new Mapper();
    }

    @PostMapping("/signIn")
    public ResponseEntity<?> get(@RequestBody JwtRequestDto loginPassword) {
        var res = service.authorize(mapper.jwtRequestToDomain(loginPassword));
        if (res == null)
            throw new AuthenticationServiceException("Wrong login or password.");
        return ResponseEntity.ok(mapper.jwtResponseToWeb(res));
    }

    @PostMapping("/signUp")
    public ResponseEntity<?> post(@RequestBody SignUpRequestDto signUpRequest) {
        service.signUp(mapper.signUpToDomain(signUpRequest));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/updateAccessToken")
    public ResponseEntity<?> updateAccessToken(@RequestBody String refreshToken) {
        return ResponseEntity.ok(mapper.jwtResponseToWeb(service.refreshAccessToken(
                mapper.refreshJwtRequestToDomain(refreshToken))));
    }

    @PutMapping("/updateRefreshToken")
    public ResponseEntity<?> updateRefreshToken(@RequestBody String refreshToken) {
        return ResponseEntity.ok(mapper.jwtResponseToWeb(service.refreshRefreshToken(
                mapper.refreshJwtRequestToDomain(refreshToken))));
    }
}