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

    /**
     * Creates classic match choices from the retained navigation setup.
     * @param navigation owner of the selected player, difficulty and power-up options
     * @param start action invoked by Play
     * @param back action invoked by Back or Escape
     */
    ClassicSetupPage(PongNavigation navigation, Runnable start, Runnable back) {
        super(new ModeLayout("Classic Pong", "Configure this match."),
                new ModePreview(false, false), back);
        this.navigation = navigation;
        PongOptions options = navigation.options();
        players = new SetupControls.Choice("Local", "Computer", options.isComputer(), value -> update());
        difficulty = new SetupControls.Choice("Easy", "Hard", options.getDifficulty() == Difficulty.HARD,
                value -> update());
        items = new SetupControls.PowerUps(options.hasPowerUps(), value -> update());
        difficultySection = ModeLayout.section("Difficulty", difficulty);
        layout.body.getChildren().addAll(ModeLayout.section("Players", players), difficultySection);
        controls.addAll(players.controls());
        controls.addAll(difficulty.controls());
        addPowerUps(items);
        play.setOnAction(event -> start.run());
        refresh();
    }

    /**
     * Creates classic setup with participant names validated before Play.
     * @param navigation owner of the retained match options
     * @param start action invoked after valid names are confirmed
     * @param back action invoked by Back or Escape
     * @param first initial player-one name
     * @param second initial player-two name
     * @param change callback receiving both names after edits
     */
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
    }

}
