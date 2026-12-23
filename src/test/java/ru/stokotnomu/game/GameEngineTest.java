package ru.stokotnomu.game;

import org.junit.jupiter.api.Test;
import ru.stokotnomu.model.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    @Test void matchingAnswerOpensAndAddsMultiplierPoints() {
        Team first = new Team("A"); Team second = new Team("B");
        var answers = java.util.stream.IntStream.range(0, 6).mapToObj(i -> new Answer("A" + i, i + 1, List.of())).toList();
        var engine = new GameEngine(first, second); engine.startRound(new Question("Q", false, answers), RoundType.DOUBLE, first);
        assertTrue(engine.submitAnswer("a0")); assertEquals(2, engine.round().bank()); assertFalse(engine.submitAnswer("unknown")); assertEquals(1, engine.round().strikes());
    }

    @Test void opponentGetsBankAfterThreeStrikesOnlyOnce() {
        Team first = new Team("A"); Team second = new Team("B");
        var answers = java.util.stream.IntStream.range(0, 6).mapToObj(i -> new Answer("A" + i, 10, List.of())).toList();
        var engine = new GameEngine(first, second); engine.startRound(new Question("Q", false, answers), RoundType.SIMPLE, first);
        engine.openAnswer(0); engine.addManualStrike(); engine.addManualStrike(); engine.addManualStrike();
        assertTrue(engine.opponentChoosesAnswer("A1", second));
        assertEquals(20, second.score());
        assertEquals(0, engine.round().bank());
    }

    @Test void finishingCompleteRoundAddsBankToActiveTeam() {
        Team first = new Team("A"); Team second = new Team("B");
        var answers = java.util.stream.IntStream.range(0, 6).mapToObj(i -> new Answer("A" + i, 2, List.of())).toList();
        var engine = new GameEngine(first, second); engine.startRound(new Question("Q", false, answers), RoundType.TRIPLE, first);
        for (int i = 0; i < 6; i++) engine.openAnswer(i);
        assertEquals(36, engine.finishRound()); assertEquals(36, first.score()); assertEquals(0, engine.round().bank());
    }
}
