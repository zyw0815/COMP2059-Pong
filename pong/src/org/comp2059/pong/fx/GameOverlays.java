package org.comp2059.pong.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Common pause and ready presentation shared by classic and Boss gameplay. */
final class GameOverlays {
    /** Shared translucent dark background used by pause and result overlays. */
    static final String MODAL_BACKGROUND = "-fx-background-color: rgba(13,18,25,0.84);";
    private GameOverlays() { }

    /**
     * Builds an initially hidden pause menu around caller-owned actions.
     * @param resume action to resume the current game
     * @param newGame action to replace the game
     * @param home action to return to the main menu
     * @return a full-size modal container whose managed state follows visibility
     */
    static VBox menu(Button resume, Button newGame, Button home) {
        VBox menu = new VBox(18, MenuStyle.label("GAME MENU", 36, MenuStyle.MENU_TEXT, true),
                resume, newGame, home, MenuStyle.label("Esc  ·  Close menu", 15, MenuStyle.MENU_MUTED, false));
        menu.setAlignment(Pos.CENTER);
        menu.setStyle(MODAL_BACKGROUND);
        menu.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        menu.managedProperty().bind(menu.visibleProperty());
        menu.setVisible(false);
        for (Button action : new Button[] {resume, newGame, home}) {
            MenuStyle.gameButton(action, false); action.getStyleClass().add("focus-action");
            action.setMinWidth(300);
        }
        return menu;
    }

    /**
     * Builds a mouse-transparent opening-countdown overlay.
     * @param number caller-updated countdown label
     * @param rules caller-supplied controls or rules label
     * @return a centred ready overlay
     */
    static VBox ready(Label number, Label rules) {
        VBox ready = new VBox(8, MenuStyle.label("GET READY", 32, MenuStyle.MENU_MUTED, true), number, rules);
        ready.setAlignment(Pos.CENTER);
        ready.setStyle("-fx-background-color: rgba(13,18,25,0.78);");
        ready.setMouseTransparent(true);
        return ready;
    }
}
