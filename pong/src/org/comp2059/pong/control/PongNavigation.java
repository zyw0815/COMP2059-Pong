package org.comp2059.pong.control;

import java.util.Objects;

/** Owns page selection and the sole playable session on the UI thread. */
public final class PongNavigation implements AutoCloseable {
    /** Destinations currently supported by the application. */
    public enum Page {
        /** Home navigation without an active game. */ MAIN,
        /** Implemented modes available before choosing Play. */ MODE,
        /** Presentation settings, separate from game selection. */ OPTION,
        /** Instructions for the implemented game. */ INFO,
        /** A fresh classic local two-player game. */ GAME,
        /** Navigation after leaving a game. */ ENDED
    }

    private final PongGameFlow flow;
    private Page page = Page.MAIN;
    private PongSessionController game;
    private boolean closed;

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
     * a fresh, stopped local two-player session; other pages own no game.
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
        game = destination == Page.GAME ? flow.openGame() : null;
        page = destination;
    }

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
