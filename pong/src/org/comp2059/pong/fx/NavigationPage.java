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
    /** Main-menu destinations supplied by the application navigation owner. */
    static final class Actions {
        /** Opens mode selection. */
        final Runnable start;
        /** Opens the settings page. */
        final Runnable options;
        /** Opens the help page. */
        final Runnable info;
        /** Closes the application through its owner. */
        final Runnable exit;
        /** Opens completed-game records; defaults to a no-op until configured. */
        Runnable records = () -> { };
        /**
         * Captures the required main-menu destinations.
         * @param start action for Start
         * @param options action for Option
         * @param info action for Info
         * @param exit action for Exit
         */
        Actions(Runnable start, Runnable options, Runnable info, Runnable exit) {
            this.start = start; this.options = options; this.info = info; this.exit = exit;
        }
    }
    /**
     * Creates main navigation with isolated live demonstrations.
     * @param actions menu destinations; Records may be configured on the action bundle
     */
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
