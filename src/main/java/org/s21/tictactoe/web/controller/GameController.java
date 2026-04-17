package org.s21.tictactoe.web.controller;

import jakarta.servlet.ServletRequest;
import org.s21.tictactoe.domain.service.DomainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.s21.tictactoe.web.mapper.Mapper;

import java.util.UUID;

@RestController
@RequestMapping("/game")
public class GameController {
    private final DomainService service;
    private final Mapper mapper;

    public GameController(DomainService service) {
        this.service = service;
        mapper = new Mapper();
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<?> getById(@PathVariable(name = "uuid") String uuid) {
        return ResponseEntity.ok(mapper.gameToWeb(service.getGame(UUID.fromString(uuid))));
    }

    @GetMapping("/games")
    public ResponseEntity<?> getAvailable(ServletRequest request) {
        return ResponseEntity.ok(service.getAvailable(UUID.fromString(request.getAttribute("userId").toString()))
                .stream().map(mapper::gameToWeb));
    }

    @GetMapping("/completed")
    public ResponseEntity<?> getCompleted(ServletRequest request) {
        return ResponseEntity.ok(service.getCompleted(UUID.fromString(request.getAttribute("userId").toString()))
                .stream().map(mapper::gameToWeb));
    }

    @GetMapping("/nBestPlayers/{n}")
    public ResponseEntity<?> getNbestPlayers(@PathVariable(name = "n") int n) {
        return ResponseEntity.ok(service.getNBestPlayers(n).stream().map(mapper::winToWeb).toList());
    }

    @PostMapping("/newGame")
    public ResponseEntity<?> post(@RequestBody boolean isHuman) {
        return ResponseEntity.ok(service.createGame(isHuman));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<?> put(@PathVariable(name = "uuid") String uuid, ServletRequest request,
                                 @RequestBody int move) {
        String msg = switch (service.checkBoard(UUID.fromString(uuid),
                (UUID)request.getAttribute("userId"), move % 10, move / 10)) {
            case 1 -> "Error: game not found.";
            case 2 -> "Error: game is over.";
            case 3 -> "Error: waiting for player.";
            case 4 -> "Error: wrong player.";
            case 5 -> "Error: out of range.";
            case 6 -> "Error: invalid update.";
            default -> "";
        };
        if (msg.startsWith("Error: "))
            throw new IllegalArgumentException(msg);
        service.setState(UUID.fromString(uuid));
        return ResponseEntity.ok(mapper.gameToWeb(service.getNextMove(UUID.fromString(uuid))).board());
    }

    @PutMapping("/join/{uuid}")
    public ResponseEntity<?> put(@PathVariable(name = "uuid") String gameId, @RequestBody String userId) {
        service.join(UUID.fromString(gameId), UUID.fromString(userId));
        return ResponseEntity.ok().build();
    }
}