package org.comp2059.pong.control;

import java.util.Objects;
import org.comp2059.pong.PongOptions;

/** Owns page selection and the classic Pong session; specialized pages own their additional sessions. */
public final class PongNavigation implements AutoCloseable {
    /** Destinations currently supported by the application. */
    public enum Page {
        /** Home navigation without an active game. */ MAIN,
        /** Implemented modes available before choosing Play. */ MODE,
        /** Classic player, difficulty and item setup without a playable session. */ CLASSIC_SETUP,
        /** Presentation settings, separate from game selection. */ OPTION,
        /** Instructions for the implemented game. */ INFO,
        /** Local saved history and compatible rankings. */ RECORDS,
        /** A fresh classic Pong game with its captured player configuration. */ GAME,
        /** Solo/cooperative setup for the additional Boss encounter. */ BREAKOUT_SETUP,
        /** Breakout page whose controller is disposed by its page lifecycle. */ BREAKOUT_GAME
    }

    private final PongGameFlow flow;
    private Page page = Page.MAIN;
    private PongSessionController game;
    private boolean closed;
    private PongOptions options = PongOptions.DEFAULT;

    /**
     * Creates navigation at MAIN without starting a session.
     * @param width game drawing width in pixels
     * @param height game drawing height in pixels
     */
    public PongNavigation(int width, int height) {
        flow = new PongGameFlow(width, height);
    }

    /**
     * Releases the old session before entering a destination. GAME always creates
     * a fresh, stopped session with the captured setup; other pages own no game.
     * @param destination non-null implemented destination
     * @throws IllegalStateException if navigation has been closed
     * @throws NullPointerException if destination is null
     */
    public void navigate(Page destination) {
        if (closed) {
            throw new IllegalStateException("Navigation is closed");
        }
        Objects.requireNonNull(destination, "destination");
        flow.leaveGame();
        game = destination == Page.GAME ? flow.openGame(options) : null;
        page = destination;
    }

    /**
     * Selects the setup for future games without mutating an existing match.
     * @param options non-null setup selected before Play
     * @throws IllegalStateException if navigation is closed
     * @throws NullPointerException if options is null
     */
    public void selectOptions(PongOptions options) {
        if (closed) throw new IllegalStateException("Navigation is closed");
        this.options = Objects.requireNonNull(options, "options");
    }

    /** Returns the setup retained across navigation and New Game.
     * @return immutable selected setup
     */
    public PongOptions options() { return options; }

    /**
     * Returns the selected destination.
     * @return current page, retained after closure for inspection
     */
    public Page page() {
        return page;
    }

    /**
     * Returns the controller owned by the visible game page.
     * @return current live game controller
     * @throws IllegalStateException outside GAME or after closure
     */
    public PongSessionController game() {
        if (closed || game == null) {
            throw new IllegalStateException("No game is open");
        }
        return game;
    }

    /** Stops the owned session and prevents further navigation; idempotent. */
    @Override
    public void close() {
        flow.close();
        game = null;
        closed = true;
    }
}
