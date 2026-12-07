package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongNavigation.Page;

/** Navigation without a playable session, with aligned content and owned demo resources. */
final class NavigationPage extends FxPage {
    private final List<Button> buttons = new ArrayList<>();
    private final List<ButtonBase> controls = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private final Runnable back;
    private MenuKeyboard keyboard;
    private MenuPreview preview;

    NavigationPage(Page page, Runnable start, Runnable options, Runnable info,
                   Runnable home, Runnable exit) {
        this(new BorderPane(), page, start, options, info, home, exit);
    }

    private NavigationPage(BorderPane root, Page page, Runnable start, Runnable options,
                           Runnable info, Runnable home, Runnable exit) {
        super(root);
        back = page == Page.MAIN ? null : home;
        VBox sidebar;
        Region content;
        if (page == Page.MAIN) {
            preview = new ClassicPongPreview();
            sidebar = MenuStyle.sidebar("Pong", "Two players \u00b7 One keyboard",
                    new VBox(6, button("Start", start, true), button("Option", options, false),
                            button("Info", info, false), button("Exit", exit, false)));
            content = preview.view();
        } else if (page == Page.MODE) {
            sidebar = modes(start, home);
            content = PongArtwork.staticPreview();
        } else if (page == Page.OPTION) {
            sidebar = MenuStyle.sidebar("Option", "Settings",
                    body("No settings are available yet."), button("Back", home, false));
            content = PongArtwork.staticPreview();
        } else if (page == Page.INFO) {
            sidebar = MenuStyle.sidebar("Info", "Controls and rules", button("Back", home, false));
            content = instructions();
        } else {
            throw new IllegalArgumentException("Not a navigation page: " + page);
        }
        MenuStyle.layout(root, sidebar, content, back != null);
    }

    private VBox modes(Runnable start, Runnable home) {
        RadioButton classic = new RadioButton(ClassicPongPreview.MODE_NAME);
        classic.setToggleGroup(new ToggleGroup());
        classic.setSelected(true);
        MenuStyle.modeChoice(classic);
        controls.add(classic);
        return MenuStyle.sidebar("Game Mode", "Choose a game mode", classic,
                body("Two players on one keyboard."),
                new VBox(6, button("Play Classic Pong", start, true), button("Back", home, false)));
    }

    private static VBox instructions() {
        HBox players = new HBox(36,
                player("Player 1", "Q", "A", MenuStyle.MENU_MINT),
                player("Player 2", "\u2191", "\u2193", MenuStyle.MENU_APRICOT));
        VBox rules = new VBox(10, text("How to play", 22),
                body("Missed ball: one point to your opponent."),
                body("Win a game at 11 points with a two-point lead."),
                body("One game decides the winner; 10:10 continues until a two-point lead."),
                body("Opening: three seconds with ball and paddles locked."),
                body("After a point: three seconds; paddles can move."),
                body("Esc opens or closes the pause menu."),
                body("New Game clears scores and restarts the countdown."),
                body("Exit to Main Menu returns home; Exit on MAIN closes the app."));
        VBox content = new VBox(24, text("Controls", 24), players, rules);
        content.setMinWidth(500);
        content.setPrefWidth(500);
        content.setMaxWidth(500);
        return content;
    }

    private static VBox player(String name, String up, String down, String colour) {
        HBox heading = new HBox(12, PongArtwork.paddleImage(colour),
                MenuStyle.label(name, 20, colour, false));
        heading.setAlignment(Pos.CENTER_LEFT);
        VBox keys = new VBox(8, control(up, "Move up"), control(down, "Move down"));
        VBox player = new VBox(18, heading, keys);
        player.setPrefWidth(232);
        return player;
    }

    private static HBox control(String key, String action) {
        Label label = text(key, 24);
        label.setMinWidth(28);
        HBox row = new HBox(14, label, MenuStyle.label(action, 17, MenuStyle.MENU_MUTED, false));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Label text(String text, int size) {
        return MenuStyle.label(text, size, MenuStyle.MENU_TEXT, false);
    }

    private static Label body(String text) {
        Label label = MenuStyle.label(text, 16, MenuStyle.MENU_MUTED, false);
        label.setWrapText(true);
        return label;
    }

    private Button button(String text, Runnable action, boolean primary) {
        Button button = new Button(text);
        MenuStyle.navigationButton(button, primary);
        buttons.add(button);
        controls.add(button);
        actions.add(action);
        return button;
    }

    @Override
    void bind(Scene scene, Stage stage) {
        for (int i = 0; i < buttons.size(); i++) {
            Runnable action = actions.get(i);
            buttons.get(i).setOnAction(event -> action.run());
        }
        keyboard = new MenuKeyboard(scene, controls, buttons.get(0), back);
        if (preview != null) preview.start();
    }

    @Override
    void release() {
        if (preview != null) preview.close();
        if (keyboard != null) keyboard.close();
        for (Button button : buttons) button.setOnAction(null);
        controls.clear();
        actions.clear();
    }
}
