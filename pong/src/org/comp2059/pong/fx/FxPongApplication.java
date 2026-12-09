package org.comp2059.pong.fx;

import javafx.application.Application;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongNavigation;
import org.comp2059.pong.control.PongNavigation.Page;

/** Runs classic Pong and solo/cooperative Breakout with window-local sessions and explicit disposal. */
public final class FxPongApplication extends Application {
    private final PongNavigation navigation = new PongNavigation(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private final ScreenCreator gameScreen = new GameScreenCreator();
    private final ScreenCreator mainScreen = new NavigationScreenCreator(Page.MAIN);
    private final ScreenCreator modeScreen = new ModeSelectionCreator();
    private final ScreenCreator classicSetup = new ClassicSetupCreator();
    private final ScreenCreator optionScreen = new NavigationScreenCreator(Page.OPTION);
    private final ScreenCreator infoScreen = new NavigationScreenCreator(Page.INFO);
    private final ScreenCreator breakoutSetup = new BreakoutSetupCreator();
    private final ScreenCreator breakoutGame = new BreakoutGameCreator();
    private boolean cooperative;
    private boolean breakoutItems = true;
    private FxPage page;

    /** Creates an application whose window resources are initialized in {@link #start(Stage)}. */
    public FxPongApplication() {
        // JavaFX constructs this entry point before start(Stage) creates the window resources.
    }

    /**
     * Opens MAIN on the JavaFX application thread without starting a game session.
     * @param stage the window supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle("Pong - JavaFX");
        stage.setResizable(false);
        stage.setOnHidden(event -> close());
        mainScreen.show(stage);
        stage.show();
    }

    /** Creator delegates product construction; page display is the separate template. */
    private abstract class ScreenCreator {
        private final Page destination;

        ScreenCreator(Page destination) {
            this.destination = destination;
        }

        final void show(Stage stage) {
            detachPage();
            navigation.navigate(destination);
            page = createPage(stage);
            page.show(stage);
        }

        abstract FxPage createPage(Stage stage);
    }

    private final class GameScreenCreator extends ScreenCreator {
        GameScreenCreator() {
            super(Page.GAME);
        }

        @Override
        FxPage createPage(Stage stage) {
            return new GamePage(navigation.game(), () -> gameScreen.show(stage), () -> mainScreen.show(stage));
        }
    }

    private final class NavigationScreenCreator extends ScreenCreator {
        NavigationScreenCreator(Page destination) {
            super(destination);
        }

        @Override
        FxPage createPage(Stage stage) {
            Runnable start = () -> modeScreen.show(stage);
            return new NavigationPage(new NavigationPage.Actions(start,
                    () -> optionScreen.show(stage), () -> infoScreen.show(stage),
                    () -> mainScreen.show(stage), stage::close), navigation);
        }
    }

    private final class ModeSelectionCreator extends ScreenCreator {
        ModeSelectionCreator() { super(Page.MODE); }

        @Override FxPage createPage(Stage stage) {
            return new ModeSelectionPage(() -> classicSetup.show(stage), () -> breakoutSetup.show(stage),
                    () -> mainScreen.show(stage));
        }
    }

    private final class ClassicSetupCreator extends ScreenCreator {
        ClassicSetupCreator() { super(Page.CLASSIC_SETUP); }

        @Override FxPage createPage(Stage stage) {
            return new ClassicSetupPage(navigation, () -> gameScreen.show(stage), () -> modeScreen.show(stage));
        }
    }

    private final class BreakoutSetupCreator extends ScreenCreator {
        BreakoutSetupCreator() { super(Page.BREAKOUT_SETUP); }

        @Override
        FxPage createPage(Stage stage) {
            return new BreakoutSetupPage(cooperative, breakoutItems, (coop, items) -> {
                cooperative = coop;
                breakoutItems = items;
            }, () -> breakoutGame.show(stage), () -> modeScreen.show(stage));
        }
    }

    private final class BreakoutGameCreator extends ScreenCreator {
        BreakoutGameCreator() { super(Page.BREAKOUT_GAME); }

        @Override
        FxPage createPage(Stage stage) {
            return new BreakoutPage(cooperative, breakoutItems,
                    () -> breakoutGame.show(stage), () -> mainScreen.show(stage));
        }
    }

    private void detachPage() {
        if (page != null) {
            page.close();
            page = null;
        }
    }

    private void close() {
        detachPage();
        navigation.close();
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
