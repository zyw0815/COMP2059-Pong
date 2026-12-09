package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/** Applies eight named backgrounds immediately using the existing two-column menu layout. */
final class BackgroundPage extends FxPage {
    private final BackgroundSettings settings;
    private final Button back = new Button("Back");
    private final List<Button> choices = new ArrayList<>();
    private final Label selected = MenuStyle.label("", 21, MenuStyle.MENU_TEXT, false);
    private final Label notice = MenuStyle.label("", 15, MenuStyle.MENU_MUTED, false);
    private final Runnable home;
    private MenuKeyboard keyboard;
    private Scene scene;

    BackgroundPage(BackgroundSettings settings, Runnable home) { this(new BorderPane(), settings, home); }

    private BackgroundPage(BorderPane root, BackgroundSettings settings, Runnable home) {
        super(root); this.settings = settings; this.home = home;
        MenuStyle.navigationButton(back, false); back.setOnAction(e -> home.run());
        Label about = MenuStyle.label("Choose a background for menus and both game courts. Player and power-up colours keep their meaning.", 17, MenuStyle.MENU_MUTED, false);
        about.setWrapText(true);
        VBox sidebar = MenuStyle.sidebar("Option", "Background colours", back, about);
        GridPane grid = new GridPane(); grid.setHgap(14); grid.setVgap(14);
        int index = 0;
        for (BackgroundTheme theme : BackgroundTheme.values()) {
            Button button = new Button(theme.title); button.setAccessibleText(theme.title + " background");
            button.setGraphic(new Rectangle(26, 26, Color.web(theme.court)));
            button.setGraphicTextGap(12); button.setPrefSize(238, 68);
            MenuStyle.gameButton(button, false);
            button.setOnAction(e -> { settings.select(theme); settings.theme.apply(scene); refresh(); });
            grid.add(button, index % 2, index / 2); choices.add(button); index++;
        }
        notice.setWrapText(true); notice.setMinHeight(46);
        VBox content = new VBox(18, selected, grid, notice); content.setPadding(new Insets(4, 0, 0, 0));
        MenuStyle.layout(root, sidebar, content, true); refresh();
    }

    private void refresh() {
        selected.setText("Selected: " + settings.theme.title);
        for (int i = 0; i < choices.size(); i++) choices.get(i).setText(
                (BackgroundTheme.values()[i] == settings.theme ? "✓  " : "") + BackgroundTheme.values()[i].title);
        notice.setText(settings.notice);
    }
    @Override void bind(Scene scene, Stage stage) {
        this.scene = scene; settings.theme.apply(scene);
        List<Button> controls = new ArrayList<>(choices); controls.add(back);
        keyboard = new MenuKeyboard(scene, controls, choices.get(settings.theme.ordinal()), home);
    }
    @Override void release() {
        if (keyboard != null) keyboard.close();
        back.setOnAction(null);
        for (Button choice : choices) choice.setOnAction(null);
    }
}
