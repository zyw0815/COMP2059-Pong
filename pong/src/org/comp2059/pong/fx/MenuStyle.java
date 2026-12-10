package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/** Shared typography, aligned page shell and theme-aware interaction states. */
final class MenuStyle {
    static final double LEFT = 322.2;
    static final double GUTTER = 55.2;
    static final double PREVIEW_WIDTH = 543.2;
    static final double PREVIEW_HEIGHT = 263.1;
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
        HBox mark = new HBox(3); mark.setAlignment(Pos.CENTER_LEFT); mark.setPrefHeight(18);
        mark.setId("pong-mark");
        for (int i = 0; i < 2; i++) {
            Rectangle paddle = new Rectangle(3, 13); paddle.setArcWidth(4); paddle.setArcHeight(4);
            paddle.setStyle("-fx-fill: -accent;"); paddle.setTranslateY(i * 3.0); mark.getChildren().add(paddle);
        }
        Label name = label("Pong", 19.5, MENU_TEXT, true); UiText.verbatim(name);
        HBox brand = new HBox(8.2, mark, name); brand.setAlignment(Pos.CENTER_LEFT); brand.setId("pong-brand");
        Label section = label(page, 10.5, MENU_MUTED, false); section.getStyleClass().add("lane");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox line = new HBox(brand, spacer, section); line.setAlignment(Pos.CENTER_LEFT);
        line.setMinHeight(41); line.setMaxHeight(41);
        line.setStyle("-fx-border-color: transparent transparent -line transparent; -fx-padding: 0 0 12.8 0;");
        VBox box = new VBox(line); box.setPadding(new Insets(0, 0, 25, 0)); return box;
    }
    static HBox footer(boolean back) {
        HBox keys = new HBox(5, key("↑"), key("↓"), label("Move focus", 13, MENU_MUTED, false),
                key("Enter"), label("Select", 13, MENU_MUTED, false));
        HBox.setMargin(keys.getChildren().get(3), new Insets(0, 0, 0, 14));
        if (back) {
            Label escape = key("Esc"); HBox.setMargin(escape, new Insets(0, 0, 0, 14));
            keys.getChildren().addAll(escape, label("Back", 13, MENU_MUTED, false));
        }
        Label theme = label("", 11.5, MENU_MUTED, false); theme.getStyleClass().add("theme-name");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        keys.getChildren().addAll(spacer, theme);
        keys.setAlignment(Pos.CENTER_LEFT); keys.setMinHeight(36); keys.setMaxHeight(36);
        keys.setStyle("-fx-border-color: -line transparent transparent transparent; -fx-padding: 11 0 0 0;");
        return keys;
    }
    private static Label key(String text) { Label key = label(text, 12, MENU_TEXT, false); key.getStyleClass().add("keycap"); UiText.verbatim(key); return key; }
    static void shell(BorderPane root, String page, boolean back) {
        root.setPrefSize(FxPage.WIDTH, FxPage.HEIGHT); root.setPadding(new Insets(40, 51.7, 30.7, 51.7));
        root.setTop(masthead(page)); root.setBottom(footer(back));
        BorderPane.setMargin(root.getBottom(), new Insets(25, 0, 0, 0));
    }
    static void layout(BorderPane root, VBox sidebar, Region content) {
        shell(root, "Main", false);
        HBox columns = new HBox(40, sidebar, content); columns.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS); content.setMinWidth(0); content.setMaxWidth(Double.MAX_VALUE);
        root.setCenter(columns);
    }
    static VBox title(String title, String description) {
        Label intro = label(description, 16, MENU_MUTED, false); intro.setWrapText(true);
        Label heading = label(title, 48.6, MENU_TEXT, true); heading.setMinHeight(Region.USE_PREF_SIZE); heading.setMaxHeight(Region.USE_PREF_SIZE);
        heading.getStyleClass().add("page-title");
        return new VBox(9.7, heading, intro);
    }
    static VBox sidebar(String title, String description, Node... content) {
        VBox choices = new VBox(3.3, content);
        VBox sidebar = new VBox(0, title(title, description), choices); VBox.setMargin(choices, new Insets(40, 0, 0, 0));
        sidebar.setMinWidth(LEFT); sidebar.setMaxWidth(LEFT);
        return sidebar;
    }
    static Region centeredPreview(Region visual) {
        visual.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane viewport = new StackPane(visual); viewport.setMinSize(0, 0); return viewport;
    }
    static Label label(String text, double size, String colour, boolean bold) {
        Label label = new Label(text); label.setMinHeight(Region.USE_PREF_SIZE);
        String ink = colour;
        if (MENU_TEXT.equals(colour)) ink = "-ink";
        else if (MENU_MUTED.equals(colour)) ink = "-muted";
        label.setStyle("-fx-font-family: '" + ((size >= 17.4 ? "Chakra Petch" : "Barlow") + (bold ? " SemiBold" : ""))
                + "'; -fx-text-fill: " + ink + "; -fx-font-size: " + size
                + "px; -fx-font-weight: " + (bold ? "600" : "normal") + ";"); return label;
    }
    static void navigationButton(Button button, boolean primary) {
        button.setAlignment(Pos.CENTER_LEFT); button.setMinHeight(42); button.setPrefSize(LEFT, 42);
        button.setMaxWidth(Double.MAX_VALUE); button.setStyle("-fx-font-size: 18.4px;");
        if (primary) {
            button.getStyleClass().add("primary");
            trailingArrow(button, "→");
        }
    }
    static Label trailingArrow(Button button, String symbol) {
        Label text = new Label(); text.textProperty().bind(button.textProperty());
        Label arrow = new Label(symbol); UiText.verbatim(arrow);
        for (Label part : new Label[] {text, arrow}) {
            part.fontProperty().bind(button.fontProperty());
            part.textFillProperty().bind(button.textFillProperty());
        }
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        HBox line = new HBox(8, text, space, arrow); line.setAlignment(Pos.CENTER_LEFT);
        line.setMinWidth(0);
        line.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.max(0, button.getWidth() - button.getInsets().getLeft() - button.getInsets().getRight()),
                button.widthProperty(), button.insetsProperty()));
        button.setGraphic(line); button.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        return arrow;
    }
    static HBox segments(Button... buttons) {
        HBox group = new HBox(3, buttons); group.setAlignment(Pos.CENTER_LEFT); group.getStyleClass().add("segments"); group.setMaxWidth(Region.USE_PREF_SIZE);
        for (Button button : buttons) { button.setMinHeight(29); button.setPrefWidth(Region.USE_COMPUTED_SIZE); button.setStyle("-fx-font-family: 'Barlow'; -fx-font-size: 14px; -fx-padding: 5 10;"); }
        return group;
    }
    static void gameButton(Button button, boolean primary) {
        button.setMinHeight(48); button.setStyle("-fx-font-size: 22px;");
        button.getStyleClass().add("game-action");
        if (primary) button.getStyleClass().add("primary");
    }
    static void selected(Button button, boolean selected) {
        button.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), selected);
    }
}
