package org.comp2059.pong.fx;

import java.util.Arrays;
import java.util.function.Consumer;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Explicit mode selection; hover and keyboard focus never change the chosen game. */
final class ModeSelectionPage extends FxPage {
    private static final String CLASSIC = "Classic Pong";
    private static final String BOSS = "Breakout / Boss";
    private final ModePreview preview;
    private final Label previewTitle;
    private final SetupControls.Choice modes;
    private final Button next = ModeLayout.action("Next", true);
    private final Button back = ModeLayout.action("Back", false);
    private final Runnable home;
    private MenuKeyboard keyboard;

    /**
     * Creates explicit classic/Boss selection with an independent static preview.
     * @param breakout whether Breakout/Boss starts selected
     * @param selection receives true for Breakout/Boss or false for classic
     * @param classicAction action invoked by Next when classic is selected
     * @param breakoutAction action invoked by Next when Breakout/Boss is selected
     * @param home action invoked by Back or Escape
     */
    ModeSelectionPage(boolean breakout, Consumer<Boolean> selection, Runnable classicAction, Runnable breakoutAction, Runnable home) {
        this(new ModeLayout("Game Mode", "Choose a game for this session."), breakout, selection, classicAction, breakoutAction, home);
    }
    private ModeSelectionPage(ModeLayout root, boolean breakout, Consumer<Boolean> selection,
                              Runnable classicAction, Runnable breakoutAction, Runnable home) {
        super(root); this.home = home;
        preview = new ModePreview(breakout, false);
        previewTitle = MenuStyle.label(breakout ? BOSS : CLASSIC, 21, MenuStyle.MENU_TEXT, true);
        modes = new SetupControls.Choice(CLASSIC, BOSS, breakout, value -> {
            selection.accept(value); preview.select(Boolean.TRUE.equals(value), false);
            previewTitle.setText(Boolean.TRUE.equals(value) ? BOSS : CLASSIC);
        });
        modes.setSpacing(4);
        for (javafx.scene.control.ToggleButton button : new javafx.scene.control.ToggleButton[] {modes.first, modes.second}) {
            button.setAccessibleText(button.getText()); button.setMinHeight(42); button.setPrefWidth(MenuStyle.LEFT);
            button.setAlignment(javafx.geometry.Pos.CENTER_LEFT); button.setStyle("-fx-padding: 8 10; -fx-font-size: 18.4px;");
        }
        next.setMaxWidth(Double.MAX_VALUE); next.setPrefWidth(MenuStyle.LEFT); next.setMinHeight(42);
        MenuStyle.trailingArrow(next, "→");
        modes.getChildren().clear();
        root.body.getChildren().addAll(next, back);
        root.body.setSpacing(4);
        VBox choices = new VBox(4, modes.first, modes.second);
        root.body.getChildren().add(0, choices);
        root.left.getChildren().removeAll(root.space, root.actions);
        root.preview.getChildren().addAll(previewTitle, preview);
        next.setOnAction(event -> { if (modes.second.isSelected()) breakoutAction.run(); else classicAction.run(); });
        back.setOnAction(event -> home.run());
    }
    @Override void bind(Scene scene, Stage stage) {
        keyboard = new MenuKeyboard(scene, Arrays.asList(modes.first, modes.second, next, back),
                modes.second.isSelected() ? modes.second : modes.first, home);
    }
    @Override void release() {
        preview.close(); if (keyboard != null) keyboard.close();
        modes.first.setOnAction(null); modes.second.setOnAction(null); next.setOnAction(null); back.setOnAction(null);
    }
}
