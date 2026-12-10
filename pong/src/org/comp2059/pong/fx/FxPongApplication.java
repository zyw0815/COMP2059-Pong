package org.comp2059.pong.fx;

import javafx.application.Application;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongNavigation;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.history.DataFiles;
import org.comp2059.pong.history.HistoryStore;
import org.comp2059.pong.history.MatchIdentity;
import org.comp2059.pong.control.PongNavigation.Page;

/** Runs classic Pong and solo/cooperative Breakout with window-local sessions and explicit disposal. */
public final class FxPongApplication extends Application {
    private final PongNavigation navigation = new PongNavigation(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private final ScreenCreator gameScreen = new GameScreenCreator();
    private final ScreenCreator mainScreen = new NavigationScreenCreator();
    private boolean selectedBreakout;
    private final ScreenCreator modeScreen = new ModeSelectionCreator();
    private final ScreenCreator classicSetup = new ClassicSetupCreator();
    private final ScreenCreator optionScreen = new BackgroundCreator();
    private final ScreenCreator infoScreen = new InfoCreator();
    private final ScreenCreator breakoutSetup = new BreakoutSetupCreator();
    private final ScreenCreator recordsScreen = new RecordsCreator();
    private final ScreenCreator breakoutGame = new BreakoutGameCreator();
    private final LocalRecords records = new LocalRecords(new HistoryStore(
            DataFiles.directory().resolve("history.csv")));
    private final BackgroundSettings settings = new BackgroundSettings(
            DataFiles.directory().resolve("settings.properties"));
    private String firstName = "Player 1";
    private String secondName = "Player 2";
    private boolean cooperative;
    private boolean breakoutItems = true;
    private FxPage page;
    private UiRuntime presentation;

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
        presentation = new UiRuntime(stage, settings);
        javafx.scene.Scene scene = new javafx.scene.Scene(new javafx.scene.layout.StackPane(), FxPage.WIDTH, FxPage.HEIGHT);
        stage.setScene(scene);
        presentation.install(scene);
        mainScreen.show(stage);
        stage.show();
        presentation.apply(scene);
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
            presentation.apply(stage.getScene());
        }

        abstract FxPage createPage(Stage stage);
    }

    private final class GameScreenCreator extends ScreenCreator {
        GameScreenCreator() {
            super(Page.GAME);
        }

        @Override
        FxPage createPage(Stage stage) {
            PongOptions options = navigation.options();
            MatchIdentity identity = new MatchIdentity(
                    firstName, options.isComputer() ? "Computer" : secondName,
                    options.isComputer() ? MatchIdentity.Mode.COMPUTER
                            : MatchIdentity.Mode.LOCAL,
                    options.isComputer() ? options.getDifficulty().name() : "NONE", options.hasPowerUps());
            return new GamePage(navigation.game(), () -> gameScreen.show(stage), () -> mainScreen.show(stage), records.begin(identity));
        }
    }

    private final class NavigationScreenCreator extends ScreenCreator {
        NavigationScreenCreator() {
            super(Page.MAIN);
        }

        @Override
        FxPage createPage(Stage stage) {
            Runnable start = () -> modeScreen.show(stage);
            NavigationPage.Actions actions = new NavigationPage.Actions(start,
                    () -> optionScreen.show(stage), () -> infoScreen.show(stage), stage::close);
            actions.records = () -> recordsScreen.show(stage);
            return new NavigationPage(actions);
        }
    }

    private final class InfoCreator extends ScreenCreator {
        InfoCreator() { super(Page.INFO); }
        @Override FxPage createPage(Stage stage) { return new InfoPage(() -> mainScreen.show(stage)); }
    }

    private final class BackgroundCreator extends ScreenCreator {
        BackgroundCreator() { super(Page.OPTION); }
        @Override FxPage createPage(Stage stage) { return new BackgroundPage(settings, () -> mainScreen.show(stage)); }
    }

    private final class RecordsCreator extends ScreenCreator {
        RecordsCreator() { super(Page.RECORDS); }
        @Override FxPage createPage(Stage stage) { return new RecordsPage(records, () -> mainScreen.show(stage)); }
    }

    private final class ModeSelectionCreator extends ScreenCreator {
        ModeSelectionCreator() { super(Page.MODE); }

        @Override FxPage createPage(Stage stage) {
            return new ModeSelectionPage(selectedBreakout, value -> selectedBreakout = value,
                    () -> classicSetup.show(stage), () -> breakoutSetup.show(stage),
                    () -> mainScreen.show(stage));
        }
    }

    private final class ClassicSetupCreator extends ScreenCreator {
        ClassicSetupCreator() { super(Page.CLASSIC_SETUP); }

        @Override FxPage createPage(Stage stage) {
            return new ClassicSetupPage(navigation, () -> gameScreen.show(stage), () -> modeScreen.show(stage),
                    firstName, secondName, FxPongApplication.this::namesChanged);
        }
    }

    private final class BreakoutSetupCreator extends ScreenCreator {
        BreakoutSetupCreator() { super(Page.BREAKOUT_SETUP); }

        @Override
        FxPage createPage(Stage stage) {
            return new BreakoutSetupPage(cooperative, breakoutItems, (coop, items) -> {
                cooperative = coop;
                breakoutItems = items;
            }, () -> breakoutGame.show(stage), () -> modeScreen.show(stage),
                    new NameInputs(firstName, secondName, FxPongApplication.this::namesChanged));
        }
    }

    private final class BreakoutGameCreator extends ScreenCreator {
        BreakoutGameCreator() { super(Page.BREAKOUT_GAME); }

        @Override
        FxPage createPage(Stage stage) {
            MatchIdentity identity = new MatchIdentity(
                    firstName, cooperative ? secondName : "", cooperative
                    ? MatchIdentity.Mode.COOPERATIVE : MatchIdentity.Mode.SOLO,
                    "NONE", breakoutItems);
            return new BreakoutPage(cooperative, breakoutItems,
                    () -> breakoutGame.show(stage), () -> mainScreen.show(stage), records.begin(identity));
        }
    }

    private void namesChanged(String first, String second) { firstName = first; secondName = second; }

    private void detachPage() {
        if (page != null) {
            page.close();
            page = null;
        }
    }

    private void close() {
        detachPage();
        navigation.close();
        if (presentation != null) presentation.close();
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
