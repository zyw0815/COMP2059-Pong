package org.comp2059.pong.fx;

import java.util.Arrays;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** The session-ended product owns navigation callbacks and no game session. */
final class SessionEndedPage extends FxPage {
    private final Button play = new Button("New Game");
    private final Button exit = new Button("Exit");
    private final Button home = new Button("Main Menu");
    private final Runnable newGame;
    private final Runnable main;
    private MenuKeyboard keyboard;

    SessionEndedPage(Runnable newGame, Runnable main) {
        this(new BorderPane(), newGame, main);
    }

    private SessionEndedPage(BorderPane root, Runnable newGame, Runnable main) {
        super(root);
        this.newGame = newGame;
        this.main = main;
        MenuStyle.navigationButton(play, true);
        MenuStyle.navigationButton(home, false);
        MenuStyle.navigationButton(exit, false);
        VBox sidebar = MenuStyle.sidebar("Pong", "New game or main menu",
                new VBox(6, play, home, exit));
        MenuStyle.layout(root, sidebar, PongArtwork.staticPreview(), true);
    }

    @Override
    void bind(Scene scene, Stage stage) {
        play.setOnAction(event -> newGame.run());
        exit.setOnAction(event -> stage.close());
        home.setOnAction(event -> main.run());
        keyboard = new MenuKeyboard(scene, Arrays.asList(play, home, exit), play, main);
    }

    @Override
    void release() {
        if (keyboard != null) keyboard.close();
        play.setOnAction(null);
        exit.setOnAction(null);
        home.setOnAction(null);
    }
}
