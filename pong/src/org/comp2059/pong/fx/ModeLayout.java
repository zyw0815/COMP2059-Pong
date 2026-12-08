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

/** Shared two-column geometry for mode selection and both setup pages. */
final class ModeLayout extends BorderPane {
    final VBox body = new VBox(22);
    final VBox preview = new VBox(16);
    final HBox actions = new HBox(34);

    ModeLayout(String breadcrumb, String title, String subtitle) {
        setPrefSize(FxPage.WIDTH, FxPage.HEIGHT);
        setPadding(new Insets(26, 56, 28, 60));
        Label path = MenuStyle.label(breadcrumb, 16, MenuStyle.MENU_MUTED, false);
        path.setMinHeight(44);
        setTop(path);
        Label heading = MenuStyle.label(title, 40, MenuStyle.MENU_TEXT, false);
        heading.setMinWidth(400);
        Label intro = MenuStyle.label(subtitle, 19, MenuStyle.MENU_MUTED, false);
        intro.setMinWidth(400);
        VBox header = new VBox(4, heading, intro);
        header.setMinHeight(82);
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox left = new VBox(header, body, space, actions);
        left.setMinWidth(340);
        left.setMaxWidth(340);
        VBox.setMargin(body, new Insets(18, 0, 0, 0));
        VBox.setMargin(actions, new Insets(12, 0, 18, 0));
        preview.setPadding(new Insets(50, 0, 0, 0));
        preview.setMinWidth(508);
        preview.setMaxWidth(508);
        setCenter(new HBox(60, left, preview));
        Label hint = MenuStyle.label("Tab / ↑ ↓  Navigate    Enter  Select    Esc  Back", 14,
                MenuStyle.MENU_MUTED, false);
        BorderPane.setMargin(hint, new Insets(30, 0, 0, 0));
        setBottom(hint);
    }

    static VBox section(String title, Node content) {
        return new VBox(9, MenuStyle.label(title, 21, MenuStyle.MENU_TEXT, false), content);
    }

    static Button action(String text, boolean primary) {
        Button button = new Button(text);
        button.setMinHeight(50);
        button.setPrefWidth(primary ? 188 : 110);
        button.setAlignment(primary ? Pos.CENTER : Pos.CENTER_LEFT);
        if (!primary) button.setPadding(Insets.EMPTY);
        Runnable refresh = () -> refreshAction(button, primary);
        button.hoverProperty().addListener((p, old, value) -> refresh.run());
        button.focusedProperty().addListener((p, old, value) -> refresh.run());
        button.pressedProperty().addListener((p, old, value) -> refresh.run());
        refresh.run();
        return button;
    }

    private static void refreshAction(Button button, boolean primary) {
        String background = primary ? MenuStyle.MENU_MINT : "transparent";
        if (button.isHover() || button.isPressed()) background = MenuStyle.PREVIEW_BACKGROUND;
        String foreground = primary && !button.isHover() && !button.isPressed()
                ? MenuStyle.MENU_BACKGROUND : MenuStyle.MENU_TEXT;
        if (!primary && !button.isFocused() && !button.isHover()) foreground = MenuStyle.MENU_MUTED;
        button.setStyle("-fx-font-size: 24px; -fx-background-radius: 4; -fx-border-radius: 4; "
                + "-fx-cursor: hand; -fx-background-color: " + background
                + "; -fx-text-fill: " + foreground + "; -fx-border-color: "
                + (button.isFocused() ? MenuStyle.MENU_TEXT : "transparent") + "; -fx-border-width: 1;");
    }

}
