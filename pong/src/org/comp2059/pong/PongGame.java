package org.comp2059.pong;

/** Retained Swing lifecycle facade for launch, Reset and programmatic closure. */
public class PongGame {
    private GameFrame window;

    /** Creates a facade whose window is opened by {@link #run()}. */
    public PongGame() {
        // The window is created only when the caller explicitly starts this facade.
    }

    /** Creates and displays a new Swing window. */
    public void run(){
        window = new GameFrame();
    }

    /**
     * Closes the running window and releases its game timer and held controls.
     * Call on the event-dispatch thread after {@link #run()}.
     */
    public void close(){
        window.close();
    }

    /** Resets the current window on the event-dispatch thread after {@link #run()}. */
    public void reset(){
        window.reset();
    }
}
