package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongNavigation;

/** Main navigation owns its preview lifetime, never the playable session. */
final class NavigationPage extends FxPage {
    private final List<Button> buttons = new ArrayList<>();
    private final HomePreview preview = new HomePreview();
    private MenuKeyboard keyboard;
    static final class Actions {
        final Runnable start;
        final Runnable options;
        final Runnable info;
        final Runnable home;
        final Runnable exit;
        Runnable records = () -> { };
        Actions(Runnable start, Runnable options, Runnable info, Runnable home, Runnable exit) {
            this.start = start; this.options = options; this.info = info; this.home = home; this.exit = exit;
        }
    }
    NavigationPage(Actions actions, PongNavigation navigation) { this(new BorderPane(), actions); }
    private NavigationPage(BorderPane root, Actions actions) {
        super(root);
        VBox sidebar = MenuStyle.sidebar("Pong", "Solo or two players · One keyboard",
                button("Start", actions.start, true), button("Option", actions.options, false),
                button("Info", actions.info, false), button("Records", actions.records, false), button("Exit", actions.exit, false));
        MenuStyle.layout(root, sidebar, preview.view(), false);
    }
    private Button button(String title, Runnable action, boolean primary) {
        Button button = new Button(title); MenuStyle.navigationButton(button, primary);
        button.setOnAction(e -> action.run()); buttons.add(button); return button;
    }
    @Override void bind(Scene scene, Stage stage) { keyboard = new MenuKeyboard(scene, buttons, buttons.get(0), null); preview.start(); }
    @Override void release() { preview.close(); if (keyboard != null) keyboard.close(); for (Button button : buttons) button.setOnAction(null); }
}
