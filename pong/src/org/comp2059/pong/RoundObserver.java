package org.comp2059.pong;

/** Receives completed rallies only, on the session's owning thread. */
@FunctionalInterface
public interface RoundObserver {
    /**
     * Receives one immutable result after the ball, points and games are updated.
     * Callbacks may detach subscriptions, but must not mutate gameplay state.
     * @param result completed rally; never a registration or Reset notification
     */
    void roundCompleted(RoundResult result);
}
