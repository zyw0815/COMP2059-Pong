package org.comp2059.pong.fx;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.comp2059.pong.ScoreObserver;
import org.comp2059.pong.RoundObserver;
import org.comp2059.pong.control.PongSessionController;

/** Adapts JavaFX events and pulses to one session on the JavaFX application thread. */
final class FxPongController implements AutoCloseable {
    private final PongSessionController game;
    private final PongView view;
    private final Scene scene;
    private final Stage stage;
    private final ScoreObserver scores;
    private final FxInputAdapter input;
    private final RoundObserver rounds;
    private final EventHandler<KeyEvent> keys;
    private long servePresentation = -1;
    private final ChangeListener<Boolean> focus;
    private final AnimationTimer animation;
    private boolean closed;

    FxPongController(PongSessionController game, PongView view, Scene scene, Stage stage) {
        this.game = game;
        input = new FxInputAdapter(game, this::render);
        keys = event -> {
            if (!view.isResultVisible()) input.handle(event);
        };
        rounds = result -> {
            view.showRound(result);
            servePresentation = game.holdServeForPresentation();
        };
        game.addRoundObserver(rounds);
        focus = (property, before, focused) -> input.focusChanged(Boolean.TRUE.equals(focused));
        this.view = view;
        scores = view::showScores;
        game.addScoreObserver(scores);
        this.scene = scene;
        this.stage = stage;
        animation = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render();
                game.pulse();
                render();
            }
        };
        scene.addEventFilter(KeyEvent.KEY_PRESSED, keys);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, keys);
        stage.focusedProperty().addListener(focus);
        view.start.setOnAction(event -> start());
        view.reset.setOnAction(event -> {
            animation.stop();
            game.reset();
            servePresentation = -1;
            view.clearPresentation();
            render();
            view.canvas.requestFocus();
        });
        view.continueGame.setOnAction(event -> {
            view.clearPresentation();
            servePresentation = -1;
            if (game.snapshot().getMatchWinner() != 0) {
                game.reset();
                start();
            } else if (game.nextGame()) {
                animation.start();
                render();
                view.canvas.requestFocus();
            }
        });
        render();
    }

    /** Starts the visible fresh game or resumes it after Reset on the UI thread. */
    void start() {
        if (closed) throw new IllegalStateException("The game page is closed");
        game.start();
        animation.start();
        render();
        view.canvas.requestFocus();
    }

    private void render() {
        view.render(game.snapshot(), game.isRunning(), game.isWaitingForServe(), game.getServeCountdown());
        if (servePresentation >= 0 && view.isScoreHidden()
                && game.completeServePresentation(servePresentation)) {
            servePresentation = -1;
        }
    }

    /** Stops the pulse and removes this controller's handlers before disposal. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            animation.stop();
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, keys);
            scene.removeEventFilter(KeyEvent.KEY_RELEASED, keys);
            stage.focusedProperty().removeListener(focus);
            view.start.setOnAction(null);
            view.reset.setOnAction(null);
            view.leave.setOnAction(null);
            view.continueGame.setOnAction(null);
            view.mainMenu.setOnAction(null);
            view.clearPresentation();
            game.removeRoundObserver(rounds);
            game.removeScoreObserver(scores);
            game.close();
            input.close();
        }
    }
}
