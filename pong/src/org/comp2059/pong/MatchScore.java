package org.comp2059.pong;

/** Owns point and game counts for a fixed-format match on the model's owning thread. */
final class MatchScore {
    private static final int POINTS_TO_WIN = 11;
    private final int bestOf;
    private int leftScore;
    private int rightScore;
    private int leftGames;
    private int rightGames;
    private int gameWinner;
    private int matchWinner;
    private long roundNumber;
    private RoundResult lastResult;

    MatchScore(int bestOf) {
        if (bestOf <= 0 || bestOf % 2 == 0) {
            throw new IllegalArgumentException("Match length must be a positive odd number");
        }
        this.bestOf = bestOf;
    }

    RoundResult awardPoint(boolean left) {
        if (gameWinner != 0) return null;
        if (left) leftScore++;
        else rightScore++;
        if (Math.max(leftScore, rightScore) >= POINTS_TO_WIN
                && Math.abs(leftScore - rightScore) >= 2) {
            gameWinner = left ? 1 : 2;
            if (left) leftGames++;
            else rightGames++;
            if (Math.max(leftGames, rightGames) >= bestOf / 2 + 1) {
                matchWinner = gameWinner;
            }
        }
        lastResult = new RoundResult(++roundNumber, left ? 1 : 2, leftScore, rightScore,
                leftGames, rightGames, gameWinner != 0, matchWinner != 0);
        return lastResult;
    }

    boolean nextGame() {
        if (gameWinner == 0 || matchWinner != 0) return false;
        leftScore = 0;
        rightScore = 0;
        gameWinner = 0;
        lastResult = null;
        return true;
    }

    void reset() {
        leftScore = 0;
        rightScore = 0;
        leftGames = 0;
        rightGames = 0;
        gameWinner = 0;
        matchWinner = 0;
        roundNumber = 0;
        lastResult = null;
    }

    int bestOf() { return bestOf; }
    int leftScore() { return leftScore; }
    int rightScore() { return rightScore; }
    int leftGames() { return leftGames; }
    int rightGames() { return rightGames; }
    int gameWinner() { return gameWinner; }
    int matchWinner() { return matchWinner; }
    RoundResult lastResult() { return lastResult; }
}
