package org.comp2059.pong;

/** Immutable completed-rally data, captured before any next-game or reset operation. */
public final class RoundResult {
    private final long roundNumber;
    private final int scoringPlayer;
    private final int leftScore;
    private final int rightScore;
    private final int leftGames;
    private final int rightGames;
    private final boolean gameComplete;
    private final boolean matchComplete;

    RoundResult(long roundNumber, int scoringPlayer, MatchScore score) {
        this.roundNumber = roundNumber;
        this.scoringPlayer = scoringPlayer;
        leftScore = score.leftScore();
        rightScore = score.rightScore();
        leftGames = score.leftGames();
        rightGames = score.rightGames();
        gameComplete = score.gameWinner() != 0;
        matchComplete = score.matchWinner() != 0;
    }

    /**
     * Returns one-based rally sequence within the owning match.
     * @return one-based rally sequence within the owning match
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
     * Returns games won by the left player, including this completed game.
     * @return games won by the left player, including this completed game
     */
    public int getLeftGames() { return leftGames; }
    /**
     * Returns games won by the right player, including this completed game.
     * @return games won by the right player, including this completed game
     */
    public int getRightGames() { return rightGames; }
    /**
     * Returns whether this rally completed a game.
     * @return whether this rally completed a game
     */
    public boolean isGameComplete() { return gameComplete; }
    /**
     * Returns whether this rally completed the match.
     * @return whether this rally completed the match
     */
    public boolean isMatchComplete() { return matchComplete; }
}
