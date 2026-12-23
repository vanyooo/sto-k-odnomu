package ru.stokotnomu.game;

import ru.stokotnomu.model.Team;
import ru.stokotnomu.model.Answer;
import ru.stokotnomu.model.Question;
import ru.stokotnomu.util.AnswerNormalizer;

/** Правила игры наоборот: очки зависят от позиции ответа, а не от фонда. */
public final class ReverseGameService {
    private static final int[] POINTS = {15, 30, 60, 120, 180, 240};
    private final Team team;

    public ReverseGameService(Team team) {
        this.team = team;
    }

    public int pointsForPosition(int position) {
        if (position < 0 || position >= POINTS.length) {
            throw new IllegalArgumentException("Позиция ответа должна быть от 1 до 6");
        }
        return POINTS[position];
    }

    public int award(int position) {
        int points = pointsForPosition(position);
        team.addScore(points);
        return points;
    }

    public int findAnswerPosition(Question question, String text) {
        String normalized = AnswerNormalizer.normalize(text);
        for (int i = 0; i < question.answers().size(); i++) {
            Answer answer = question.answers().get(i);
            if (AnswerNormalizer.normalize(answer.text()).equals(normalized)
                    || answer.synonyms().stream().map(AnswerNormalizer::normalize).anyMatch(normalized::equals)) return i;
        }
        return -1;
    }
}
