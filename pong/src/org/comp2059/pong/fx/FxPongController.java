package org.comp2059.pong.fx;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.ScoreObserver;
import org.comp2059.pong.control.PongSessionController;

/** Adapts JavaFX events and pulses to one session on the JavaFX application thread. */
final class FxPongController implements AutoCloseable {
    private final PongSessionController game;
    private final PongView view;
    private final Scene scene;
    private final Stage stage;
    private final ScoreObserver scores;
    private final EventHandler<KeyEvent> pressed = this::keyPressed;
    private final EventHandler<KeyEvent> released = this::keyReleased;
    private final ChangeListener<Boolean> focus;
    private final AnimationTimer animation;
    private boolean closed;

    FxPongController(PongSessionController game, PongView view, Scene scene, Stage stage) {
        this.game = game;
        focus = (property, before, focused) -> {
            if (Boolean.FALSE.equals(focused)) {
                game.clearHeldControls();
            }
        };
        this.view = view;
        scores = view::showScores;
        game.addScoreObserver(scores);
        this.scene = scene;
        this.stage = stage;
        animation = new AnimationTimer() {
            @Override
            public void handle(long now) {
                game.pulse();
                render();
            }
        };
        scene.addEventFilter(KeyEvent.KEY_PRESSED, pressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, released);
        stage.focusedProperty().addListener(focus);
        view.start.setOnAction(event -> {
            game.start();
            animation.start();
            render();
            view.canvas.requestFocus();
        });
        view.reset.setOnAction(event -> {
            animation.stop();
            game.reset();
            render();
        });
        render();
    }

    private void keyPressed(KeyEvent event) {
        Control control = controlFor(event.getCode());
        if (control != null) {
            game.press(control);
            render();
            event.consume();
        }
    }

    private void keyReleased(KeyEvent event) {
        Control control = controlFor(event.getCode());
        if (control != null) {
            game.release(control);
            event.consume();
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

    private void render() {
        view.render(game.snapshot(), game.isRunning(), game.isWaitingForServe());
    }

    /** Stops the pulse and removes this controller's handlers before disposal. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            animation.stop();
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, pressed);
            scene.removeEventFilter(KeyEvent.KEY_RELEASED, released);
            stage.focusedProperty().removeListener(focus);
            view.start.setOnAction(null);
            view.reset.setOnAction(null);
            view.leave.setOnAction(null);
            game.removeScoreObserver(scores);
            game.close();
        }
    }
}
