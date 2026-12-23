package ru.stokotnomu.game;

import org.junit.jupiter.api.Test;
import ru.stokotnomu.model.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {
    private Question question(String text) { return new Question(text, false, java.util.stream.IntStream.range(0, 6).mapToObj(i -> new Answer("A" + i, 1, List.of())).toList()); }
    @Test void doesNotAllowRepeatedQuestionAndAlternatesTeams() {
        Team first = new Team("A"); Team second = new Team("B"); Question one = question("one"); Question two = question("two");
        GameEngine engine = new GameEngine(first, second); GameSession session = new GameSession(engine, List.of(one, two));
        session.start(); assertEquals(first, session.activeTeam()); assertThrows(IllegalStateException.class, () -> session.startNextRound(one, RoundType.DOUBLE));
        session.startNextRound(two, RoundType.TRIPLE); assertEquals(second, session.activeTeam()); assertTrue(session.unusedQuestions().isEmpty());
    }
}
