package org.comp2059.pong.fx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** JavaFX entry point for the P08.1 slice backed by the shared Pong session. */
public final class FxPongApplication extends Application {
    private FxPongController controller;

    /** Creates an application whose window resources are initialized in {@link #start(Stage)}. */
    public FxPongApplication() {
    }

    /**
     * Creates the session, controller and view on the JavaFX application thread.
     * @param stage the window supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        PongView view = new PongView();
        Scene scene = new Scene(view);
        controller = new FxPongController(view, scene, stage);
        stage.setTitle("Pong - JavaFX");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setOnHidden(event -> controller.close());
        stage.show();
    }

    /** Releases callbacks and held controls when JavaFX shuts down. */
    @Override
    public void stop() {
        if (controller != null) {
            controller.close();
        }
    }

    /**
     * Launches the JavaFX slice through the standard application lifecycle.
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}
