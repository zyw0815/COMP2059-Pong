package org.comp2059.pong.fx;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongSessionController;

/** The game product owns its view, session and JavaFX controller. */
final class GamePage extends FxPage {
    private final PongView view;
    private final PongSessionController game;
    private final Runnable leave;
    private FxPongController controller;

    GamePage(PongSessionController game, Runnable leave) {
        this(new PongView(), game, leave);
    }

    private GamePage(PongView view, PongSessionController game, Runnable leave) {
        super(view);
        this.view = view;
        this.game = game;
        this.leave = leave;
    }

    @Override
    void bind(Scene scene, Stage stage) {
        controller = new FxPongController(game, view, scene, stage);
        view.leave.setOnAction(event -> leave.run());
    }

    @Override
    void release() {
        if (controller != null) {
            controller.close();
        }
        game.close();
    }
}
