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
     * Awards a point unless the game has finished.
     * A player wins with at least eleven points and a lead of two or more.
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

    /** Clears both scores, the winner and the rally history. */
    void reset() {
        leftScore = 0;
        rightScore = 0;
        gameWinner = 0;
        roundNumber = 0;
        lastResult = null;
    }

    /**
     * Returns the left player's score.
     * @return points since reset
     */
    int leftScore() { return leftScore; }
    /**
     * Returns the right player's score.
     * @return points since reset
     */
    int rightScore() { return rightScore; }
    /**
     * Returns the game winner.
     * @return 1 for left, 2 for right, or 0 while incomplete
     */
    int gameWinner() { return gameWinner; }
    /**
     * Returns the last completed rally.
     * @return the last result, or null before a point or after reset
     */
    RoundResult lastResult() { return lastResult; }
}
