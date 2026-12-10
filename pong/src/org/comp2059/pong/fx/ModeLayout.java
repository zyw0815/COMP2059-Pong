package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Fixed title and preview baselines shared by every setup page. */
final class ModeLayout extends BorderPane {
    final VBox body = new VBox(22);
    final VBox preview = new VBox(12);
    final HBox actions = new HBox(24);
    ModeLayout(String breadcrumb, String title, String subtitle) {
        MenuStyle.shell(this, "Setup", true);
        Label heading = MenuStyle.label(title, 44, MenuStyle.MENU_TEXT, true);
        Label intro = MenuStyle.label(subtitle, 16, MenuStyle.MENU_MUTED, false); intro.setWrapText(true);
        VBox header = new VBox(8, heading, intro); header.setMinHeight(100);
        Region space = new Region(); VBox.setVgrow(space, Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox left = new VBox(header, body, space, actions); left.setMinWidth(360); left.setMaxWidth(360);
        VBox.setMargin(body, new Insets(28, 0, 0, 0)); VBox.setMargin(actions, new Insets(12, 0, 20, 0));
        preview.setPadding(new Insets(66, 0, 0, 0)); preview.setMinWidth(508); preview.setMaxWidth(508);
        setCenter(new HBox(48, left, preview));
    }
    static VBox section(String title, Node content) { return new VBox(9, MenuStyle.label(title, 19, MenuStyle.MENU_TEXT, true), content); }
    static Button action(String text, boolean primary) {
        Button button = new Button(text); button.setMinHeight(42); button.setPrefWidth(primary ? 174 : 108);
        button.setAlignment(primary ? Pos.CENTER : Pos.CENTER_LEFT); button.setStyle("-fx-font-size: 20px;");
        if (primary) button.getStyleClass().add("primary"); return button;
    }
}
