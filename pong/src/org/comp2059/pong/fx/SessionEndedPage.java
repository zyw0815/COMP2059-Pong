package org.comp2059.pong.fx;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** The session-ended product owns navigation callbacks and no game session. */
final class SessionEndedPage extends FxPage {
    private final Button play = new Button("New Game");
    private final Button exit = new Button("Exit");
    private final Runnable newGame;

    SessionEndedPage(Runnable newGame) {
        this(new VBox(18), newGame);
    }

    private SessionEndedPage(VBox root, Runnable newGame) {
        super(root);
        this.newGame = newGame;
        root.getChildren().addAll(new Label("Pong - session ended"), play, exit);
        root.setAlignment(Pos.CENTER);
        root.setPrefSize(PongView.FIELD_WIDTH + 24.0, PongView.FIELD_HEIGHT + 110.0);
    }

    @Override
    void bind(Scene scene, Stage stage) {
        play.setOnAction(event -> newGame.run());
        exit.setOnAction(event -> stage.close());
    }

    @Override
    void release() {
        play.setOnAction(null);
        exit.setOnAction(null);
    }
}
