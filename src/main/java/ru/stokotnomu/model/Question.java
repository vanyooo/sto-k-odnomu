package ru.stokotnomu.model;

import java.util.List;

public record Question(String text, boolean reverse, List<Answer> answers) {
    public Question {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Текст вопроса не может быть пустым");
        if (answers == null || answers.size() != 6) throw new IllegalArgumentException("У вопроса должно быть ровно 6 ответов");
        text = text.trim();
        answers = List.copyOf(answers);
    }
}
