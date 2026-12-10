package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Main navigation owns its preview lifetime, never the playable session. */
final class NavigationPage extends FxPage {
    private final List<Button> buttons = new ArrayList<>();
    private final HomePreview preview = new HomePreview();
    private final EventHandler<KeyEvent> press = this::confirmPress;
    private final EventHandler<KeyEvent> release = this::confirmRelease;
    private final ChangeListener<Node> focus = (p, before, after) -> cancelConfirmation();
    private final ChangeListener<Boolean> windowFocus = (p, before, focused) -> {
        if (!Boolean.TRUE.equals(focused)) cancelConfirmation();
    };
    private Button confirmation;
    private Scene scene;
    private Stage stage;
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
        button.getStyleClass().add("main-nav");
        Label arrow = MenuStyle.trailingArrow(button, "→"); arrow.visibleProperty().bind(button.armedProperty());
        button.setOnMouseMoved(e -> button.requestFocus());
        button.setOnAction(e -> action.run()); buttons.add(button); return button;
    }
    private void confirmPress(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER || event.isConsumed() || event.isAltDown()
                || event.isControlDown() || event.isMetaDown()) return;
        Node owner = scene.getFocusOwner();
        if (!(owner instanceof Button) || !buttons.contains(owner) || owner.isDisabled()) return;
        confirmation = (Button) owner; confirmation.arm(); event.consume();
    }
    private void confirmRelease(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER || confirmation == null) return;
        Button chosen = confirmation;
        cancelConfirmation(); event.consume(); chosen.fire();
    }
    private void cancelConfirmation() {
        if (confirmation == null) return;
        confirmation.disarm(); confirmation = null;
    }
    @Override void bind(Scene scene, Stage stage) {
        this.scene = scene; this.stage = stage;
        scene.addEventFilter(KeyEvent.KEY_PRESSED, press); scene.addEventFilter(KeyEvent.KEY_RELEASED, release);
        scene.focusOwnerProperty().addListener(focus); stage.focusedProperty().addListener(windowFocus);
        List<Button> focusOrder = new ArrayList<>(buttons); focusOrder.addAll(preview.controls());
        keyboard = new MenuKeyboard(scene, focusOrder, buttons.get(0), null); preview.start(); }
    @Override void release() { preview.close(); if (keyboard != null) { keyboard.close(); }
        cancelConfirmation();
        if (scene != null) {
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, press); scene.removeEventFilter(KeyEvent.KEY_RELEASED, release);
            scene.focusOwnerProperty().removeListener(focus); stage.focusedProperty().removeListener(windowFocus);
        }
        for (Button button : buttons) { button.setOnAction(null); button.setOnMouseMoved(null); }
    }
}
