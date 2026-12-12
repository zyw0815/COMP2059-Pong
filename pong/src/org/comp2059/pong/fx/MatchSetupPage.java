package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Owns the shared setup form, name capture and independent preview lifetime. */
abstract class MatchSetupPage extends FxPage {
    /** Setup-page layout. */
    final ModeLayout layout;
    /** Controls in keyboard-navigation order. */
    final List<javafx.scene.Node> controls = new ArrayList<>();
    /** Play action; the concrete page handles validation. */
    final Button play = ModeLayout.action("Play", true);
    /** Back action for mode selection. */
    final Button back = ModeLayout.action("Back", false);
    /** Static court preview, closed when this page closes. */
    final ModePreview preview;
    private final Runnable returnToModes;
    private MenuKeyboard keyboard;

    /**
     * Adds the preview and Back action to the setup layout.
     * @param layout page shell to own
     * @param preview court preview to display and close
     * @param returnToModes action invoked by Back and Escape
     */
    MatchSetupPage(ModeLayout layout, ModePreview preview, Runnable returnToModes) {
        super(layout); this.layout = layout; this.preview = preview; this.returnToModes = returnToModes;
        layout.actions.getChildren().addAll(play, back);
        layout.preview.getChildren().addAll(MenuStyle.label("Court preview", 10.5, MenuStyle.MENU_MUTED, true), preview);
        back.setOnAction(event -> returnToModes.run());
    }
    /**
     * Creates and adds name fields below the preview.
     * @param first initial player-one name
     * @param second initial player-two name
     * @param change callback receiving edited names
     * @return the added name-field group
     */
    NameInputs addNames(String first, String second, java.util.function.BiConsumer<String, String> change) {
        NameInputs names = new NameInputs(first, second, change); addNames(names); return names;
    }
    /**
     * Adds name fields below the preview and includes them in keyboard navigation.
     * @param names fields to display and register for keyboard navigation
     */
    void addNames(NameInputs names) {
        VBox.setMargin(names, new Insets(5, 0, 0, 0));
        layout.preview.getChildren().add(names); controls.add(names.first); controls.add(names.second);
    }
    /**
     * Adds power-up choices to the form and keyboard navigation.
     * @param items mutually exclusive On/Off controls
     */
    void addPowerUps(SetupControls.PowerUps items) {
        layout.body.getChildren().add(ModeLayout.section("Power-ups", items));
        controls.add(items.toggle); controls.add(items.off);
    }
    @Override final void bind(Scene scene, Stage stage) {
        controls.add(play); controls.add(back);
        keyboard = new MenuKeyboard(scene, controls, controls.get(0), returnToModes);
    }
    @Override final void release() {
        preview.close(); if (keyboard != null) keyboard.close();
        for (javafx.scene.Node control : controls) {
            if (control instanceof ButtonBase) ((ButtonBase) control).setOnAction(null);
        }
        controls.clear();
    }
}
