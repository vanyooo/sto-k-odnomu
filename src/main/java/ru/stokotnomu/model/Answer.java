package ru.stokotnomu.model;

import java.util.List;

public record Answer(String text, int people, List<String> synonyms) {
    public Answer {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Ответ не может быть пустым");
        if (people < 0) throw new IllegalArgumentException("Количество людей не может быть отрицательным");
        text = text.trim();
        synonyms = synonyms == null ? List.of() : List.copyOf(synonyms);
    }
}
