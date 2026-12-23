package ru.stokotnomu.game;

import ru.stokotnomu.util.AnswerNormalizer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Хранит ответы участников большой игры и выявляет повторы второго участника. */
public final class BigGameService {
    public enum Result { ACCEPTED, REPEAT, EMPTY, FINISHED }

    private final int questionCount;
    private final List<String> firstAnswers = new ArrayList<>();
    private final Set<String> firstNormalizedAnswers = new HashSet<>();
    private final List<String> secondAnswers = new ArrayList<>();
    private int firstPoints;
    private int secondPoints;

    public BigGameService(int questionCount) {
        if (questionCount <= 0) throw new IllegalArgumentException("Количество вопросов должно быть положительным");
        this.questionCount = questionCount;
    }

    public Result recordFirstAnswer(String answer) {
        if (firstAnswers.size() >= questionCount) return Result.FINISHED;
        String normalized = AnswerNormalizer.normalize(answer);
        if (normalized.isEmpty()) return Result.EMPTY;
        firstAnswers.add(answer.trim());
        firstNormalizedAnswers.add(normalized);
        return Result.ACCEPTED;
    }

    public Result recordSecondAnswer(String answer) {
        if (secondAnswers.size() >= questionCount) return Result.FINISHED;
        String normalized = AnswerNormalizer.normalize(answer);
        if (normalized.isEmpty()) return Result.EMPTY;
        secondAnswers.add(answer.trim());
        return firstNormalizedAnswers.contains(normalized) ? Result.REPEAT : Result.ACCEPTED;
    }

    public int questionCount() { return questionCount; }
    public List<String> firstAnswers() { return List.copyOf(firstAnswers); }
    public List<String> secondAnswers() { return List.copyOf(secondAnswers); }
    public boolean isFinished() { return firstAnswers.size() == questionCount && secondAnswers.size() == questionCount; }
    public void addPoints(boolean firstPlayer, int points) {
        if (points < 0) throw new IllegalArgumentException("Очки не могут быть отрицательными");
        if (firstPlayer) firstPoints += points; else secondPoints += points;
    }
    public int firstPoints() { return firstPoints; }
    public int secondPoints() { return secondPoints; }
    public int totalPoints() { return firstPoints + secondPoints; }
}
