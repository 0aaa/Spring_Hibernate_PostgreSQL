package org.s21.tictactoe.domain.service;

import org.s21.tictactoe.datasource.mapper.Mapper;
import org.s21.tictactoe.datasource.repository.GameRepository;
import org.s21.tictactoe.domain.model.Game;
import org.s21.tictactoe.domain.model.Win;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

public class DomainService {
    private final int MAX_SCORE = 10;
    private final GameRepository gameRepository;
    @Autowired
    private UserService userService;
    private final Mapper mapper;
    private final int NOT_OVER = -1000;
    public final static int DIM = 3;
    public final static UUID computerUuid = UUID.fromString("00000000-0000-0000-0000-000000000000");

    public DomainService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
        mapper = new Mapper();
    }

    private static boolean isXTurn(Game game) {
        return Arrays.stream(game.getBoard()).flatMapToInt(Arrays::stream).sum() < 1;
    }

    private int minimax(int[][] board, boolean isMax, int depth) {
        var buff = new int[DIM][DIM];
        int score = isMax ? -MAX_SCORE : MAX_SCORE, bestMove = -1;
        for (int i = 0, j, k, tmp; i < DIM; i++)
            for (j = 0; j < DIM; j++)
                if (board[i][j] == 0) {
                    for (k = 0; k < DIM; k++)
                        buff[k] = Arrays.copyOf(board[k], DIM);
                    buff[i][j] = isMax ? 1 : -1;
                    tmp = isGameOver(buff);
                    if (tmp == NOT_OVER)
                        tmp = minimax(buff, !isMax, depth + 1);

                    if (isMax) {
                        if (tmp - depth > score)
                            score = tmp - depth;
                    } else if (tmp + depth < score) {
                        score = tmp + depth;
                        if (depth == 0)
                            bestMove = i * 10 + j;
                    }
                }
        if (depth == 0) {
            if (bestMove > -1)
                board[bestMove / 10][bestMove % 10] = -1;
            else
                for (int i = 0, j; i < DIM; i++)
                    for (j = 0; j < DIM; j++)
                        if (board[i][j] == 0) {
                            board[i][j] = -1;
                            return 0;
                        }
        }
        return score;
    }

    public void setState(UUID uuid) {
        var game = getGame(uuid);
        if (game != null) {
            switch (isGameOver(game.getBoard())) {
                case 0:
                    game.setState("Draw");
                    break;
                case MAX_SCORE:
                    game.setState("Win by the player with the UUID " + game.getX().getUuid());
                    break;
                case -MAX_SCORE:
                    game.setState("Win by the player with the UUID " + game.getO().getUuid());
                    break;
                default:
                    game.setState("Turn of the player with the UUID " + (isXTurn(game) ||
                                    game.getO().getUuid().equals(computerUuid) ?
                                    game.getX().getUuid() : game.getO().getUuid()));
            }
            gameRepository.save(mapper.gameToDatasource(game));
        }
    }

    public List<Game> getAvailable(UUID userId) {
        return StreamSupport.stream(gameRepository.findAll().spliterator(), false)
                .filter(g -> g.getState().equals("Waiting for players") ||
                    g.getState().equals("Turn of the player with the UUID " + userId.toString()))
                .map(mapper::gameToDomain).toList();
    }

    public UUID createGame(boolean isHuman) {
        var game = new Game();
        if (!isHuman)
            game.setO(userService.getUser(computerUuid));
        return mapper.gameToDomain(gameRepository.save(mapper.gameToDatasource(game))).getUuid();
    }

    public void join(UUID gameId, UUID userId) {
        var game = getGame(gameId);
        if (game != null) {
            var user = userService.getUser(userId);
            if (user != null) {
                if (game.getX() == null && !userId.equals(computerUuid))
                    game.setX(user);
                else
                    game.setO(user);
                gameRepository.save(mapper.gameToDatasource(game));
                if (game.getX() != null && game.getO() != null) {
                    game.setState("Turn of the player with the UUID " + (isXTurn(game) ||
                                    userId.equals(computerUuid) ?
                                    game.getX().getUuid() : game.getO().getUuid()));
                    gameRepository.save(mapper.gameToDatasource(game));
                    getNextMove(gameId);
                }
            }
        }
    }

    public Game getNextMove(UUID uuid) {
        var game = getGame(uuid);
        if (game != null && game.getO().getUuid().equals(computerUuid) && !isXTurn(game)) {
            minimax(game.getBoard(), false, 0);
            gameRepository.save(mapper.gameToDatasource(game));
            setState(uuid);
        }
        return game;
    }

    public int checkBoard(UUID uuid, UUID userId, int x, int y) {
        var game = getGame(uuid);
        if (game == null)
            return 1;
        if (game.getState().equals("Draw") || game.getState().startsWith("Win by the player with the UUID "))
            return 2;
        if (game.getX() == null || game.getO() == null)
            return 3;
        if (!game.getState().equals("Turn of the player with the UUID " + userId.toString()))
            return 4;
        if (x < 0 || x >= DIM || y < 0 || y >= DIM)
            return 5;
        if (game.getBoard()[y][x] != 0)
            return 6;
        game.getBoard()[y][x] = isXTurn(game) ? 1 : -1;
        gameRepository.save(mapper.gameToDatasource(game));
        return 0;
    }

    public int isGameOver(int[][] board) {
        int rightDiagonal = 0, leftDiagonal = 0;
        boolean hasEmpty = false;
        for (int i = 0, hor = 0, vert = 0; i < DIM; i++, hor = 0, vert = 0) {
            rightDiagonal += board[i][i];
            leftDiagonal += board[i][2 - i];
            for (int j = 0; j < DIM; j++) {
                if (!hasEmpty && board[i][j] == 0)
                    hasEmpty = true;
                hor += board[i][j];
                vert += board[j][i];
            }
            if (hor == DIM || vert == DIM)
                return MAX_SCORE;
            if (hor == -DIM || vert == -DIM)
                return -MAX_SCORE;
        }
        if (rightDiagonal == DIM || leftDiagonal == DIM)
            return MAX_SCORE;
        if (rightDiagonal == -DIM || leftDiagonal == -DIM)
            return -MAX_SCORE;
        if (!hasEmpty)
            return 0;
        return NOT_OVER;
    }

    public Game getGame(UUID uuid) {
        var game = gameRepository.findById(uuid).orElse(null);
        return game == null ? null : mapper.gameToDomain(game);
    }

    public List<Game> getCompleted(UUID userId) {
        return gameRepository.getCompleted(userId).stream().map(mapper::gameToDomain).toList();
    }

    public List<Win> getNBestPlayers(int n) {
        return gameRepository.getNBestPlayers(n).stream().map(w ->
                mapper.winToDomain(userService.getUser(w.getUserId()), w.getRatio())).toList();
    }
}