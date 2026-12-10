package org.comp2059.pong.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Common pause and ready presentation shared by classic and Boss gameplay. */
final class GameOverlays {
    static final String MODAL_BACKGROUND = "-fx-background-color: rgba(13,18,25,0.84);";
    private GameOverlays() { }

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

    static VBox ready(Label number, Label rules) {
        VBox ready = new VBox(8, MenuStyle.label("GET READY", 32, MenuStyle.MENU_MUTED, true), number, rules);
        ready.setAlignment(Pos.CENTER);
        ready.setStyle("-fx-background-color: rgba(13,18,25,0.78);");
        ready.setMouseTransparent(true);
        return ready;
    }
}
