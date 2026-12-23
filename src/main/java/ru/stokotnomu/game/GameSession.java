package ru.stokotnomu.game;

import ru.stokotnomu.model.Question;
import ru.stokotnomu.model.RoundType;
import ru.stokotnomu.model.Team;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GameSession {
    private final GameEngine engine; private final List<Question> questions; private final Set<Question> playedQuestions = new HashSet<>();
    private Team activeTeam; private boolean finished;
    public GameSession(GameEngine engine, List<Question> questions) { if (questions == null || questions.isEmpty()) throw new IllegalArgumentException("Список вопросов не может быть пустым"); this.engine = engine; this.questions = List.copyOf(questions); }
    public void start() { if (engine.round() != null) return; activeTeam = engine.scoreBoard().first(); startRound(questions.get(0), RoundType.SIMPLE); }
    public void startRound(Question question, RoundType type) { if (finished) throw new IllegalStateException("Партия уже завершена"); if (!questions.contains(question)) throw new IllegalArgumentException("Вопрос не принадлежит этой партии"); if (playedQuestions.contains(question)) throw new IllegalStateException("Этот вопрос уже сыгран"); if (activeTeam == null) activeTeam = engine.scoreBoard().first(); engine.startRound(question, type, activeTeam); playedQuestions.add(question); }
    public void startNextRound(Question question, RoundType type) {
        if (!unusedQuestions().contains(question)) throw new IllegalStateException("Этот вопрос уже сыгран");
        activeTeam = activeTeam == engine.scoreBoard().first() ? engine.scoreBoard().second() : engine.scoreBoard().first();
        startRound(question, type);
    }
    public List<Question> unusedQuestions() { List<Question> result = new ArrayList<>(questions); result.removeAll(playedQuestions); return List.copyOf(result); }
    public Team activeTeam() { return activeTeam; }
    public boolean isFinished() { return finished; }
    public void finish() { finished = true; }
}
