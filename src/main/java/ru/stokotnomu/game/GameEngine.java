package ru.stokotnomu.game;

import ru.stokotnomu.model.*;
import ru.stokotnomu.util.AnswerNormalizer;

public final class GameEngine {
    private final ScoreBoard scoreBoard;
    private Round round;

    public GameEngine(Team first, Team second) { this.scoreBoard = new ScoreBoard(first, second); }
    public ScoreBoard scoreBoard() { return scoreBoard; }
    public Round round() { return round; }
    public void startRound(Question question, RoundType type, Team activeTeam) { round = new Round(question, type, activeTeam); }
    public boolean openAnswer(int index) {
        requireRound(); if (index < 0 || index >= 6 || round.isOpened(index)) return false;
        round.open(index); return true;
    }
    public boolean submitAnswer(String text) {
        int answerIndex = tryOpenAnswer(text);
        if (answerIndex >= 0) return true;
        round.addStrike(); return false;
    }
    public int tryOpenAnswer(String text) {
        requireRound(); String normalized = AnswerNormalizer.normalize(text);
        for (int i = 0; i < 6; i++) {
            Answer answer = round.question().answers().get(i);
            if (!round.isOpened(i) && (AnswerNormalizer.normalize(answer.text()).equals(normalized) || answer.synonyms().stream().map(AnswerNormalizer::normalize).anyMatch(normalized::equals))) { openAnswer(i); return i; }
        }
        return -1;
    }
    public void addManualStrike() { requireRound(); round.addStrike(); }
    public boolean opponentChoosesAnswer(String text, Team opponent) {
        requireRound();
        if (round.strikes() < 3) throw new IllegalStateException("Право ответа соперников появляется после трёх промахов");
        String normalized = AnswerNormalizer.normalize(text);
        for (int i = 0; i < 6; i++) {
            Answer answer = round.question().answers().get(i);
            if (!round.isOpened(i) && (AnswerNormalizer.normalize(answer.text()).equals(normalized)
                    || answer.synonyms().stream().map(AnswerNormalizer::normalize).anyMatch(normalized::equals))) {
                round.open(i);
                awardBankTo(opponent);
                return true;
            }
        }
        return false;
    }
    public void awardBankTo(Team team) { requireRound(); int points = round.bank(); round.clearBank(); team.addScore(points); }
    public void changeScore(Team team, int delta) { team.addScore(delta); }
    public boolean isRoundComplete() { requireRound(); return round.allAnswersOpened(); }
    public int finishRound() { requireRound(); if (!round.allAnswersOpened()) throw new IllegalStateException("Сначала откройте все ответы"); int bank = round.bank(); round.clearBank(); round.activeTeam().addScore(bank); return bank; }
    public void setActiveTeam(Team team) { requireRound(); round.setActiveTeam(team); }
    private void requireRound() { if (round == null) throw new IllegalStateException("Раунд ещё не начат"); }
}
