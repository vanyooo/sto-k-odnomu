package ru.stokotnomu.model;

import java.util.ArrayList;
import java.util.List;

public final class Team {
    private final String name;
    private final List<Player> players = new ArrayList<>();
    private int score;

    public Team(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название команды не может быть пустым");
        this.name = name.trim();
    }

    public String name() { return name; }
    public List<Player> players() { return List.copyOf(players); }
    public int score() { return score; }
    public void addPlayer(Player player) { if (players.size() >= 5) throw new IllegalStateException("В команде уже 5 игроков"); players.add(player); }
    public void addScore(int points) { score += points; }
}
