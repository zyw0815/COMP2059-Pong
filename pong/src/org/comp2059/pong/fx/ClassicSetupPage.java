package org.comp2059.pong.fx;

import javafx.scene.layout.VBox;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PongOptions.Mode;
import org.comp2059.pong.PongOptions.Difficulty;
import org.comp2059.pong.control.PongNavigation;

/** Captures classic player, difficulty and item choices before Play; Back retains every choice. */
final class ClassicSetupPage extends MatchSetupPage {
    private final PongNavigation navigation;
    private final SetupControls.Choice players;
    private final SetupControls.Choice difficulty;
    private final SetupControls.PowerUps items;
    private final VBox difficultySection;
    private NameInputs names;

    ClassicSetupPage(PongNavigation navigation, Runnable start, Runnable back) {
        super(new ModeLayout("Game Mode / Classic Pong", "Classic Pong", "Set up your match"),
                new ModePreview(false, false), "Match preview", back);
        this.navigation = navigation;
        PongOptions options = navigation.options();
        players = new SetupControls.Choice("Two players", "Vs Computer", options.isComputer(), value -> update());
        difficulty = new SetupControls.Choice("Easy", "Hard", options.getDifficulty() == Difficulty.HARD,
                value -> update());
        items = new SetupControls.PowerUps(options.hasPowerUps(), value -> update());
        difficultySection = ModeLayout.section("Difficulty", difficulty);
        layout.body.getChildren().addAll(ModeLayout.section("Players", players), difficultySection);
        controls.addAll(players.controls());
        controls.addAll(difficulty.controls());
        addPowerUps(items, "Long / short paddle: ×1.5 / ×0.5 for 6 active seconds.\n\n"
                + "Fast / slow shots charge your next hit for up to 6 active seconds. "
                + "The shot ends after 6 active seconds or when the opponent returns it; walls retain it. Fast can reach 1170 px/s.\n\n"
                + "Scoring clears all pickups and effects. Pause freezes effect timers. "
                + "Active Fast balls are blue; Slow balls are yellow; ordinary balls are white.");
        play.setOnAction(event -> start.run());
        refresh();
    }

    ClassicSetupPage(PongNavigation navigation, Runnable start, Runnable back,
                     String first, String second, java.util.function.BiConsumer<String, String> change) {
        this(navigation, start, back);
        names = addNames(first, second, change);
        names.configuration(false, navigation.options().isComputer());
        play.setOnAction(event -> { if (names.valid()) start.run(); });
    }

    private void update() {
        navigation.selectOptions(new PongOptions(players.second.isSelected() ? Mode.COMPUTER : Mode.LOCAL,
                difficulty.second.isSelected() ? Difficulty.HARD : Difficulty.EASY, items.toggle.isSelected()));
        refresh();
    }

    private void refresh() {
        PongOptions options = navigation.options();
        if (names != null) names.configuration(false, options.isComputer());
        difficultySection.setVisible(options.isComputer());
        difficultySection.setManaged(options.isComputer());
        difficulty.first.setVisible(options.isComputer());
        difficulty.second.setVisible(options.isComputer());
        String level = options.getDifficulty() == Difficulty.HARD ? "Hard" : "Easy";
        String match = options.isComputer() ? "Vs Computer · " + level : "Two players";
        summary.setText(match + " · Power-ups " + (options.hasPowerUps() ? "on" : "off"));
        keys.setText(options.isComputer() ? "Q / A  Move" : "Q / A  Left player     ↑ / ↓  Right player");
    }

}
