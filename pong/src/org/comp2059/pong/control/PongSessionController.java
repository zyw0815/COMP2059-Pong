package org.comp2059.pong.control;

import java.util.function.LongSupplier;
import java.util.Random;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.ScoreObserver;
import org.comp2059.pong.RoundObserver;
import org.comp2059.pong.RoundResult;

/**
 * Drives one session from a UI pulse using a monotonic nanosecond clock.
 * All methods belong to the same caller thread. The view receives only
 * immutable snapshots; this controller owns input and scheduling state.
 */
public final class PongSessionController implements PaddleInput, AutoCloseable {
    private static final int MAX_CATCH_UP_TICKS = 5;
    private static final long NANOS_PER_MILLI = 1_000_000L;
    private final GameSession session;
    private final ComputerOpponent computer;
    private final LongSupplier clock;
    private final int width;
    private final int height;
    private boolean running;
    private boolean closed;
    private boolean paused;
    private long pausedAt;
    private boolean waitingForServe;
    private boolean openingWait;
    private long nextBallTick;
    private long lastInputTime;
    private final int openingDelayMillis;
    private long serveGeneration;
    private boolean presentationComplete = true;

    /**
     * Creates a stopped default game with the normal opening countdown.
     * @param width playfield width in pixels
     * @param height playfield height in pixels
     * @param clock monotonic time source in nanoseconds
     */
    PongSessionController(int width, int height, LongSupplier clock) {
        this(width, height, clock, GameSession.SERVE_DELAY_MILLIS);
    }

    /**
     * Creates a stopped default game with a configurable opening wait.
     * @param width playfield width in pixels
     * @param height playfield height in pixels
     * @param clock monotonic time source in nanoseconds
     * @param openingDelayMillis opening wait in milliseconds; zero for an immediate preview
     */
    PongSessionController(int width, int height, LongSupplier clock, int openingDelayMillis) {
        this(width, height, clock, openingDelayMillis, PongOptions.DEFAULT);
    }

    /**
     * Creates and lays out a stopped game with its own input and scheduling state.
     * @param width playfield width in pixels
     * @param height playfield height in pixels
     * @param clock monotonic time source in nanoseconds
     * @param openingDelayMillis opening wait in milliseconds
     * @param options immutable match setup; computer steering is created when selected
     * @throws NullPointerException if options is null
     */
    PongSessionController(int width, int height, LongSupplier clock, int openingDelayMillis,
                          PongOptions options) {
        session = new GameSession(options);
        this.openingDelayMillis = openingDelayMillis;
        this.width = width;
        this.height = height;
        this.clock = clock;
        session.reset(width, height);
        computer = options.isComputer() ? new ComputerOpponent(session, new Random()) : null;
        session.addRoundObserver(this::onRound);
    }

    /**
     * Starts a reset session, clearing stale input before a three-second opening
     * wait that locks ball and paddles.
     * @throws IllegalStateException if this controller has been closed
     */
    public void start() {
        requireOpen();
        if (!running && session.snapshot().getGameWinner() == 0) {
            session.start();
            running = true;
            lastInputTime = clock.getAsLong();
            beginServeWait(lastInputTime, openingDelayMillis);
            openingWait = openingDelayMillis > 0;
        }
    }

    /**
     * Stops advancement, cancels a pending serve and resets scores and input.
     * @throws IllegalStateException if this controller has been closed
     */
    public void reset() {
        requireOpen();
        cancelTiming();
        session.reset(width, height);
    }

    /**
     * Records a new held direction without an immediate movement step or repeat
     * delay. Accounts for elapsed movement before changing the held state.
     * Repeated OS press events do not add movement. Opening-countdown presses
     * are ignored rather than queued for the first active tick.
     * @param control the player's logical direction
     * @return whether the session accepted a fresh press
     */
    @Override
    public boolean press(GameSession.Control control) {
        if (!running || closed || paused || openingWait || computerOwns(control)) {
            return false;
        }
        advanceInput(clock.getAsLong());
        return session.hold(control);
    }

    /**
     * Accounts for movement up to this event, then releases only its direction.
     * @param control the released direction
     */
    @Override
    public void release(GameSession.Control control) {
        if (computerOwns(control)) return;
        if (running && !closed && !paused) {
            advanceInput(clock.getAsLong());
        }
        session.release(control);
    }

    /** Accounts for elapsed input, then clears held directions and fractional travel on focus loss. */
    @Override
    public void clearHeldControls() {
        if (running && !closed && !paused) {
            advanceInput(clock.getAsLong());
        }
        session.clearHeldControls();
    }

    /**
     * Advances due model work. Continuous input uses elapsed nanoseconds with
     * at most 50 ms of catch-up. Ball and paddles stay still during the opening
     * countdown; input remains active during an ordinary post-point serve delay.
     * Ball steps retain their 10 ms interval between UI pulses. A long
     * UI stall is coalesced after five steps to avoid an unbounded catch-up loop.
     * After a point, the full three-second wait starts at this observed pulse;
     * a held SCORE presentation must also finish before the ball can resume.
     */
    public void pulse() {
        if (!running || closed || paused) return;
        long now = clock.getAsLong();
        advanceInput(now);
        if (waitingForServe) {
            if (now - nextBallTick < 0 || !presentationComplete) return;
            waitingForServe = false;
            openingWait = false;
            // A delayed render must not accumulate a burst of overdue serve ticks.
            nextBallTick = now;
        }
        int ticks = 0;
        while (now - nextBallTick >= 0 && ticks < MAX_CATCH_UP_TICKS) {
            if (session.advanceTick()) return;
            nextBallTick += millis(GameSession.TICK_MILLIS);
            ticks++;
        }
        if (now - nextBallTick >= 0) nextBallTick = now + millis(GameSession.TICK_MILLIS);
    }

    /**
     * Freezes movement and the remaining serve wait while the game menu is open.
     * Held input is cleared, including on repeated calls.
     * @throws IllegalStateException if closed
     */
    public void pause() {
        requireOpen();
        if (!paused) {
            pausedAt = clock.getAsLong();
            if (running) advanceInput(pausedAt);
            paused = true;
        }
        session.clearHeldControls();
    }

    /**
     * Resumes from a menu without consuming paused time or replaying held input.
     * @throws IllegalStateException if closed
     */
    public void resume() {
        requireOpen();
        if (!paused) return;
        long now = clock.getAsLong();
        if (running) nextBallTick += Math.max(0, now - pausedAt);
        lastInputTime = now;
        paused = false;
        if (computer != null) computer.reset();
        session.clearHeldControls();
    }

    private void onRound(RoundResult result) {
        if (computer != null) computer.reset();
        if (result.isGameComplete()) {
            cancelTiming();
            session.stop();
        } else {
            beginServeWait(clock.getAsLong(), GameSession.SERVE_DELAY_MILLIS);
        }
    }

    private void beginServeWait(long now, int delayMillis) {
        serveGeneration++;
        presentationComplete = true;
        waitingForServe = true;
        openingWait = false;
        nextBallTick = now + millis(delayMillis);
    }

    private void cancelTiming() {
        if (computer != null) computer.reset();
        running = false;
        paused = false;
        waitingForServe = false;
        openingWait = false;
        presentationComplete = true;
        serveGeneration++;
    }

    /**
     * Holds the current serve until its SCORE presentation is completely withdrawn.
     * Call during the completed-rally notification, on the owning UI thread.
     * @return generation token to acknowledge, or -1 when no serve is pending
     */
    public long holdServeForPresentation() {
        if (closed || !waitingForServe) return -1;
        presentationComplete = false;
        return serveGeneration;
    }

    /**
     * Releases the current presentation only after its deadline and full withdrawal.
     * A token from Reset, a previous serve or a retired page cannot release a new serve.
     * @param generation token returned by holdServeForPresentation
     * @return whether this acknowledgement belongs to the current elapsed wait
     */
    public boolean completeServePresentation(long generation) {
        if (closed || paused || !waitingForServe || generation != serveGeneration
                || clock.getAsLong() - nextBallTick < 0) return false;
        presentationComplete = true;
        return true;
    }

    /**
     * Reports the countdown using the same monotonic deadline as ball advancement.
     * @return seconds remaining rounded up, or zero once elapsed/not waiting
     */
    public int getServeCountdown() {
        if (!waitingForServe || closed) return 0;
        long remaining = Math.max(0, nextBallTick - (paused ? pausedAt : clock.getAsLong()));
        return (int) ((remaining + 999_999_999L) / 1_000_000_000L);
    }

    /**
     * Subscribes to completed rallies, without emitting a registration result.
     * Internal timing is updated before external callbacks run.
     * @param observer non-null completed-rally consumer on the owning thread
     * @return whether this registration was new
     * @throws IllegalStateException if closed
     * @throws NullPointerException if observer is null
     */
    public boolean addRoundObserver(RoundObserver observer) {
        requireOpen();
        return session.addRoundObserver(observer);
    }

    /**
     * Removes one completed-rally observer, including after closure.
     * @param observer consumer to detach
     */
    public void removeRoundObserver(RoundObserver observer) {
        session.removeRoundObserver(observer);
    }

    private void advanceInput(long now) {
        long elapsed = Math.max(0, Math.min(now - lastInputTime,
                GameSession.MAX_PADDLE_ADVANCE_NANOS));
        lastInputTime = now;
        if (!openingWait) {
            if (computer != null) computer.update(elapsed, waitingForServe);
            session.advanceHeldControls(elapsed);
        }
    }

    private boolean computerOwns(GameSession.Control control) {
        return computer != null && (control == GameSession.Control.RIGHT_UP
                || control == GameSession.Control.RIGHT_DOWN);
    }

    /**
     * Captures the session state for rendering without exposing mutable model data.
     * @return immutable drawing state belonging to this session
     */
    public GameSession.Snapshot snapshot() {
        return session.snapshot();
    }

    /**
     * Subscribes to initial scores and completed point/reset changes on the owning thread.
     * Duplicate registration does not notify again; callbacks must not mutate gameplay state.
     * @param observer the non-null score consumer
     * @return whether the registration was new
     * @throws IllegalStateException if this controller is closed
     * @throws NullPointerException if observer is null
     */
    public boolean addScoreObserver(ScoreObserver observer) {
        requireOpen();
        return session.addScoreObserver(observer);
    }

    /**
     * Detaches a score consumer; safe after removal or closure.
     * @param observer the consumer to remove
     */
    public void removeScoreObserver(ScoreObserver observer) {
        session.removeScoreObserver(observer);
    }

    /**
     * Reports whether this session is active, including a pending serve.
     * @return whether this controller currently advances the game
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Reports whether an opening or post-point countdown/presentation defers ball ticks.
     * @return whether the replacement ball is waiting for its next serve
     */
    public boolean isWaitingForServe() {
        return waitingForServe;
    }

    /** Disables further advancement and releases input; safe to call repeatedly. */
    @Override
    public void close() {
        cancelTiming();
        closed = true;
        session.stop();
        session.clearScoreObservers();
        session.clearRoundObservers();
    }

    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("This session controller is closed");
        }
    }

    private static long millis(int value) {
        return value * NANOS_PER_MILLI;
    }
}
