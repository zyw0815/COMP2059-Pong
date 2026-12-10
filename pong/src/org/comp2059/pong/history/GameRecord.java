package org.comp2059.pong.history;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** One immutable natural game completion; its ID is stable across retries and navigation. */
public final class GameRecord {
    /** Stable UUID assigned to the playable game, never to its menu or preview. */ public final String id;
    /** Actual completion instant. */ public final Instant completedAt;
    /** Captured players and comparable configuration. */ public final MatchIdentity match;
    /** Captured terminal performance. */ public final Score score;

    /** Captures a completed result.
     * @param id valid UUID for this game
     * @param completedAt completion instant
     * @param match captured setup
     * @param score terminal data
     */
    public GameRecord(String id, Instant completedAt, MatchIdentity match, Score score) {
        this.id = UUID.fromString(id).toString();
        this.completedAt = Objects.requireNonNull(completedAt, "completedAt");
        this.match = Objects.requireNonNull(match, "match");
        this.score = Objects.requireNonNull(score, "score");
        validateCompletion();
    }

    private void validateCompletion() {
        boolean classic = match.mode == MatchIdentity.Mode.LOCAL || match.mode == MatchIdentity.Mode.COMPUTER;
        boolean valid = classic ? validClassic() : validBoss();
        if (!valid) throw new IllegalArgumentException("Record must describe a natural terminal game");
    }

    private boolean validClassic() {
        return score.phase == 0 && score.lives == 0 && Math.max(score.points, score.opponent) >= 11
                && Math.abs((long) score.points - score.opponent) >= 2
                && score.victory == (score.points > score.opponent);
    }

    private boolean validBoss() {
        if (score.opponent != 0 || score.points > 460 || score.points % 10 != 0 || score.phase < 1) return false;
        return score.victory ? score.phase == 3 && score.points == 460 && score.lives > 0 : score.lives == 0;
    }

    /** Terminal values; Boss lives are captured before final-phase recovery. */
    public static final class Score {
        /** Left Classic points or Boss brick points. */ public final int points;
        /** Opponent Classic points, zero for Boss. */ public final int opponent;
        /** Boss phase, zero for Classic. */ public final int phase;
        /** Boss completion lives, zero for Classic. */ public final int lives;
        /** Human/team victory; for LOCAL this means the first player won. */ public final boolean victory;
        /** Active simulation duration in nanoseconds; countdowns and pause excluded. */ public final long activeNanos;

        /** Captures non-negative terminal values.
         * @param points human/first player's points
         * @param opponent second player's points
         * @param phase final Boss phase or zero
         * @param lives terminal Boss lives or zero
         * @param victory whether the first player/team won
         * @param activeNanos active duration
         */
        public Score(int points, int opponent, int phase, int lives, boolean victory, long activeNanos) {
            if (points < 0 || opponent < 0 || phase < 0 || phase > 3 || lives < 0 || lives > 3 || activeNanos < 0) {
                throw new IllegalArgumentException("Invalid completion values");
            }
            this.points = points; this.opponent = opponent; this.phase = phase;
            this.lives = lives; this.victory = victory; this.activeNanos = activeNanos;
        }
    }
}
