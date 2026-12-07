package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MatchScoreTest {
    @Test
    @DisplayName("TC-012.4.1 Eleven points and a two-point lead complete one game")
    void completesOnlyAtElevenWithTwoPointLead() {
        MatchScore score = new MatchScore(3);
        for (int i = 0; i < 10; i++) {
            assertFalse(point(score, true).isGameComplete());
        }
        RoundResult result = point(score, true);
        assertAll(() -> assertTrue(result.isGameComplete()),
                () -> assertFalse(result.isMatchComplete()),
                () -> assertEquals(11, result.getLeftScore()),
                () -> assertEquals(1, result.getLeftGames()),
                () -> assertEquals(1, score.gameWinner()),
                () -> assertNull(score.awardPoint(false)));
    }

    @Test
    @DisplayName("TC-012.4.1 Right player wins symmetrically")
    void rightPlayerCanWin() {
        MatchScore score = new MatchScore(3);
        win(score, false);
        assertEquals(2, score.gameWinner());
        assertEquals(1, score.rightGames());
        assertEquals(11, score.rightScore());
    }

    @Test
    @DisplayName("TC-012.4.2 Deuce has no score cap and needs a two-point lead")
    void deuceContinuesUntilTwoPointLead() {
        MatchScore score = new MatchScore(3);
        for (int i = 0; i < 40; i++) {
            assertFalse(point(score, true).isGameComplete());
            assertFalse(point(score, false).isGameComplete());
        }
        assertFalse(point(score, true).isGameComplete());
        RoundResult result = point(score, true);
        assertTrue(result.isGameComplete());
        assertEquals(42, result.getLeftScore());
        assertEquals(40, result.getRightScore());
    }

    @Test
    @DisplayName("TC-012.4.3 Configured best of three ends at two game wins")
    void winsMatchTwoNil() {
        MatchScore score = new MatchScore(3);
        win(score, true);
        assertEquals(0, score.matchWinner());
        assertTrue(score.nextGame());
        RoundResult result = win(score, true);
        assertTrue(result.isMatchComplete());
        assertEquals(1, score.matchWinner());
        assertEquals(2, score.leftGames());
        assertFalse(score.nextGame());
    }

    @Test
    @DisplayName("TC-012.4.3 A configured three-game format can reach its deciding game")
    void winsMatchTwoOne() {
        MatchScore score = new MatchScore(3);
        win(score, true);
        assertTrue(score.nextGame());
        win(score, false);
        assertTrue(score.nextGame());
        RoundResult result = win(score, false);
        assertEquals(2, score.matchWinner());
        assertEquals(1, result.getLeftGames());
        assertEquals(2, result.getRightGames());
    }

    @Test
    @DisplayName("TC-012.4.3 Configured odd match lengths retain their own winning target")
    void configurationIsFixedPerMatch() {
        for (int format : new int[] {1, 3, 5, 7}) {
            MatchScore score = new MatchScore(format);
            int target = format / 2 + 1;
            for (int game = 1; game <= target; game++) {
                RoundResult result = win(score, true);
                assertEquals(game == target, result.isMatchComplete());
                assertEquals(format, score.bestOf());
                if (game < target) assertTrue(score.nextGame());
            }
        }
        assertThrows(IllegalArgumentException.class, () -> new MatchScore(0));
        assertThrows(IllegalArgumentException.class, () -> new MatchScore(2));
    }

    @Test
    @DisplayName("TC-012.4.4 Next game retains games won but clears point scores")
    void nextGamePreservesMatchScore() {
        MatchScore score = new MatchScore(3);
        assertFalse(score.nextGame());
        win(score, true);
        assertTrue(score.nextGame());
        assertAll(() -> assertEquals(0, score.leftScore()),
                () -> assertEquals(0, score.rightScore()),
                () -> assertEquals(1, score.leftGames()),
                () -> assertEquals(0, score.gameWinner()),
                () -> assertNull(score.lastResult()));
    }

    @Test
    @DisplayName("TC-012.4.4 Reset clears the entire match without changing configuration")
    void resetClearsWholeMatch() {
        MatchScore score = new MatchScore(5);
        win(score, false);
        score.reset();
        assertAll(() -> assertEquals(0, score.leftScore()),
                () -> assertEquals(0, score.rightScore()),
                () -> assertEquals(0, score.rightGames()),
                () -> assertEquals(0, score.gameWinner()),
                () -> assertEquals(0, score.matchWinner()),
                () -> assertNull(score.lastResult()),
                () -> assertEquals(5, score.bestOf()));
    }

    @Test
    @DisplayName("TC-012.4.5 Completed results are immutable and numbered once per rally")
    void publishesOneResultPerRallyIncludingTerminalPoint() {
        MatchScore score = new MatchScore(3);
        RoundResult first = point(score, false);
        assertEquals(1, first.getRoundNumber());
        assertEquals(2, first.getScoringPlayer());
        RoundResult last = null;
        for (int i = 0; i < 11; i++) last = point(score, true);
        assertNotNull(last);
        assertEquals(12, last.getRoundNumber());
        assertTrue(last.isGameComplete());
        assertSame(last, score.lastResult());
        assertNull(score.awardPoint(true));
        assertSame(last, score.lastResult());
        assertEquals(0, first.getLeftScore());
        assertEquals(1, first.getRightScore());
    }

    private static RoundResult win(MatchScore score, boolean left) {
        RoundResult result = null;
        for (int i = 0; i < 11; i++) result = point(score, left);
        assertNotNull(result);
        return java.util.Objects.requireNonNull(result);
    }

    private static RoundResult point(MatchScore score, boolean left) {
        RoundResult result = score.awardPoint(left);
        assertNotNull(result, "an active rally must produce one result");
        return java.util.Objects.requireNonNull(result);
    }
}
