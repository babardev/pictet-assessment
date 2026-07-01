package com.adventure.book.api.service;

import com.adventure.book.api.exception.*;
import com.adventure.book.api.model.*;
import com.adventure.book.api.repository.BookRepository;
import com.adventure.book.api.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {

    private final BookService bookService;
    private final PlayerRepository playerRepository;

    private static final int INITIAL_HEALTH = 10;

    public Player createPlayer(String name) {
        Player player = Player.builder()
                .id(UUID.randomUUID())
                .name(name)
                .health(INITIAL_HEALTH)
                .alive(true)
                .progress(new HashMap<>())
                .build();
        return playerRepository.save(player);
    }

    public SectionResponse startGame(UUID playerId, String bookTitle) {
        Player player = getPlayer(playerId);
        Book book = bookService.getBookDetails(bookTitle);

        if (!book.isValid()) {
            throw new InvalidBookException("Invalid book: " + bookTitle);
        }

        Section beginSection = book.getSections().stream()
                .filter(s -> s.getType() == SectionType.BEGIN)
                .findFirst()
                .orElseThrow(() -> new InvalidBookException("No beginning found"));

        player.getProgress().put(bookTitle, beginSection.getId());
        playerRepository.save(player);

        return buildSectionResponse(beginSection, player, null);
    }

    public SectionResponse makeChoice(UUID playerId, String bookTitle, int optionIndex) {
        Player player = getPlayer(playerId);
        Book book = bookService.getBookDetails(bookTitle);

        if (!player.isAlive()) {
            throw new GameOverException("Player is dead. Start a new game.");
        }

        Integer currentSectionId = player.getProgress().get(bookTitle);
        if (currentSectionId == null) {
            throw new InvalidBookException("Player has not started this book");
        }

        Section currentSection = book.getSections().stream()
                .filter(s -> Objects.equals(s.getId(),currentSectionId))
                .findFirst()
                .orElseThrow(() -> new InvalidBookException("Current section not found"));

        if (currentSection.getType() == SectionType.END) {
            return SectionResponse.builder()
                    .sectionId(currentSection.getId())
                    .text(currentSection.getText())
                    .type(SectionType.END)
                    .playerHealth(player.getHealth())
                    .playerAlive(player.isAlive())
                    .message("Reached the end of the adventure!")
                    .build();
        }

        if (currentSection.getOptions() == null || optionIndex < 0
                || optionIndex >= currentSection.getOptions().size()) {
            throw new InvalidOptionException("Invalid option index: " + optionIndex);
        }

        Option chosenOption = currentSection.getOptions().get(optionIndex);

        // Apply consequence
        String consequenceText = null;
        if (chosenOption.getConsequence() != null) {
            Consequence consequence = chosenOption.getConsequence();
            int value = Integer.parseInt(consequence.getValue());

            switch (consequence.getType()) {
                case LOSE_HEALTH -> {
                    player.setHealth(player.getHealth() - value);
                    consequenceText = consequence.getText();
                }
                case GAIN_HEALTH -> {
                    player.setHealth(Math.min(INITIAL_HEALTH, player.getHealth() + value));
                    consequenceText = consequence.getText();
                }
            }

            if (player.getHealth() <= 0) {
                player.setHealth(0);
                player.setAlive(false);
                playerRepository.save(player);
                throw new GameOverException("Player died! " + consequence.getText());
            }
        }

        // Move to next section
        Integer nextSectionId = chosenOption.getGotoId();
        Section nextSection = book.getSections().stream()
                .filter(s -> Objects.equals(s.getId(),nextSectionId))
                .findFirst()
                .orElseThrow(() -> new InvalidBookException("Next section not found: " + nextSectionId));

        player.getProgress().put(bookTitle, nextSectionId);
        playerRepository.save(player);

        return buildSectionResponse(nextSection, player, consequenceText);
    }

    public SectionResponse getCurrentSection(UUID playerId, String bookTitle) {
        Player player = getPlayer(playerId);
        Book book = bookService.getBookDetails(bookTitle);

        Integer currentSectionId = player.getProgress().get(bookTitle);
        if (currentSectionId == null) {
            throw new InvalidBookException("Player has not started this book");
        }

        Section section = book.getSections().stream()
                .filter(s -> Objects.equals(s.getId(),currentSectionId))
                .findFirst()
                .orElseThrow(() -> new InvalidBookException("Section not found"));

        return buildSectionResponse(section, player, null);
    }

    public PlayerProgress getProgress(UUID playerId, String bookTitle) {
        Player player = getPlayer(playerId);
        Book book = bookService.getBookDetails(bookTitle);

        Integer sectionId = player.getProgress().get(bookTitle);
        boolean completed = false;

        if (sectionId != null) {
            Optional<Section> section = book.getSections().stream()
                    .filter(s -> Objects.equals(s.getId(),sectionId))
                    .findFirst();
            completed = section.isPresent() && section.get().getType() == SectionType.END;
        }

        return PlayerProgress.builder()
                .bookTitle(bookTitle)
                .currentSectionId(sectionId)
                .health(player.getHealth())
                .alive(player.isAlive())
                .completed(completed)
                .build();
    }

    public Player getPlayer(UUID playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException("Player not found: " + playerId));
    }


    private SectionResponse buildSectionResponse(Section section, Player player, String consequenceText) {
        return SectionResponse.builder()
                .sectionId(section.getId())
                .text(section.getText())
                .type(section.getType())
                .options(section.getType() == SectionType.END ? null : section.getOptions())
                .playerHealth(player.getHealth())
                .playerAlive(player.isAlive())
                .consequenceText(consequenceText)
                .build();
    }
}
