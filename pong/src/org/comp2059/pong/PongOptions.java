package org.comp2059.pong;

import java.util.Objects;

/** Immutable match setup captured before Play and retained by New Game. */
public final class PongOptions {
    /** Supported player configurations for classic Pong. */
    public enum Mode {
        /** Two people sharing the keyboard. */ LOCAL,
        /** A human on the left against the computer on the right. */ COMPUTER
    }

    /** The two selectable computer behaviours; irrelevant to local player input. */
    public enum Difficulty {
        /** Slower reactions and movement with direct tracking. */ EASY(280, 330),
        /** Faster reactions and movement with reflected-trajectory prediction. */ HARD(250, 450);

        private final int reactionMillis;
        private final int paddleSpeed;

        Difficulty(int reactionMillis, int paddleSpeed) {
            this.reactionMillis = reactionMillis;
            this.paddleSpeed = paddleSpeed;
        }

        /** Returns the delay before a ball observation can influence a decision.
         * @return delay in active milliseconds
         */
        public int getReactionMillis() { return reactionMillis; }

        /** Returns the computer paddle movement limit.
         * @return pixels per second
         */
        public int getPaddleSpeed() { return paddleSpeed; }
    }

    /** Accepted local two-player defaults, without temporary items. */
    public static final PongOptions DEFAULT = new PongOptions(Mode.LOCAL, Difficulty.EASY, false);

    private final Mode mode;
    private final Difficulty difficulty;
    private final boolean powerUps;

    /**
     * Captures a setup without creating a running session.
     * @param mode non-null local or computer-opponent selection
     * @param difficulty non-null computer difficulty, retained while local mode is selected
     * @param powerUps whether temporary items are enabled in this match
     * @throws NullPointerException if either selection is null
     */
    public PongOptions(Mode mode, Difficulty difficulty, boolean powerUps) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.powerUps = powerUps;
    }

    /** Returns the player configuration.
     * @return local players or human versus computer
     */
    public Mode getMode() { return mode; }

    /** Returns the captured computer difficulty.
     * @return the selected difficulty, including when local mode is active
     */
    public Difficulty getDifficulty() { return difficulty; }

    /** Reports whether this match uses temporary items.
     * @return true when items are enabled
     */
    public boolean hasPowerUps() { return powerUps; }

    /** Reports whether the right paddle is computer controlled.
     * @return true only in computer-opponent mode
     */
    public boolean isComputer() { return mode == Mode.COMPUTER; }
}
