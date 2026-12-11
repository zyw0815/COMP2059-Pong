package org.comp2059.pong.fx;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongSessionController;

/** The game product owns its view and controller and starts its fresh session when bound. */
final class GamePage extends FxPage {
    private final PongView view;
    private final PongSessionController game;
    private final Runnable newGame;
    private final Runnable home;
    private FxPongController controller;
    private LocalRecords.Capture capture;
    private org.comp2059.pong.RoundObserver recordedRound;

    GamePage(PongSessionController game, Runnable newGame, Runnable home) {
        this(new PongView(), game, newGame, home);
    }

    private GamePage(PongView view, PongSessionController game, Runnable newGame, Runnable home) {
        super(view);
        this.view = view;
        this.game = game;
        this.newGame = newGame;
        this.home = home;
    }

    GamePage(PongSessionController game, Runnable newGame, Runnable home, LocalRecords.Capture capture) {
        this(game, newGame, home);
        this.capture = capture;
        view.setNames(capture.match.first, capture.match.second);
    }

    @Override
    void bind(Scene scene, Stage stage) {
        if (capture != null) {
            recordedRound = result -> {
                capture.classic(result, game.snapshot().getActiveNanos());
                view.setRecordNotice(capture.notice());
            };
            game.addRoundObserver(recordedRound);
        }
        controller = new FxPongController(game, view, scene, stage);
        view.newGame.setOnAction(event -> newGame.run());
        view.home.setOnAction(event -> home.run());
        view.continueGame.setOnAction(event -> newGame.run());
        view.mainMenu.setOnAction(event -> home.run());
        controller.start();
    }

    @Override
    void release() {
        if (controller != null) {
            controller.close();
        }
        if (recordedRound != null) game.removeRoundObserver(recordedRound);
        game.close();
    }
}
