package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/** Four settings categories share the same geometry, immediate application and persistence. */
final class BackgroundPage extends FxPage {
    private final BackgroundSettings settings;
    private final VBox panel = new VBox(18);
    private final List<Node> controls = new ArrayList<>();
    private final List<Button> categories = new ArrayList<>();
    private final Button back = ModeLayout.action("Back", false);
    private final Button restore = ModeLayout.action("Restore defaults", false);
    private final Label notice = MenuStyle.label("", 13, MenuStyle.MENU_APRICOT, false);
    private final Runnable home;
    private static final String BACKGROUND = "Background";
    private static final String DISPLAY = "Display";
    private static final String CONTROLS_TITLE = "Controls";
    private static final String AUDIO = "Audio";
    private static final String KEY_CAPTURE = "keyCapture";
    private static final String[] CATEGORY_TITLES = {BACKGROUND, DISPLAY, CONTROLS_TITLE, AUDIO};
    private String category = BACKGROUND;
    private MenuKeyboard keyboard;
    private Scene scene;
    private int capture = -1;
    private final EventHandler<KeyEvent> keyCapture = this::captureKey;
    private ModePreview preview;

    BackgroundPage(BackgroundSettings settings, Runnable home) { this(new BorderPane(), settings, home); }
    private BackgroundPage(BorderPane root, BackgroundSettings settings, Runnable home) {
        super(root); this.settings = settings; this.home = home;
        MenuStyle.shell(root, "Option", true);
        for (String name : CATEGORY_TITLES) {
            Button button = ModeLayout.action(name, false); button.setPrefWidth(222);
            button.setOnAction(e -> { category = name; build(); }); categories.add(button);
        }
        back.setOnAction(e -> home.run());
        VBox sidebar = MenuStyle.sidebar("Option", "Make Pong yours.", categories.toArray(new Node[0]));
        sidebar.setMinWidth(222); sidebar.setMaxWidth(222);
        Region space = new Region(); VBox.setVgrow(space, Priority.ALWAYS);
        sidebar.getChildren().addAll(space, back); VBox.setMargin(back, new Insets(0, 0, 24, 0));
        panel.setMinWidth(0); panel.setMaxWidth(Double.MAX_VALUE);
        HBox columns = new HBox(44, sidebar, panel); HBox.setHgrow(panel, Priority.ALWAYS);
        root.setCenter(columns);
        restore.setPrefWidth(150); restore.setAlignment(Pos.CENTER_RIGHT);
        restore.setStyle("-fx-font-size: 13px;");
        restore.setOnAction(e -> { settings.defaults(category); apply(); build(); });
        notice.setWrapText(true); build();
    }
    private void build() {
        capture = -1;
        if (scene != null) scene.getProperties().remove(KEY_CAPTURE);
        if (preview != null) { preview.close(); preview = null; }
        panel.getChildren().clear(); controls.clear(); controls.addAll(categories);
        for (int i = 0; i < categories.size(); i++) MenuStyle.selected(categories.get(i), categories.get(i).getText().equals(category)
                || CATEGORY_TITLES[i].equals(category));
        panel.getChildren().add(MenuStyle.label(category, 30, MenuStyle.MENU_TEXT, true));
        switch (category) {
            case BACKGROUND: backgrounds(); break;
            case DISPLAY: display(); break;
            case CONTROLS_TITLE: bindings(); break;
            case AUDIO: audio(); break;
            default: throw new IllegalStateException("Unknown category");
        }
        Region gap = new Region(); VBox.setVgrow(gap, Priority.ALWAYS);
        Region bottomSpace = new Region(); HBox.setHgrow(bottomSpace, Priority.ALWAYS);
        HBox bottom = new HBox(12, notice, bottomSpace, restore); HBox.setHgrow(notice, Priority.ALWAYS);
        bottom.setAlignment(Pos.CENTER_RIGHT); bottom.setPadding(new Insets(0, 0, 22, 0));
        panel.getChildren().add(gap);
        panel.getChildren().add(bottom);
        controls.add(restore); controls.add(back); notice.setText(settings.notice);
        if (scene != null) { installKeyboard(categories.get(index())); apply(); }
    }
    private int index() { return java.util.Arrays.asList(CATEGORY_TITLES).indexOf(category); }
    private void subtitle(String text) { Label label = MenuStyle.label(text, 16, MenuStyle.MENU_MUTED, false); label.setWrapText(true); panel.getChildren().add(label); }
    private void backgrounds() {
        subtitle("Choose a colour pairing for menus and both courts.");
        GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(10);
        int index = 0;
        for (BackgroundTheme theme : BackgroundTheme.values()) {
            Button button = ModeLayout.action(theme.title, false); button.setPrefSize(140, 42);
            button.setStyle("-fx-font-size: 15px; -fx-border-color: -edge;");
            Rectangle swatch = new Rectangle(28, 18, Color.web(theme.court)); swatch.setStroke(Color.web(theme.edge));
            button.setGraphic(swatch); button.setGraphicTextGap(8); MenuStyle.selected(button, settings.theme == theme);
            button.setOnAction(e -> { settings.select(theme); apply(); build(); });
            grid.add(button, index % 2, index / 2); controls.add(button); index++;
        }
        preview = new ModePreview(false, false); preview.setWidth(320); preview.setHeight(185);
        Button classic = small("Classic", () -> preview.select(false, true));
        Button boss = small("Boss", () -> preview.select(true, true));
        VBox sample = new VBox(10, MenuStyle.label(settings.theme.title, 19, MenuStyle.MENU_TEXT, true), preview,
                new HBox(8, classic, boss)); sample.setMinWidth(320);
        panel.getChildren().add(new HBox(20, grid, sample));
        subtitle("Player and power-up colours stay the same.");
        if (scene != null) preview.start();
    }
    private Button small(String name, Runnable action) {
        Button button = new Button(name); button.setStyle("-fx-font-size: 13px; -fx-border-color: -edge;");
        button.setOnAction(e -> action.run()); controls.add(button); return button;
    }
    private void display() {
        subtitle("Keep the court proportionate and the screen comfortable.");
        Button window = small("Windowed", () -> { settings.fullscreen = false; save(); build(); });
        Button full = small("Fullscreen", () -> { settings.fullscreen = true; save(); build(); });
        MenuStyle.selected(window, !settings.fullscreen); MenuStyle.selected(full, settings.fullscreen);
        panel.getChildren().add(row("Window mode", "Full screen keeps the original court proportions.", new HBox(6, window, full)));
        Button english = small("English", () -> { settings.chinese = false; save(); build(); });
        Button chinese = small("中文", () -> { settings.chinese = true; save(); build(); });
        MenuStyle.selected(english, !settings.chinese); MenuStyle.selected(chinese, settings.chinese);
        panel.getChildren().add(row("Language", "Apply to every menu and message.", new HBox(6, english, chinese)));
        Button motion = small(settings.reducedMotion ? "On" : "Off", () -> { settings.reducedMotion = !settings.reducedMotion; save(); build(); });
        MenuStyle.selected(motion, settings.reducedMotion);
        panel.getChildren().add(row("Reduce motion", "Less shaking, trails and transitions.", motion));
    }
    private void bindings() {
        subtitle("Choose move keys for both game modes.");
        HBox players = new HBox(30);
        for (int player = 0; player < 2; player++) {
            VBox group = new VBox(12, MenuStyle.label(player == 0 ? "Player 1" : "Player 2", 19,
                    player == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT, true));
            group.setPrefWidth(310);
            for (int direction = 0; direction < 2; direction++) {
                final int at = player * 2 + direction;
                Button key = small(settings.keyName(at), () -> capture(at)); UiText.verbatim(key);
                key.setMinWidth(58); group.getChildren().add(row(direction == 0 ? "Move up" : "Move down", "", key));
            }
            players.getChildren().add(group);
        }
        panel.getChildren().add(players);
        subtitle("Select a key to change it. Duplicate move keys are rejected.");
    }
    private void capture(int at) {
        capture = at;
        scene.getProperties().put(KEY_CAPTURE, true);
        Button captureButton = (Button) controls.get(categories.size() + at);
        captureButton.setText(UiText.text(captureButton, "Press a key…"));
        notice.setText("Press a new move key. Esc cancels.");
    }
    private void captureKey(KeyEvent event) {
        if (capture < 0) return;
        event.consume();
        if (event.getCode() == KeyCode.ESCAPE) { build(); return; }
        if (event.isAltDown() || event.isControlDown() || event.isMetaDown() || !settings.remap(capture, event.getCode())) {
            notice.setText("This key is reserved or already used."); return;
        }
        apply(); build();
    }
    private void audio() {
        subtitle("Choose which sounds play during the game.");
        Button master = small(settings.sound ? "On" : "Off", () -> { settings.sound = !settings.sound; save(); build(); });
        MenuStyle.selected(master, settings.sound);
        panel.getChildren().add(row("Sound effects", "Master switch for your selected sounds.", master));
        Slider volume = new Slider(0, 100, settings.volume * 100); volume.setPrefWidth(250);
        Label percent = MenuStyle.label(Math.round(settings.volume * 100) + "%", 14, MenuStyle.MENU_TEXT, false);
        volume.valueProperty().addListener((p, old, value) -> { settings.volume = value.doubleValue() / 100; settings.save(); percent.setText(Math.round(value.doubleValue()) + "%"); notice.setText(settings.notice); });
        controls.add(volume);
        panel.getChildren().add(row("Effects volume", "Use the slider or ← / → to adjust.", new HBox(14, volume, percent)));
        GridPane grid = new GridPane(); grid.setHgap(20); grid.setVgap(14);
        int index = 0;
        for (SoundCue cue : SoundCue.values()) {
            SVGPath glyph = new SVGPath(); glyph.setContent(cue.path); glyph.setFill(Color.TRANSPARENT); glyph.setStroke(Color.web(MenuStyle.MENU_TEXT)); glyph.setStrokeWidth(1.2);
            Button button = new Button(); button.setGraphic(glyph); button.setPrefSize(34, 32);
            UiRuntime.silent(button); MenuStyle.selected(button, settings.cues.contains(cue));
            Runnable paint = () -> glyph.setStroke(Color.web(settings.cues.contains(cue) ? settings.theme.page : MenuStyle.MENU_TEXT)); paint.run();
            button.setAccessibleText(cue.title);
            button.setOnAction(e -> {
                boolean enabling = !settings.cues.remove(cue); if (enabling) settings.cues.add(cue);
                settings.save(); MenuStyle.selected(button, enabling); paint.run(); notice.setText(settings.notice);
                if (enabling) UiRuntime.sound(button, cue);
            });
            VBox cell = new VBox(5, button, MenuStyle.label(cue.title, 13, MenuStyle.MENU_TEXT, false)); cell.setAlignment(Pos.CENTER); cell.setPrefWidth(86);
            grid.add(cell, index % 4, index / 4); controls.add(button); index++;
        }
        VBox about = new VBox(8, MenuStyle.label("Sound selection", 18, MenuStyle.MENU_TEXT, true),
                MenuStyle.label("Mix the sounds you want.", 14, MenuStyle.MENU_MUTED, false),
                MenuStyle.label("Select to preview.", 14, MenuStyle.MENU_MUTED, false)); about.setPrefWidth(190);
        HBox choices = new HBox(20, about, grid); choices.setPadding(new Insets(8, 0, 0, 0));
        panel.getChildren().add(choices);
    }
    private HBox row(String title, String description, Node value) {
        Label detail = MenuStyle.label(description, 13, MenuStyle.MENU_MUTED, false); detail.setWrapText(true);
        VBox text = new VBox(5, MenuStyle.label(title, 18, MenuStyle.MENU_TEXT, true), detail);
        HBox.setHgrow(text, Priority.ALWAYS); text.setMinWidth(0);
        HBox row = new HBox(18, text, value); row.setAlignment(Pos.CENTER_LEFT); row.setMinHeight(62); return row;
    }
    private void save() { settings.save(); apply(); }
    private void apply() {
        if (scene == null) return;
        UiRuntime runtime = UiRuntime.current(scene); if (runtime != null) runtime.apply(scene); else settings.theme.apply(scene);
        notice.setText(settings.notice);
        if (preview != null) preview.refreshAppearance();
    }
    private void installKeyboard(Node initial) { if (keyboard != null) { keyboard.close(); }
        keyboard = new MenuKeyboard(scene, controls, initial, home); }
    @Override void bind(Scene scene, Stage stage) {
        this.scene = scene; scene.addEventFilter(KeyEvent.KEY_PRESSED, keyCapture);
        installKeyboard(categories.get(0)); if (preview != null) { preview.start(); }
        apply();
    }
    @Override void release() {
        if (keyboard != null) { keyboard.close(); }
        if (preview != null) { preview.close(); }
        if (scene != null) { scene.removeEventFilter(KeyEvent.KEY_PRESSED, keyCapture); scene.getProperties().remove(KEY_CAPTURE); }
        for (Node node : controls) if (node instanceof Button) ((Button) node).setOnAction(null);
        restore.setOnAction(null); back.setOnAction(null);
    }
}
