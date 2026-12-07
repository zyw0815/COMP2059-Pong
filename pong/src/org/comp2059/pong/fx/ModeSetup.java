package org.comp2059.pong.fx;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PongOptions.Difficulty;
import org.comp2059.pong.PongOptions.Mode;
import org.comp2059.pong.PowerUpEffects.Type;

/** Match-specific controls use the existing menu palette and capture options before Play. */
final class ModeSetup extends VBox {
    private final RadioButton easy = new RadioButton("Easy");
    private final RadioButton hard = new RadioButton("Hard");
    private final CheckBox items = new CheckBox("Use power-ups");
    private final HBox difficulties = new HBox(12, easy, hard);
    private final Label explanation = text("", 15);
    private final GridPane legend = new GridPane();
    private final Consumer<PongOptions> changed;
    private PongOptions options;

    ModeSetup(PongOptions options, Consumer<PongOptions> changed) {
        this.options = options;
        this.changed = changed;
        setSpacing(14);
        setMinWidth(500);
        setMaxWidth(500);
        ToggleGroup difficulty = new ToggleGroup();
        easy.setToggleGroup(difficulty);
        hard.setToggleGroup(difficulty);
        MenuStyle.setupChoice(easy);
        MenuStyle.setupChoice(hard);
        easy.setSelected(options.getDifficulty() == Difficulty.EASY);
        hard.setSelected(options.getDifficulty() == Difficulty.HARD);
        items.setSelected(options.hasPowerUps());
        items.setMinHeight(42);
        items.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 20px; -fx-text-fill: "
                + MenuStyle.MENU_TEXT + "; -fx-focus-color: " + MenuStyle.MENU_MINT
                + "; -fx-faint-focus-color: transparent; -fx-cursor: hand;");
        easy.setOnAction(event -> update());
        hard.setOnAction(event -> update());
        items.setOnAction(event -> update());
        legend.setHgap(18);
        legend.setVgap(16);
        Type[] types = Type.values();
        for (int i = 0; i < types.length; i++) {
            Type type = types[i];
            HBox entry = new HBox(10, PowerUpIcons.icon(type),
                    text(PowerUpIcons.name(type) + "  x" + type.getMultiplier(), 15));
            entry.setAlignment(Pos.CENTER_LEFT);
            entry.setMinWidth(230);
            legend.add(entry, i % 2, i / 2);
        }
        Label note = text("Catch with your paddle. Size/unused charge lasts 6s.\n"
                + "A speed charge affects your next hit, then is consumed.\n"
                + "A point clears items/effects; pause freezes their timers.", 15);
        getChildren().addAll(MenuStyle.label("Match setup", 24, MenuStyle.MENU_TEXT, false),
                text("Computer difficulty", 16), difficulties, explanation, items, legend, note);
        refresh();
    }

    void selectMode(Mode mode) {
        options = new PongOptions(mode, options.getDifficulty(), items.isSelected());
        refresh();
        changed.accept(options);
    }

    List<ButtonBase> controls() { return Arrays.asList(easy, hard, items); }

    private void update() {
        options = new PongOptions(options.getMode(), hard.isSelected() ? Difficulty.HARD : Difficulty.EASY,
                items.isSelected());
        refresh();
        changed.accept(options);
    }

    private void refresh() {
        difficulties.setDisable(!options.isComputer());
        if (!options.isComputer()) explanation.setText("Select Vs Computer to choose a difficulty.");
        else {
            Difficulty selected = options.getDifficulty();
            String behaviour = selected == Difficulty.EASY ? "Relaxed tracking" : "Imperfect anticipation";
            explanation.setText(behaviour + "  |  " + selected.getReactionMillis() + "ms reaction  |  "
                    + selected.getPaddleSpeed() + "px/s");
        }
        legend.setOpacity(items.isSelected() ? 1 : .45);
    }

    private static Label text(String text, int size) {
        Label label = MenuStyle.label(text, size, MenuStyle.MENU_MUTED, false);
        label.setWrapText(true);
        label.setMaxWidth(490);
        return label;
    }
}
