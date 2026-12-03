package org.comp2059.pong;

/** Retained command-line entry point for the original Swing application. */
public final class Main {
    private Main() {
        // This class supplies an entry point, not an application instance.
    }

    /**
     * Opens the retained Swing game.
     * @param args command-line arguments, unused by this game
     */
    public static void main(String[] args) {
        PongGame demo = new PongGame();
        demo.run();
    }
}
