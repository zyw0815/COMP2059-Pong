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
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PongOptions.Mode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.comp2059.pong.control.PongNavigation.Page;
import org.comp2059.pong.control.PongNavigation;

/** Navigation without a playable session, with aligned content and owned demo resources. */
final class NavigationPage extends FxPage {
    private final List<Button> buttons = new ArrayList<>();
    private final List<ButtonBase> controls = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private final Runnable back;
    private MenuKeyboard keyboard;
    private MenuPreview preview;
    private ModeSetup setup;
    private Button play;
    private Label modeDescription;

    NavigationPage(Runnable start, Runnable options, Runnable info,
                   Runnable home, Runnable exit, PongNavigation navigation) {
        this(new BorderPane(), start, options, info, home, exit, navigation);
    }

    private NavigationPage(BorderPane root, Runnable start, Runnable options,
                           Runnable info, Runnable home, Runnable exit, PongNavigation navigation) {
        super(root);
        Page page = navigation.page();
        PongOptions selected = navigation.options();
        back = page == Page.MAIN ? null : home;
        VBox sidebar;
        Region content;
        if (page == Page.MAIN) {
            preview = new ClassicPongPreview();
            sidebar = MenuStyle.sidebar("Pong", "Solo or two players \u00b7 One keyboard",
                    new VBox(6, button("Start", start, true), button("Option", options, false),
                            button("Info", info, false), button("Exit", exit, false)));
            content = preview.view();
        } else if (page == Page.MODE) {
            setup = new ModeSetup(selected, value -> {
                navigation.selectOptions(value);
                refreshMode(value);
            });
            sidebar = modes(start, home, selected);
            controls.addAll(2, setup.controls());
            content = setup;
        } else if (page == Page.OPTION) {
            sidebar = MenuStyle.sidebar("Option", "Settings", button("Back", home, false),
                    body("No settings are available yet."));
            content = PongArtwork.staticPreview();
        } else if (page == Page.INFO) {
            sidebar = MenuStyle.sidebar("Info", "Controls and rules", button("Back", home, false),
                    new VBox(24, player("Player 1", "Q", "A", MenuStyle.MENU_MINT),
                            player("Player 2", "\u2191", "\u2193", MenuStyle.MENU_APRICOT)));
            content = instructions();
        } else {
            throw new IllegalArgumentException("Not a navigation page: " + page);
        }
        MenuStyle.layout(root, sidebar, content, back != null);
    }

    private VBox modes(Runnable start, Runnable home, PongOptions selected) {
        RadioButton local = new RadioButton("Two players");
        RadioButton computer = new RadioButton("Vs Computer");
        ToggleGroup modes = new ToggleGroup();
        local.setToggleGroup(modes);
        computer.setToggleGroup(modes);
        local.setSelected(!selected.isComputer());
        computer.setSelected(selected.isComputer());
        MenuStyle.modeChoice(local);
        MenuStyle.modeChoice(computer);
        controls.add(local);
        controls.add(computer);
        local.setOnAction(event -> setup.selectMode(Mode.LOCAL));
        computer.setOnAction(event -> setup.selectMode(Mode.COMPUTER));
        play = button("Play Classic Pong", start, true);
        modeDescription = body("");
        refreshMode(selected);
        return MenuStyle.sidebar("Game Mode", "Classic Pong",
                new VBox(20, new VBox(6, local, computer), modeDescription,
                        new VBox(6, play, button("Back", home, false))));
    }

    private void refreshMode(PongOptions selected) {
        if (play == null) return;
        play.setText(selected.isComputer() ? "Play vs Computer" : "Play Classic Pong");
        modeDescription.setText(selected.isComputer() ? "Q / A  |  You play on the left."
                : "Q / A  and  ↑ / ↓  |  One keyboard.");
    }

    private static VBox instructions() {
        VBox rules = MenuStyle.section(text("Classic Pong", 21),
                body("Solo: Q/A vs computer. Local: Q/A vs ↑/↓."),
                body("One game to 11; win by two, with no deuce cap."),
                body("Play / New Game: 3s countdown; ball and paddles locked."),
                body("After a point: 3s SCORE wait; paddles remain active."),
                body("Esc pauses. New Game clears and restarts the game."));
        VBox items = MenuStyle.section(text("Optional power-ups", 21),
                body("Catch items with your paddle. Each point clears all items and effects."),
                body("Long / short paddle: x1.5 / x0.5 for 6 active seconds."),
                body("Fast / slow: charge your next hit for up to 6 active seconds; normal acceleration, then x1.5 / x0.5."),
                body("Fast / slow lasts until the opponent returns it; walls keep the effect. Fast can reach 1170 px/s."),
                body("Blue icons are buffs. Yellow icons are debuffs."),
                body("Exit to Main Menu returns home. MAIN Exit closes."));
        rules.setSpacing(10);
        items.setSpacing(10);
        VBox content = new VBox(18, text("How to play", 28), rules, items);
        content.setMinWidth(0);
        content.setMaxWidth(Double.MAX_VALUE);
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
        Label label = MenuStyle.label(text, 17, MenuStyle.MENU_MUTED, false);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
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
        for (ButtonBase control : controls) control.setOnAction(null);
        controls.clear();
        actions.clear();
    }
}
