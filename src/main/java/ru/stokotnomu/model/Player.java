package ru.stokotnomu.model;

import java.util.Objects;

public record Player(String name, boolean captain) {
    public Player {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Имя игрока не может быть пустым");
        name = name.trim();
    }
}
