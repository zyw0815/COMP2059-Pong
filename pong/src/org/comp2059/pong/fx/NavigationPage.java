package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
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
    private final BorderPane pageRoot;
    private MenuKeyboard keyboard;
    private MenuPreview preview;

    static final class Actions {
        final Runnable start;
        final Runnable options;
        final Runnable info;
        final Runnable home;
        final Runnable exit;
        Runnable records = () -> { };

        Actions(Runnable start, Runnable options, Runnable info, Runnable home, Runnable exit) {
            this.start = start;
            this.options = options;
            this.info = info;
            this.home = home;
            this.exit = exit;
        }
    }

    NavigationPage(Actions actions, PongNavigation navigation) {
        this(new BorderPane(), actions, navigation);
    }

    private NavigationPage(BorderPane root, Actions actions, PongNavigation navigation) {
        super(root);
        pageRoot = root;
        Runnable start = actions.start;
        Runnable options = actions.options;
        Runnable info = actions.info;
        Runnable home = actions.home;
        Runnable exit = actions.exit;
        Page page = navigation.page();
        back = page == Page.MAIN ? null : home;
        VBox sidebar;
        Region content;
        if (page == Page.MAIN) {
            preview = new ClassicPongPreview();
            sidebar = MenuStyle.sidebar("Pong", "Solo or two players \u00b7 One keyboard",
                    new VBox(6, button("Start", start, true), button("Option", options, false),
                            button("Info", info, false), button("Records", actions.records, false), button("Exit", exit, false)));
            content = preview.view();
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

    private VBox instructions() {
        VBox rules = MenuStyle.section(text("Classic Pong", 21),
                body("Solo: Q/A vs computer. Local: Q/A vs ↑/↓. First to 11, win by two; no deuce cap."),
                body("Play / New Game locks input for 3s. After a point, the 3s SCORE wait allows paddle movement."),
                body("Fast / Slow: x1.5 / x0.5 after normal rebound acceleration, for at most 6 active seconds or until the opponent returns it. Walls do not refresh the timer. Fast can reach 1170 px/s."));
        VBox boss = MenuStyle.section(text("Breakout / Boss", 21),
                body("Solo: Q/A. Cooperative: rear Q/A on the far left, front ↑/↓ ahead of it. Both defend the left side."),
                body("Clear 24 shield bricks, then 22 with warned attacks, then defeat the moving 20-HP core. Each brick scores 10 points."),
                body("Three shared lives. A miss or hazard hit costs one. Each cleared phase restores one, up to three. Final victory records lives before final recovery."),
                body("Fast destroys two shield bricks and rebounds normally from the second. Slow destroys none and rebounds normally on its first shield contact. Both flights end within 6 active seconds."),
                body("Core damage: normal 1, Fast 2, Slow 1. Life loss and phase changes clear effects; Retry starts from phase one."));
        VBox items = MenuStyle.section(text("Controls and power-ups", 21),
                body("Collect items with your paddle. Long / Short: x1.5 / x0.5 size for 6 active seconds. Fast / Slow arms the collector's next hit for up to 6 active seconds."),
                body("Blue / yellow outlines show unused Fast / Slow charges and keep player colours. After a charged hit, Fast balls are blue and Slow balls yellow in both modes; ordinary balls are white. A point in Classic clears all effects."),
                body("Esc or focus loss pauses gameplay and timers. Resume explicitly with fresh input. New Game restarts; Exit to Main Menu returns home. MAIN Exit closes."));
        VBox records = MenuStyle.section(text("Records and background settings", 21),
                body("Enter names before Play. Natural game completion saves once to pong/data/history.csv. Abandoned games and demos are not saved. Records shows dated history; local two-player games are history-only."),
                body("Computer victories rank within difficulty and power-up groups by score margin, then active time. Boss victories rank within solo/cooperative and power-up groups by completion lives before recovery, then active time. Equal performance shares a rank."),
                body("Option offers eight saved background colours. Player and power-up colours keep their meaning. If saving fails, visit Records and retry before closing Pong."));
        VBox sections = new VBox(22, rules, boss, items, records);
        sections.setMinWidth(0);
        sections.setMaxWidth(Double.MAX_VALUE);
        ScrollPane scroll = new ScrollPane(sections);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinSize(0, 0);
        scroll.setStyle("-fx-background-color: " + MenuStyle.MENU_BACKGROUND
                + "; -fx-background: " + MenuStyle.MENU_BACKGROUND + "; -fx-padding: 0 10 0 0;");
        pageRoot.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case PAGE_DOWN:
                    scroll.setVvalue(Math.min(1, scroll.getVvalue() + .5));
                    event.consume();
                    break;
                case PAGE_UP:
                    scroll.setVvalue(Math.max(0, scroll.getVvalue() - .5));
                    event.consume();
                    break;
                default:
                    break;
            }
        });
        VBox content = new VBox(14, text("How to play", 28), scroll,
                MenuStyle.label("Scroll: wheel / PgUp / PgDn", 14, MenuStyle.MENU_MUTED, false));
        VBox.setVgrow(scroll, Priority.ALWAYS);
        content.setMinSize(0, 0);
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
        pageRoot.setOnKeyPressed(null);
        if (preview != null) preview.close();
        if (keyboard != null) keyboard.close();
        for (ButtonBase control : controls) control.setOnAction(null);
        controls.clear();
        actions.clear();
    }
}
