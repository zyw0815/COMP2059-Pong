package org.comp2059.pong;

/** Owns points and completion for one win-by-two game on the model's owning thread. */
final class MatchScore {
    private static final int POINTS_TO_WIN = 11;
    private int leftScore;
    private int rightScore;
    private int gameWinner;
    private long roundNumber;
    private RoundResult lastResult;

    /** Creates a scorekeeper with no points, winner or completed rally. */
    MatchScore() { }

    /**
     * Awards one point and captures the resulting rally outcome.
     * A game finishes at eleven or more points with a lead of at least two.
     * @param left true to award the left player; false for the right
     * @return the new result, or null if the game was already complete
     */
    RoundResult awardPoint(boolean left) {
        if (gameWinner != 0) return null;
        if (left) leftScore++;
        else rightScore++;
        if (Math.max(leftScore, rightScore) >= POINTS_TO_WIN
                && Math.abs(leftScore - rightScore) >= 2) {
            gameWinner = left ? 1 : 2;
        }
        lastResult = new RoundResult(++roundNumber, left ? 1 : 2, this);
        return lastResult;
    }

    /** Starts scorekeeping afresh, clearing points, winner, rally count and last result. */
    void reset() {
        leftScore = 0;
        rightScore = 0;
        gameWinner = 0;
        roundNumber = 0;
        lastResult = null;
    }

    /**
     * Returns points awarded to the left player.
     * @return the left point total
     */
    int leftScore() { return leftScore; }
    /**
     * Returns points awarded to the right player.
     * @return the right point total
     */
    int rightScore() { return rightScore; }
    /**
     * Identifies the completed game winner.
     * @return 1 for left, 2 for right, or 0 while incomplete
     */
    int gameWinner() { return gameWinner; }
    /**
     * Returns the most recent captured rally outcome.
     * @return the last result, or null before a point or after reset
     */
    RoundResult lastResult() { return lastResult; }
}
