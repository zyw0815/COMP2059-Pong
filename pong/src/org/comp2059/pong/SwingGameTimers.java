package org.comp2059.pong;

import java.awt.event.ActionListener;
import javax.swing.Timer;

/**
 * Schedules a Swing table's ball ticks and control repeats on the
 * event-dispatch thread. The two schedules can run independently.
 */
final class SwingGameTimers {
    private final Timer ballClock;
    private final Timer inputClock;

    SwingGameTimers(ActionListener ballTick, Runnable inputRepeat) {
        ballClock = new Timer(GameSession.TICK_MILLIS, ballTick);
        inputClock = new Timer(GameSession.INPUT_REPEAT_MILLIS, event -> inputRepeat.run());
        inputClock.setInitialDelay(GameSession.INPUT_INITIAL_DELAY_MILLIS);
    }

    void startBallTicks() {
        ballClock.start();
    }

    /** Defers the next ball tick after a point while held controls can repeat. */
    void delayNextServe() {
        ballClock.setInitialDelay(GameSession.SERVE_DELAY_MILLIS);
        ballClock.restart();
    }

    void startInputRepeats() {
        inputClock.start();
    }

    void stopInputRepeats() {
        inputClock.stop();
    }

    /** Cancels both schedules and restores the normal delay for a later Start. */
    void cancelPendingCallbacks() {
        ballClock.stop();
        ballClock.setInitialDelay(0);
        inputClock.stop();
    }
}
