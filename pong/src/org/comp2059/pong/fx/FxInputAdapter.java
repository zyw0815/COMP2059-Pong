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

    FxInputAdapter(PaddleInput input, Runnable refresh) {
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

    void focusChanged(boolean focused) {
        if (!closed && !focused) {
            input.clearHeldControls();
        }
    }

    private static Control controlFor(KeyCode code) {
        switch (code) {
            case Q: return Control.LEFT_UP;
            case A: return Control.LEFT_DOWN;
            case UP: return Control.RIGHT_UP;
            case DOWN: return Control.RIGHT_DOWN;
            default: return null;
        }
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
