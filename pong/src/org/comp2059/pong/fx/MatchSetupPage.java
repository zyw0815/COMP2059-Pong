package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Owns common setup navigation, preview and in-scene effect details without creating a playable session. */
abstract class MatchSetupPage extends FxPage {
    final ModeLayout layout;
    final List<javafx.scene.Node> controls = new ArrayList<>();
    final Button play = ModeLayout.action("Play", true);
    final Button back = ModeLayout.action("Back", false);
    final Label summary = MenuStyle.label("", 17, MenuStyle.MENU_MUTED, false);
    final Label keys = MenuStyle.label("", 16, MenuStyle.MENU_MUTED, false);
    final ModePreview preview;
    private final StackPane root;
    private final Runnable returnToModes;
    private MenuKeyboard keyboard;
    private Scene scene;

    MatchSetupPage(ModeLayout layout, ModePreview preview, String previewTitle, Runnable returnToModes) {
        this(new StackPane(layout), layout, preview, previewTitle, returnToModes);
    }

    private MatchSetupPage(StackPane root, ModeLayout layout, ModePreview preview, String previewTitle, Runnable returnToModes) {
        super(root);
        this.root = root;
        this.layout = layout;
        this.preview = preview;
        this.returnToModes = returnToModes;
        layout.actions.getChildren().addAll(play, back);
        layout.preview.getChildren().addAll(MenuStyle.label(previewTitle, 28, MenuStyle.MENU_TEXT, false),
                preview, summary, keys);
        VBox.setMargin(preview, new Insets(10, 0, 0, 0));
        back.setOnAction(event -> returnToModes.run());
    }

    NameInputs addNames(String first, String second, java.util.function.BiConsumer<String, String> change) {
        NameInputs names = new NameInputs(first, second, change);
        preview.setHeight(200);
        layout.preview.setSpacing(12);
        layout.preview.getChildren().add(names);
        controls.add(names.first); controls.add(names.second);
        return names;
    }

    void addPowerUps(SetupControls.PowerUps items, String explanation) {
        layout.body.getChildren().add(items);
        controls.add(items.toggle);
        controls.add(items.details);
        items.details.setOnAction(event -> showDetails(items.details, explanation));
    }

    private void showDetails(Button origin, String explanation) {
        keyboard.close();
        Label body = MenuStyle.label(explanation, 18, MenuStyle.MENU_MUTED, false);
        body.setWrapText(true);
        Button done = ModeLayout.action("Back", false);
        VBox panel = new VBox(20, MenuStyle.label("Power-up effects", 28, MenuStyle.MENU_TEXT, false), body, done);
        panel.setPadding(new Insets(32));
        panel.setMaxSize(620, 460);
        MenuStyle.pageRoot(panel);
        StackPane details = new StackPane(panel);
        details.setId("power-up-details");
        details.setAlignment(Pos.CENTER);
        details.setStyle("-fx-background-color: rgba(21,26,33,0.94);");
        root.getChildren().add(details);
        Runnable dismiss = () -> {
            keyboard.close();
            root.getChildren().remove(details);
            installKeyboard(origin);
            done.setOnAction(null);
        };
        done.setOnAction(event -> dismiss.run());
        keyboard = new MenuKeyboard(scene, Collections.singletonList(done), done, dismiss);
    }

    private void installKeyboard(javafx.scene.Node initial) {
        keyboard = new MenuKeyboard(scene, controls, initial, returnToModes);
    }

    @Override final void bind(Scene scene, Stage stage) {
        this.scene = scene;
        refreshKeys();
        controls.add(play);
        controls.add(back);
        installKeyboard(controls.get(0));
        preview.start();
    }

    final void refreshKeys() {
        BackgroundSettings mapping = UiRuntime.settings(layout);
        String one = mapping.keyName(0) + " / " + mapping.keyName(1);
        String two = mapping.keyName(2) + " / " + mapping.keyName(3);
        keys.setText(one + "     ·     " + two);
        UiText.verbatim(keys);
    }

    @Override final void release() {
        preview.close();
        if (keyboard != null) keyboard.close();
        for (javafx.scene.Node control : controls) {
            if (control instanceof ButtonBase) ((ButtonBase) control).setOnAction(null);
        }
        controls.clear();
        root.getChildren().clear();
    }
}
