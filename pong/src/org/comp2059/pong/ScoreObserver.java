package org.comp2059.pong;

/** Receives complete scores synchronously on the session's owning thread. */
@FunctionalInterface
public interface ScoreObserver {
    /**
     * Displays the initial scores or a completed point/reset update.
     * Observers must not mutate gameplay state or throw from this callback.
     * @param leftScore the left player's score
     * @param rightScore the right player's score
     */
    void scoresChanged(int leftScore, int rightScore);
}
