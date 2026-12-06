package org.comp2059.pong.fx;

import javafx.application.Application;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongGameFlow;

/** Runs the two-player JavaFX flow with window-local sessions and explicit disposal. */
public final class FxPongApplication extends Application {
    private final PongGameFlow flow = new PongGameFlow(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private final ScreenCreator gameScreen = new GameScreenCreator();
    private final ScreenCreator sessionScreen = new SessionScreenCreator();
    private FxPage page;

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
        gameScreen.show(stage);
        stage.show();
    }

    /** Creator delegates product construction; page display is the separate template. */
    private abstract class ScreenCreator {
        final void show(Stage stage) {
            detachPage();
            page = createPage(stage);
            page.show(stage);
        }

        abstract FxPage createPage(Stage stage);
    }

    private final class GameScreenCreator extends ScreenCreator {
        @Override
        FxPage createPage(Stage stage) {
            return new GamePage(flow.openGame(), () -> sessionScreen.show(stage));
        }
    }

    private final class SessionScreenCreator extends ScreenCreator {
        @Override
        FxPage createPage(Stage stage) {
            return new SessionEndedPage(() -> gameScreen.show(stage));
        }
    }

    private void detachPage() {
        if (page != null) {
            page.close();
            page = null;
        }
        flow.leaveGame();
    }

    private void close() {
        detachPage();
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
