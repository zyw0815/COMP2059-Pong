package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Main navigation owns its preview lifetime, never the playable session. */
final class NavigationPage extends FxPage {
    private final List<Button> buttons = new ArrayList<>();
    private final HomePreview preview = new HomePreview();
    private MenuKeyboard keyboard;
    static final class Actions {
        final Runnable start;
        final Runnable options;
        final Runnable info;
        final Runnable exit;
        Runnable records = () -> { };
        Actions(Runnable start, Runnable options, Runnable info, Runnable exit) {
            this.start = start; this.options = options; this.info = info; this.exit = exit;
        }
    }
    NavigationPage(Actions actions) { this(new BorderPane(), actions); }
    private NavigationPage(BorderPane root, Actions actions) {
        super(root);
        VBox sidebar = MenuStyle.sidebar("Pong", "Solo or two players · One keyboard",
                button("Start", actions.start), button("Option", actions.options),
                button("Info", actions.info), button("Records", actions.records), button("Exit", actions.exit));
        sidebar.setMinWidth(265); sidebar.setMaxWidth(265);
        MenuStyle.layout(root, sidebar, preview.view());
    }
    private Button button(String title, Runnable action) {
        Button button = new Button(title); MenuStyle.navigationButton(button);
        button.getStyleClass().add("focus-action");
        Label arrow = MenuStyle.trailingArrow(button, "→"); arrow.visibleProperty().bind(button.armedProperty());
        button.setOnAction(e -> action.run()); buttons.add(button); return button;
    }
    @Override void bind(Scene scene, Stage stage) {
        List<Button> focusOrder = new ArrayList<>(buttons); focusOrder.addAll(preview.controls());
        keyboard = new MenuKeyboard(scene, focusOrder, buttons.get(0), null, true); preview.start();
    }
    @Override void release() {
        preview.close(); if (keyboard != null) keyboard.close();
        for (Button button : buttons) button.setOnAction(null);
    }
}
