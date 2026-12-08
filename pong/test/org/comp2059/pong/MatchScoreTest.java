package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MatchScoreTest {
    @Test
    @DisplayName("TC-012.4.1 / TC-012.4.3 Eleven points and a two-point lead finish the single game")
    void completesOnlyAtElevenWithTwoPointLead() {
        MatchScore score = new MatchScore(1);
        for (int i = 0; i < 10; i++) {
            assertFalse(point(score, true).isGameComplete());
        }
        RoundResult result = point(score, true);
        assertAll(() -> assertTrue(result.isGameComplete()),
                () -> assertEquals(11, result.getLeftScore()),
                () -> assertEquals(0, result.getRightScore()),
                () -> assertEquals(1, score.gameWinner()),
                () -> assertNull(score.awardPoint(false)));
    }

    @Test
    @DisplayName("TC-012.4.1 Right player wins symmetrically")
    void rightPlayerCanWin() {
        MatchScore score = new MatchScore(1);
        RoundResult result = win(score, false);
        assertTrue(result.isGameComplete());
        assertEquals(2, score.gameWinner());
        assertEquals(11, score.rightScore());
        assertEquals(0, score.leftScore());
        assertNull(score.awardPoint(true));
    }

    @Test
    @DisplayName("TC-012.4.2 Deuce has no score cap and needs a two-point lead")
    void deuceContinuesUntilTwoPointLead() {
        MatchScore score = new MatchScore(1);
        for (int i = 0; i < 40; i++) {
            assertFalse(point(score, true).isGameComplete());
            assertFalse(point(score, false).isGameComplete());
        }
        assertFalse(point(score, true).isGameComplete());
        RoundResult result = point(score, true);
        assertTrue(result.isGameComplete());
        assertEquals(42, result.getLeftScore());
        assertEquals(40, result.getRightScore());
        assertEquals(1, score.gameWinner());
        assertNull(score.awardPoint(false));
    }

    @Test
    @DisplayName("TC-012.4.4 Reset clears scores, completion and the rally sequence")
    void resetClearsWholeMatch() {
        MatchScore score = new MatchScore(1);
        win(score, false);
        score.reset();
        assertAll(() -> assertEquals(0, score.leftScore()),
                () -> assertEquals(0, score.rightScore()),
                () -> assertEquals(0, score.gameWinner()),
                () -> assertNull(score.lastResult()));
        assertEquals(1, point(score, true).getRoundNumber());
    }

    @Test
    @DisplayName("TC-012.4.5 Completed results are immutable and numbered once per rally")
    void publishesOneResultPerRallyIncludingTerminalPoint() {
        MatchScore score = new MatchScore(1);
        RoundResult first = point(score, false);
        assertEquals(1, first.getRoundNumber());
        assertEquals(2, first.getScoringPlayer());
        RoundResult last = win(score, true);
        assertEquals(12, last.getRoundNumber());
        assertTrue(last.isGameComplete());
        for (int i = 0; i < 20; i++) assertNull(score.awardPoint(i % 2 == 0));
        assertSame(last, score.lastResult());
        assertEquals(11, score.leftScore());
        assertEquals(1, score.rightScore());
        assertEquals(0, first.getLeftScore());
        assertEquals(1, first.getRightScore());
        score.reset();
        assertTrue(last.isGameComplete());
        assertEquals(11, last.getLeftScore());
        assertEquals(1, last.getRightScore());
    }

    private static RoundResult win(MatchScore score, boolean left) {
        RoundResult result = null;
        for (int i = 0; i < 11; i++) result = point(score, left);
        assertNotNull(result);
        return java.util.Objects.requireNonNull(result);
    }

    private static RoundResult point(MatchScore score, boolean left) {
        RoundResult result = score.awardPoint(left);
        assertNotNull(result);
        return java.util.Objects.requireNonNull(result);
    }
}
