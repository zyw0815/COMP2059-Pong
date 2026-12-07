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

    RoundResult(long roundNumber, int scoringPlayer, int leftScore, int rightScore,
                int leftGames, int rightGames, boolean gameComplete, boolean matchComplete) {
        this.roundNumber = roundNumber;
        this.scoringPlayer = scoringPlayer;
        this.leftScore = leftScore;
        this.rightScore = rightScore;
        this.leftGames = leftGames;
        this.rightGames = rightGames;
        this.gameComplete = gameComplete;
        this.matchComplete = matchComplete;
    }

    /** @return one-based rally sequence within the owning match */
    public long getRoundNumber() { return roundNumber; }
    /** @return scoring player, 1 for left or 2 for right */
    public int getScoringPlayer() { return scoringPlayer; }
    /** @return left player's point score at completion */
    public int getLeftScore() { return leftScore; }
    /** @return right player's point score at completion */
    public int getRightScore() { return rightScore; }
    /** @return games won by the left player, including this completed game */
    public int getLeftGames() { return leftGames; }
    /** @return games won by the right player, including this completed game */
    public int getRightGames() { return rightGames; }
    /** @return whether this rally completed a game */
    public boolean isGameComplete() { return gameComplete; }
    /** @return whether this rally completed the match */
    public boolean isMatchComplete() { return matchComplete; }
}
