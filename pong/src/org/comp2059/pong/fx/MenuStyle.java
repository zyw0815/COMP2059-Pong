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

/** Shared palette, aligned menu containers and accessible interaction states. */
final class MenuStyle {
    static final String MENU_BACKGROUND = "#151a21";
    static final String PREVIEW_BACKGROUND = "#1c2530";
    static final String MENU_TEXT = "#f3f5f7";
    static final String MENU_MUTED = "#a4adb9";
    static final String MENU_MINT = "#79d8bc";
    static final String MENU_APRICOT = "#f0b77b";
    static final String SHIELD_BLUE = "#17375e";
    static final String SHIELD_EDGE = "#3d75a5";
    static final String BOSS_ARMOUR = "#455665";
    static final String BOSS_LIGHT = "#a2b7c7";
    private static final String FOCUS_BACKGROUND = "#24303e";
    private static final String TRANSPARENT = "transparent";

    private MenuStyle() { }

    static void pageRoot(Region root) {
        root.setStyle("-fx-font-family: 'Segoe UI'; -fx-base: " + PREVIEW_BACKGROUND
                + "; -fx-background: " + MENU_BACKGROUND + "; -fx-background-color: "
                + MENU_BACKGROUND + "; -fx-text-background-color: " + MENU_TEXT + ";");
    }

    static void layout(BorderPane root, VBox sidebar, Region content, boolean back) {
        root.setPrefSize(FxPage.WIDTH, FxPage.HEIGHT);
        root.setPadding(new Insets(64, 48, 24, 48));
        HBox columns = new HBox(40, sidebar, content);
        columns.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS);
        content.setMinWidth(0);
        content.setMaxWidth(Double.MAX_VALUE);
        columns.setFillHeight(true);
        columns.setMaxHeight(Double.MAX_VALUE);
        BorderPane.setAlignment(columns, Pos.TOP_LEFT);
        root.setCenter(columns);
        String hint = "Tab / \u2191 \u2193  Navigate     Enter  Select";
        if (back) hint += "     Esc  Back";
        Label keys = label(hint, 14, MENU_MUTED, false);
        BorderPane.setMargin(keys, new Insets(20, 0, 0, 0));
        root.setBottom(keys);
    }

    static VBox sidebar(String title, String description, Node... content) {
        Label intro = label(description, 17, MENU_MUTED, false);
        intro.setWrapText(true);
        VBox heading = new VBox(10, label(title, 52, MENU_TEXT, false), intro);
        heading.setMinHeight(104);
        VBox sidebar = new VBox(32, heading, new VBox(8, content));
        sidebar.setMinWidth(320);
        sidebar.setPrefWidth(320);
        sidebar.setMaxWidth(320);
        sidebar.setMaxHeight(Region.USE_PREF_SIZE);
        return sidebar;
    }

    static VBox section(Node... content) {
        return new VBox(10, content);
    }

    static Region centeredPreview(Region visual) {
        visual.setPrefWidth(PongArtwork.WIDTH);
        visual.setMaxWidth(PongArtwork.WIDTH);
        visual.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane viewport = new StackPane(visual);
        viewport.setMinSize(0, 0);
        return viewport;
    }

    static Label label(String text, int size, String colour, boolean bold) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Segoe UI'; -fx-text-fill: " + colour
                + "; -fx-font-size: " + size + "px; -fx-font-weight: "
                + (bold ? "bold" : "normal") + ";");
        return label;
    }

    static void navigationButton(Button button, boolean primary) {
        button.setGraphic(null);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMinSize(0, 54);
        button.setPrefSize(320, 54);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPickOnBounds(true);
        highlight(button, primary);
        button.hoverProperty().addListener((property, before, hover) -> highlight(button, primary));
        button.focusedProperty().addListener((property, before, focused) -> highlight(button, primary));
        button.pressedProperty().addListener((property, before, pressed) -> highlight(button, primary));
    }

    private static void highlight(Button button, boolean primary) {
        boolean active = button.isHover() || button.isFocused();
        String background = buttonBackground(button, PREVIEW_BACKGROUND, TRANSPARENT);
        String secondaryForeground = active ? MENU_TEXT : MENU_MUTED;
        String foreground = primary ? MENU_MINT : secondaryForeground;
        button.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: " + background
                + "; -fx-text-fill: " + foreground + "; -fx-font-size: "
                + (primary ? 30 : 28) + "px; -fx-font-weight: normal; -fx-underline: false; "
                + "-fx-background-radius: 6; -fx-padding: 8 16; -fx-border-radius: 4; "
                + "-fx-border-width: 1; -fx-border-color: "
                + (button.isFocused() ? MENU_MINT : TRANSPARENT) + "; -fx-cursor: hand;");
    }

    private static String buttonBackground(Button button, String hover, String resting) {
        if (button.isPressed()) {
            return "#2d3c4d";
        }
        if (button.isFocused()) {
            return FOCUS_BACKGROUND;
        }
        return button.isHover() ? hover : resting;
    }

    static void modeChoice(RadioButton choice) {
        choice.setMinSize(0, 52);
        choice.setPrefSize(320, 52);
        choice.setMaxWidth(Double.MAX_VALUE);
        choice.setAlignment(Pos.CENTER_LEFT);
        choice.setPickOnBounds(true);
        highlightChoice(choice);
        choice.hoverProperty().addListener((property, before, hover) -> highlightChoice(choice));
        choice.focusedProperty().addListener((property, before, focused) -> highlightChoice(choice));
    }

    static void setupChoice(RadioButton choice) {
        modeChoice(choice);
        choice.setPrefWidth(220);
        choice.setPrefHeight(48);
        choice.setMinHeight(48);
        HBox.setHgrow(choice, Priority.ALWAYS);
    }

    static void gameButton(Button button, boolean primary) {
        button.setMinHeight(56);
        Runnable update = () -> button.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 20px; "
                + "-fx-padding: 8 14; -fx-background-radius: 3; -fx-border-radius: 3; "
                + "-fx-cursor: hand; -fx-text-fill: " + (primary ? MENU_MINT : MENU_TEXT)
                + "; -fx-background-color: " + buttonBackground(button, FOCUS_BACKGROUND, PREVIEW_BACKGROUND)
                + "; -fx-border-color: " + (button.isFocused() ? MENU_MINT : "#344456") + ";");
        button.hoverProperty().addListener((property, before, hover) -> update.run());
        button.focusedProperty().addListener((property, before, focused) -> update.run());
        button.pressedProperty().addListener((property, before, pressed) -> update.run());
        update.run();
    }

    private static void highlightChoice(RadioButton choice) {
        boolean active = choice.isHover() || choice.isFocused();
        choice.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 24px; "
                + "-fx-text-fill: " + MENU_TEXT + "; -fx-mark-color: " + MENU_MINT
                + "; -fx-base: " + MENU_BACKGROUND + "; -fx-focus-color: " + MENU_MINT
                + "; -fx-faint-focus-color: transparent; -fx-cursor: hand; "
                + "-fx-padding: 8 16; -fx-background-radius: 4; -fx-background-color: "
                + (active ? FOCUS_BACKGROUND : TRANSPARENT) + ";");
    }
}
