package org.comp2059.pong.fx;

import java.util.Arrays;
import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.comp2059.pong.RoundObserver;
import org.comp2059.pong.control.PongSessionController;

/** Adapts JavaFX events and pulses to one session on the JavaFX application thread. */
final class FxPongController implements AutoCloseable {
    private final PongSessionController game;
    private final PongView view;
    private final Scene scene;
    private final Stage stage;
    private final FxInputAdapter input;
    private final RoundObserver rounds;
    private final EventHandler<KeyEvent> keys;
    private long servePresentation = -1;
    private final ChangeListener<Boolean> focus;
    private final AnimationTimer animation;
    private boolean closed;
    private boolean escapeHeld;
    private MenuKeyboard overlayKeys;
    private int overlayMode;

    FxPongController(PongSessionController game, PongView view, Scene scene, Stage stage) {
        this.game = game;
        input = new FxInputAdapter(game, this::render);
        keys = this::handleKey;
        rounds = result -> {
            view.showRound(result);
            servePresentation = game.holdServeForPresentation();
        };
        game.addRoundObserver(rounds);
        focus = (property, before, focused) -> {
            input.focusChanged(Boolean.TRUE.equals(focused));
            if (!Boolean.TRUE.equals(focused)) escapeHeld = false;
        };
        this.view = view;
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
        view.start.setOnAction(event -> {
            closeMenu();
            if (!game.isRunning()) start();
        });
        view.reset.setOnAction(event -> {
            animation.stop();
            game.reset();
            if (view.isMenuVisible()) game.pause();
            servePresentation = -1;
            view.clearPresentation();
            render();
            view.start.requestFocus();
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

    private void handleKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            if (event.getEventType() == KeyEvent.KEY_RELEASED) escapeHeld = false;
            else if (!escapeHeld) {
                escapeHeld = true;
                toggleMenu();
            }
            event.consume();
        } else if (!view.isMenuVisible() && !view.isResultVisible()) input.handle(event);
    }

    private void toggleMenu() {
        if (view.isMenuVisible()) closeMenu();
        else {
            game.pause();
            view.setMenuVisible(true);
            render();
            if (view.start.isDisabled()) view.reset.requestFocus();
            else view.start.requestFocus();
        }
    }

    private void closeMenu() {
        view.setMenuVisible(false);
        game.resume();
        render();
        if (view.isResultVisible()) view.continueGame.requestFocus();
        else view.canvas.requestFocus();
    }

    private void render() {
        view.render(game.snapshot(), game.isRunning(), game.isWaitingForServe(), game.getServeCountdown());
        refreshOverlayKeys();
        if (servePresentation >= 0 && view.isScoreHidden()
                && game.completeServePresentation(servePresentation)) {
            servePresentation = -1;
        }
    }

    private void refreshOverlayKeys() {
        int mode = 0;
        if (view.isMenuVisible()) mode = 1;
        else if (view.isResultVisible()) mode = 2;
        if (mode == overlayMode) return;
        if (overlayKeys != null) overlayKeys.close();
        overlayMode = mode;
        if (mode == 1) {
            overlayKeys = new MenuKeyboard(scene,
                    Arrays.asList(view.start, view.reset, view.newGame, view.home, view.exit),
                    view.start.isDisabled() ? view.reset : view.start, null);
        } else if (mode == 2) {
            overlayKeys = new MenuKeyboard(scene,
                    Arrays.asList(view.continueGame, view.mainMenu), view.continueGame, null);
        } else overlayKeys = null;
    }

    /** Stops the pulse and removes this controller's handlers before disposal. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            animation.stop();
            if (overlayKeys != null) overlayKeys.close();
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, keys);
            scene.removeEventFilter(KeyEvent.KEY_RELEASED, keys);
            stage.focusedProperty().removeListener(focus);
            view.start.setOnAction(null);
            view.reset.setOnAction(null);
            view.newGame.setOnAction(null);
            view.home.setOnAction(null);
            view.exit.setOnAction(null);
            view.continueGame.setOnAction(null);
            view.mainMenu.setOnAction(null);
            view.clearPresentation();
            game.removeRoundObserver(rounds);
            game.close();
            input.close();
        }
    }
}
