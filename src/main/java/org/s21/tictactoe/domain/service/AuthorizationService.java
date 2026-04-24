package org.s21.tictactoe.domain.service;

import io.jsonwebtoken.Claims;
import org.s21.tictactoe.datasource.mapper.Mapper;
import org.s21.tictactoe.datasource.repository.RefreshTokenRepository;
import org.s21.tictactoe.domain.model.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.stream.StreamSupport;

public class AuthorizationService {
    private final UserService userService;
    private final JwtProvider jwtProvider;
    private final Mapper mapper;
    @Autowired
    private RefreshTokenRepository tokenRepository;

    public AuthorizationService(UserService userService, JwtProvider jwtProvider) {
        this.userService = userService;
        this.jwtProvider = jwtProvider;
        mapper = new Mapper();
    }

    public void signUp(SignUpRequest signUpRequest) {
        userService.signUp(signUpRequest);
    }

    public JwtResponse authorize(JwtRequest header) {
        var user = userService.signIn(header);
        if (user != null) {
            var accessToken = jwtProvider.getAccessToken(user);
            var refreshToken = jwtProvider.getRefreshToken(user);
            tokenRepository.save(mapper.refreshTokenToDatasource(new RefreshToken(user, refreshToken)));
            return new JwtResponse(accessToken, refreshToken);
        }
        return null;
    }

    public JwtResponse refreshAccessToken(RefreshJwtRequest refreshJwtRequest) {
        var originalRefreshToken = getRefreshToken(refreshJwtRequest.refreshToken());
        return originalRefreshToken == null ? null :
                new JwtResponse(jwtProvider.getAccessToken(originalRefreshToken.getUser()),
                        updateRefreshToken(originalRefreshToken));
    }

    public JwtResponse refreshRefreshToken(RefreshJwtRequest refreshJwtRequest) {
        var originalToken = getRefreshToken(refreshJwtRequest.refreshToken());
        return originalToken == null ? null : new JwtResponse("", updateRefreshToken(originalToken));
    }

    private RefreshToken getRefreshToken(String refreshToken) {
        if (!jwtProvider.validateRefreshToken(refreshToken))
            return null;
        var originalToken = StreamSupport.stream(tokenRepository.findAll().spliterator(), false)
                .filter(r -> r.getRefreshToken().equals(refreshToken)).findFirst().orElse(null);
        return originalToken == null ? null : mapper.refreshTokenToDomain(originalToken);
    }

    private String updateRefreshToken(RefreshToken originalToken) {
        var updatedTokenStr = jwtProvider.getRefreshToken(originalToken.getUser());
        originalToken.setRefreshToken(updatedTokenStr);
        tokenRepository.save(mapper.refreshTokenToDatasource(originalToken));
        return updatedTokenStr;
    }

    public JwtAuthentication getJwtAuthentication(Claims claims) {
        return new JwtUtil().getAuthentication(claims);
    }
}