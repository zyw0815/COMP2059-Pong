package org.comp2059.pong.fx;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongGameFlow;

/** Runs the two-player JavaFX flow with window-local sessions and explicit disposal. */
public final class FxPongApplication extends Application {
    private final PongGameFlow flow = new PongGameFlow(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private FxPongController controller;

    /** Creates an application whose window resources are initialized in {@link #start(Stage)}. */
    public FxPongApplication() {
        // JavaFX constructs this entry point before start(Stage) creates the window resources.
    }

    /**
     * Opens the playable table on the JavaFX application thread.
     * @param stage the window supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle("Pong - JavaFX");
        stage.setResizable(false);
        stage.setOnHidden(event -> close());
        showGame(stage);
        stage.show();
    }

    private void showGame(Stage stage) {
        detachGame();
        PongView view = new PongView();
        Scene scene = new Scene(view);
        controller = new FxPongController(flow.openGame(), view, scene, stage);
        view.leave.setOnAction(event -> showSessionScreen(stage));
        stage.setScene(scene);
        stage.sizeToScene();
    }

    private void showSessionScreen(Stage stage) {
        detachGame();
        Button play = new Button("New Game");
        Button exit = new Button("Exit");
        VBox screen = new VBox(18, new Label("Pong - session ended"), play, exit);
        screen.setAlignment(Pos.CENTER);
        screen.setPrefSize(PongView.FIELD_WIDTH + 24.0, PongView.FIELD_HEIGHT + 110.0);
        play.setOnAction(event -> {
            play.setOnAction(null);
            exit.setOnAction(null);
            showGame(stage);
        });
        exit.setOnAction(event -> stage.close());
        stage.setScene(new Scene(screen));
        stage.sizeToScene();
    }

    private void detachGame() {
        if (controller != null) {
            controller.close();
            controller = null;
        }
        flow.leaveGame();
    }

    private void close() {
        detachGame();
        flow.close();
    }

    /** Releases animation, input handlers and the current session when JavaFX shuts down. */
    @Override
    public void stop() {
        close();
    }

    /**
     * Launches the playable JavaFX application through its standard lifecycle.
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
