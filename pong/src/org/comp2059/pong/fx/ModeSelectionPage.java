package org.comp2059.pong.fx;

import java.util.Arrays;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** First-level game selection contains no match settings and owns only its visible preview. */
final class ModeSelectionPage extends FxPage {
    private static final String CLASSIC_TITLE = ClassicPongPreview.MODE_NAME;
    private final ModePreview preview = new ModePreview(false, false);
    private final Label previewTitle = MenuStyle.label(CLASSIC_TITLE, 28, MenuStyle.MENU_TEXT, false);
    private final Label description = MenuStyle.label("A classic duel on one keyboard.", 17,
            MenuStyle.MENU_MUTED, false);
    private final Button classic;
    private final Button breakout;
    private final Button back = ModeLayout.action("Back", false);
    private final Runnable home;
    private MenuKeyboard keyboard;

    ModeSelectionPage(Runnable classicAction, Runnable breakoutAction, Runnable home) {
        this(new ModeLayout("", "Game Mode", "Choose your game"), classicAction, breakoutAction, home);
    }

    private ModeSelectionPage(ModeLayout root, Runnable classicAction, Runnable breakoutAction, Runnable home) {
        super(root);
        this.home = home;
        classic = choice(CLASSIC_TITLE, "Two players or vs computer", false, classicAction);
        breakout = choice("Breakout / Boss Challenge", "Solo or cooperative boss encounter", true, breakoutAction);
        root.body.getChildren().addAll(classic, breakout);
        root.body.setSpacing(16);
        VBox.setMargin(root.body, new Insets(48, 0, 0, 0));
        root.actions.getChildren().add(back);
        root.preview.getChildren().addAll(previewTitle, preview, description);
        VBox.setMargin(preview, new Insets(10, 0, 0, 0));
        back.setOnAction(event -> home.run());
    }

    private Button choice(String title, String subtitle, boolean boss, Runnable action) {
        Label heading = MenuStyle.label(title, 24, MenuStyle.MENU_TEXT, false);
        heading.setWrapText(true);
        Label caption = MenuStyle.label(subtitle, 16, MenuStyle.MENU_MUTED, false);
        caption.setWrapText(true);
        VBox content = new VBox(7, heading, caption);
        content.setMouseTransparent(true);
        content.setAlignment(Pos.CENTER_LEFT);
        Button button = new Button();
        button.setGraphic(content);
        button.setAccessibleText(title);
        button.setMinHeight(94);
        button.setPrefHeight(94);
        button.setMaxHeight(94);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 16, 10, 20));
        Runnable update = () -> {
            boolean active = button.isFocused() || button.isHover();
            heading.setStyle("-fx-font-size: 24px; -fx-text-fill: "
                    + (active ? MenuStyle.MENU_MINT : MenuStyle.MENU_TEXT) + ";");
            button.setStyle("-fx-background-radius: 3; -fx-border-width: 0 0 0 3; -fx-cursor: hand; "
                    + "-fx-border-color: " + (active ? MenuStyle.MENU_MINT : "transparent")
                    + "; -fx-background-color: " + (active ? MenuStyle.PREVIEW_BACKGROUND : "transparent") + ";");
            if (active) {
                preview.select(boss, true);
                previewTitle.setText(boss ? "Breakout / Boss" : CLASSIC_TITLE);
                description.setText(boss ? "Break the shield. Face the core." : "A classic duel on one keyboard.");
            }
        };
        button.focusedProperty().addListener((p, old, value) -> update.run());
        button.hoverProperty().addListener((p, old, value) -> update.run());
        button.setOnAction(event -> action.run());
        update.run();
        return button;
    }

    @Override void bind(Scene scene, Stage stage) {
        keyboard = new MenuKeyboard(scene, Arrays.asList(classic, breakout, back), classic, home);
        preview.start();
    }

    @Override void release() {
        preview.close();
        if (keyboard != null) keyboard.close();
        classic.setOnAction(null);
        breakout.setOnAction(null);
        back.setOnAction(null);
    }
}
