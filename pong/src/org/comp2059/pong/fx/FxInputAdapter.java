package org.comp2059.pong.fx;

import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.control.PaddleInput;

/** Converts JavaFX events into logical paddle input on the JavaFX application thread. */
final class FxInputAdapter implements EventHandler<KeyEvent>, AutoCloseable {
    private final PaddleInput input;
    private final Runnable refresh;
    private boolean closed;
    private final BackgroundSettings settings;

    /**
     * Maps default Q/A and arrow bindings to logical held input.
     * @param input game input destination
     * @param refresh view refresh requested after an accepted key press
     */
    FxInputAdapter(PaddleInput input, Runnable refresh) {
        this(input, refresh, new BackgroundSettings(null));
    }

    /**
     * Maps the window's configurable bindings to logical held input.
     * @param input game input destination
     * @param refresh view refresh requested after an accepted key press
     * @param settings live key mappings
     */
    FxInputAdapter(PaddleInput input, Runnable refresh, BackgroundSettings settings) {
        this.settings = settings;
        this.input = input;
        this.refresh = refresh;
    }

    @Override
    public void handle(KeyEvent event) {
        if (closed) {
            return;
        }
        Control control = controlFor(event.getCode());
        if (control != null && event.getEventType() == KeyEvent.KEY_PRESSED) {
            input.press(control);
            refresh.run();
            event.consume();
        } else if (control != null && event.getEventType() == KeyEvent.KEY_RELEASED) {
            input.release(control);
            event.consume();
        }
    }

    /**
     * Clears held input when an open adapter's window loses focus.
     * @param focused whether the window currently has focus
     */
    void focusChanged(boolean focused) {
        if (!closed && !focused) {
            input.clearHeldControls();
        }
    }

    private Control controlFor(KeyCode code) {
        Control[] controls = {Control.LEFT_UP, Control.LEFT_DOWN, Control.RIGHT_UP, Control.RIGHT_DOWN};
        for (int i = 0; i < settings.keys.length; i++) if (settings.keys[i] == code) return controls[i];
        return null;
    }

    /** Rejects further events and clears held input; safe to call repeatedly. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            input.clearHeldControls();
        }
    }
}
