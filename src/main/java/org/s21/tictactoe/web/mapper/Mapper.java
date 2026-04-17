package org.s21.tictactoe.web.mapper;

import org.s21.tictactoe.domain.model.*;
import org.s21.tictactoe.domain.service.DomainService;
import org.s21.tictactoe.web.model.*;

public class Mapper {
    public GameDto gameToWeb(Game game) {
        var board = new char[DomainService.DIM][DomainService.DIM];
        for (int i = 0, j; i < DomainService.DIM; i++)
            for (j = 0; j < DomainService.DIM; j++)
                switch (game.getBoard()[i][j]) {
                    case -1:
                        board[i][j] = 'O';
                        break;
                    case 0:
                        board[i][j] = ' ';
                        break;
                    case 1:
                        board[i][j] = 'X';
                }
        return new GameDto(game.getUuid(), board, game.getState(), userToWeb(game.getX()), userToWeb(game.getO()));
    }
    
    public UserDto userToWeb(User game) {
        return game == null ? null : new UserDto(game.getUuid(), game.getLogin(),
                game.getRoles().stream().map(r -> r.role().toString()).toArray(String[]::new));
    }

    public SignUpRequest signUpToDomain(SignUpRequestDto game) {
        return new SignUpRequest(game.login(), game.password());
    }

    public JwtRequest jwtRequestToDomain(JwtRequestDto jwtRequest) {
        return new JwtRequest(jwtRequest.login(), jwtRequest.password());
    }

    public JwtResponseDto jwtResponseToWeb(JwtResponse jwtResponse) {
        return new JwtResponseDto(jwtResponse.accessToken(), jwtResponse.refreshToken());
    }

    public RefreshJwtRequest refreshJwtRequestToDomain(String refreshToken) {
        return new RefreshJwtRequest(refreshToken);
    }

    public WinDto winToWeb(Win win) {
        return new WinDto(userToWeb(win.user()), win.ratio());
    }
}