package com.adventure.book.api.controller;

import com.adventure.book.api.model.*;
import com.adventure.book.api.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/players")
    public ResponseEntity<Player> createPlayer(@RequestParam String name) {
        return ResponseEntity.ok(gameService.createPlayer(name));
    }

    @PostMapping("/players/{playerId}/books/{bookTitle}")
    public ResponseEntity<SectionResponse> startGame(
            @PathVariable UUID playerId,
            @PathVariable String bookTitle) {
        return ResponseEntity.ok(gameService.startGame(playerId, bookTitle));
    }

    @PostMapping("/players/{playerId}/books/{bookTitle}/choices")
    public ResponseEntity<SectionResponse> makeChoice(
            @PathVariable UUID playerId,
            @PathVariable String bookTitle,
            @RequestParam int optionIndex) {
        return ResponseEntity.ok(gameService.makeChoice(playerId, bookTitle, optionIndex));
    }

    @GetMapping("/players/{playerId}/books/{bookTitle}/current")
    public ResponseEntity<SectionResponse> getCurrentSection(
            @PathVariable UUID playerId,
            @PathVariable String bookTitle) {
        return ResponseEntity.ok(gameService.getCurrentSection(playerId, bookTitle));
    }

    @GetMapping("/players/{playerId}/books/{bookTitle}/progress")
    public ResponseEntity<PlayerProgress> getProgress(
            @PathVariable UUID playerId,
            @PathVariable String bookTitle) {
        return ResponseEntity.ok(gameService.getProgress(playerId, bookTitle));
    }
}
