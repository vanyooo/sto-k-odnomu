package ru.stokotnomu.game;

import org.junit.jupiter.api.Test;
import ru.stokotnomu.model.Team;

import static org.junit.jupiter.api.Assertions.*;

class SpecialRoundServiceTest {
    @Test void reverseGameUsesFixedPoints() {
        Team team = new Team("Команда");
        ReverseGameService service = new ReverseGameService(team);
        assertEquals(15, service.award(0));
        assertEquals(240, service.award(5));
        assertEquals(255, team.score());
        assertThrows(IllegalArgumentException.class, () -> service.pointsForPosition(6));
    }

    @Test void bigGameDetectsSecondPlayerRepeat() {
        BigGameService service = new BigGameService(5);
        assertEquals(BigGameService.Result.ACCEPTED, service.recordFirstAnswer("Красное яблоко"));
        assertEquals(BigGameService.Result.REPEAT, service.recordSecondAnswer("красное-яблоко"));
        assertEquals(BigGameService.Result.ACCEPTED, service.recordSecondAnswer("Банан"));
        assertEquals(2, service.secondAnswers().size());
        service.addPoints(true, 20); service.addPoints(false, 30);
        assertEquals(50, service.totalPoints());
        assertThrows(IllegalArgumentException.class, () -> service.addPoints(true, -1));
    }
}
