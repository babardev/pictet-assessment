package com.adventure.book.api.repository;

import com.adventure.book.api.model.Player;
import com.adventure.book.api.model.PlayerProgress;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PlayerRepository {

    private final Map<UUID, Player> players = new ConcurrentHashMap<>();

    public Player save(Player player) {
        players.put(player.getId(), player);
        return player;
    }

    public Optional<Player> findById(UUID id) {
        return Optional.ofNullable(players.get(id));
    }
}
