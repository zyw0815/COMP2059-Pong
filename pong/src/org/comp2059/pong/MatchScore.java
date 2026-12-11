package org.comp2059.pong;

/** Owns points and completion for one win-by-two game on the model's owning thread. */
final class MatchScore {
    private static final int POINTS_TO_WIN = 11;
    private int leftScore;
    private int rightScore;
    private int gameWinner;
    private long roundNumber;
    private RoundResult lastResult;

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

    void reset() {
        leftScore = 0;
        rightScore = 0;
        gameWinner = 0;
        roundNumber = 0;
        lastResult = null;
    }

    int leftScore() { return leftScore; }
    int rightScore() { return rightScore; }
    int gameWinner() { return gameWinner; }
    RoundResult lastResult() { return lastResult; }
}
