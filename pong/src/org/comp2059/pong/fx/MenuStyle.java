package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Shared typography, aligned page shell and theme-aware interaction states. */
final class MenuStyle {
    static final String MENU_BACKGROUND = "#18232B";
    static final String PREVIEW_BACKGROUND = "#26363F";
    static final String MENU_TEXT = "#f3f5f7";
    static final String MENU_MUTED = "#c0c6ca";
    static final String MENU_MINT = "#79d8bc";
    static final String MENU_APRICOT = "#f0b77b";
    static final String SHIELD_BLUE = "#17375e";
    static final String SHIELD_EDGE = "#3d75a5";
    static final String BOSS_ARMOUR = "#455665";
    static final String BOSS_LIGHT = "#a2b7c7";
    static final String HAZARD_RED = "#ff737d";
    private MenuStyle() { }
    static void pageRoot(Region root) { root.setStyle("-fx-background-color: -page; -fx-font-family: 'Barlow';"); }
    static VBox masthead(String page) {
        Label brand = label("Ⅱ Pong", 20, MENU_TEXT, true);
        Label section = label(page, 11, MENU_MUTED, false);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox line = new HBox(brand, spacer, section); line.setAlignment(Pos.CENTER_LEFT);
        line.setMinHeight(40); line.setMaxHeight(40);
        line.setStyle("-fx-border-color: transparent transparent -edge transparent; -fx-padding: 0 0 14 0;");
        VBox box = new VBox(line); box.setPadding(new Insets(0, 0, 28, 0)); return box;
    }
    static HBox footer(boolean back) {
        HBox keys = new HBox(7, key("↑"), key("↓"), label("Move focus", 12, MENU_MUTED, false),
                key("Enter"), label("Select", 12, MENU_MUTED, false));
        if (back) keys.getChildren().addAll(key("Esc"), label("Back", 12, MENU_MUTED, false));
        keys.setAlignment(Pos.CENTER_LEFT); keys.setMinHeight(44);
        keys.setStyle("-fx-border-color: -edge transparent transparent transparent; -fx-padding: 14 0 0 0;");
        return keys;
    }
    private static Label key(String text) { Label key = label(text, 12, MENU_TEXT, false); key.getStyleClass().add("keycap"); UiText.verbatim(key); return key; }
    static void shell(BorderPane root, String page, boolean back) {
        root.setPrefSize(FxPage.WIDTH, FxPage.HEIGHT); root.setPadding(new Insets(30, 48, 24, 48));
        root.setTop(masthead(page)); root.setBottom(footer(back));
    }
    static void layout(BorderPane root, VBox sidebar, Region content, boolean back) {
        shell(root, back ? "Info" : "Main", back);
        HBox columns = new HBox(48, sidebar, content); columns.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS); content.setMinWidth(0); content.setMaxWidth(Double.MAX_VALUE);
        root.setCenter(columns);
    }
    static VBox sidebar(String title, String description, Node... content) {
        Label intro = label(description, 16, MENU_MUTED, false); intro.setWrapText(true);
        VBox heading = new VBox(9, label(title, 46, MENU_TEXT, true), intro); heading.setMinHeight(92);
        VBox choices = new VBox(4, content);
        VBox sidebar = new VBox(34, heading, choices); sidebar.setMinWidth(320); sidebar.setMaxWidth(320);
        return sidebar;
    }
    static VBox section(Node... content) { return new VBox(10, content); }
    static Region centeredPreview(Region visual) {
        visual.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane viewport = new StackPane(visual); viewport.setMinSize(0, 0); return viewport;
    }
    static Label label(String text, int size, String colour, boolean bold) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: '" + (size >= 20 ? "Chakra Petch" : "Barlow")
                + "'; -fx-text-fill: " + colour + "; -fx-font-size: " + size
                + "px; -fx-font-weight: " + (bold ? "bold" : "normal") + ";"); return label;
    }
    static void navigationButton(Button button, boolean primary) {
        button.setAlignment(Pos.CENTER_LEFT); button.setMinHeight(42); button.setPrefSize(320, 42);
        button.setMaxWidth(Double.MAX_VALUE); button.setStyle("-fx-font-size: 20px;");
        if (primary) button.getStyleClass().add("primary");
    }
    static void modeChoice(RadioButton choice) {
        choice.setMinHeight(38); choice.setPrefSize(320, 38); choice.setAlignment(Pos.CENTER_LEFT);
        choice.setStyle("-fx-font-size: 20px;");
    }
    static void setupChoice(RadioButton choice) { modeChoice(choice); choice.setPrefWidth(165); HBox.setHgrow(choice, Priority.ALWAYS); }
    static void gameButton(Button button, boolean primary) {
        button.setMinHeight(48); button.setStyle("-fx-font-size: 22px; -fx-border-color: -edge; -fx-background-color: -surface;");
        if (primary) button.getStyleClass().add("primary");
    }
    static void selected(Button button, boolean selected) {
        button.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), selected);
    }
}
