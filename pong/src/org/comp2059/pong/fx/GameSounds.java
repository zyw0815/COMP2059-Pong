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
     * Creates sound-event tracking for one game.
     * @param play destination for enabled sound requests
     */
    GameSounds(Consumer<SoundCue> play) { this.play = play; }
    /**
     * Plays each newly observed contact once.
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
     * Plays sounds for classic-game events.
     * In computer mode, loss audio is limited to human misses and victory audio
     * to human wins.
     * @param state current game snapshot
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
     * Plays sounds for encounter contacts, pickups, lost lives and the first victory.
     * @param state current Boss snapshot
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
