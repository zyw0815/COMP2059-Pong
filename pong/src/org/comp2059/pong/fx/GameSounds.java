package org.comp2059.pong.fx;

import java.util.List;
import java.util.function.Consumer;
import org.comp2059.pong.ImpactHistory.Impact;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.breakout.BreakoutSnapshot;
import org.comp2059.pong.breakout.BreakoutSession.State;

/** Consumes immutable event sequences once; demos never construct this boundary. */
final class GameSounds {
    private final Consumer<SoundCue> play;
    private long lastImpact;
    private int points;
    private int opponentPoints;
    private long pickupSequence;
    private int lives = 3;
    private boolean finished;
    /**
     * Creates event-to-sound tracking for one playable game.
     * @param play destination for enabled sound requests
     */
    GameSounds(Consumer<SoundCue> play) { this.play = play; }
    /**
     * Requests one sound per newly observed resolved contact.
     * @param impacts retained model contacts in sequence order
     */
    void contacts(List<Impact> impacts) {
        for (Impact impact : impacts) {
            if (impact.sequence <= lastImpact) continue;
            lastImpact = impact.sequence;
            play.accept(SoundCue.valueOf(impact.kind.name()));
        }
    }
    /**
     * Consumes classic-game scoring, pickup, contact and completion changes.
     * Against a computer, only the human's missed ball triggers loss audio and only
     * a human win triggers victory audio.
     * @param state current immutable game snapshot
     */
    void classic(GameSession.Snapshot state) {
        int score = state.getLeftScore() + state.getRightScore();
        if (score > points) {
            lastImpact = 0;
            if (!state.getOptions().isComputer() || state.getRightScore() > opponentPoints) play.accept(SoundCue.LOST);
        }
        opponentPoints = state.getRightScore();
        pickups(state.getPickupSequence());
        contacts(state.getImpacts());
        points = score;
        if (!finished && state.getGameWinner() != 0) {
            finished = true;
            if (!state.getOptions().isComputer() || state.getGameWinner() == 1) play.accept(SoundCue.VICTORY);
        }
    }
    private void pickups(long sequence) {
        while (pickupSequence < sequence) { pickupSequence++; play.accept(SoundCue.PICKUP); }
    }
    /**
     * Consumes encounter pickups, contacts, lost lives and first victory.
     * @param state current immutable Boss encounter snapshot
     */
    void boss(BreakoutSnapshot state) {
        pickups(state.pickupSequence);
        contacts(state.impacts);
        if (state.lives < lives) play.accept(SoundCue.LOST);
        lives = state.lives;
        if (!finished && (state.state == State.WON || state.state == State.LOST)) {
            finished = true; if (state.state == State.WON) play.accept(SoundCue.VICTORY);
        }
    }
}
