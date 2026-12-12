package org.comp2059.pong;

/** Immutable completed-rally data, captured before resetting the single game. */
public final class RoundResult {
    private final long roundNumber;
    private final int scoringPlayer;
    private final int leftScore;
    private final int rightScore;
    private final boolean gameComplete;

    /**
     * Captures score and completion immediately after a point is awarded.
     * @param roundNumber one-based rally sequence within the game
     * @param scoringPlayer 1 for left or 2 for right
     * @param score scorekeeper whose current totals and winner are copied
     */
    RoundResult(long roundNumber, int scoringPlayer, MatchScore score) {
        this.roundNumber = roundNumber;
        this.scoringPlayer = scoringPlayer;
        leftScore = score.leftScore();
        rightScore = score.rightScore();
        gameComplete = score.gameWinner() != 0;
    }

    /**
     * Returns one-based rally sequence within the owning game.
     * @return one-based rally sequence within the owning game
     */
    public long getRoundNumber() { return roundNumber; }
    /**
     * Returns scoring player, 1 for left or 2 for right.
     * @return scoring player, 1 for left or 2 for right
     */
    public int getScoringPlayer() { return scoringPlayer; }
    /**
     * Returns left player's point score at completion.
     * @return left player's point score at completion
     */
    public int getLeftScore() { return leftScore; }
    /**
     * Returns right player's point score at completion.
     * @return right player's point score at completion
     */
    public int getRightScore() { return rightScore; }
    /**
     * Returns whether this rally completed a game.
     * @return whether this rally completed a game
     */
    public boolean isGameComplete() { return gameComplete; }
}
