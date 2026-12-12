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
    private final VBox panel = new VBox(0);
    private final List<Node> controls = new ArrayList<>();
    private final List<Button> categories = new ArrayList<>();
    private final Button back = ModeLayout.action("Back", false);
    private final Button restore = ModeLayout.action("Restore defaults", false);
    private final Label notice = MenuStyle.label("", 13, MenuStyle.MENU_APRICOT, false);
    private final Runnable home;
    private static final String ACCENT = "-accent";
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
    private boolean previewBoss;

    /**
     * Creates the Background, Display, Controls and Audio settings page.
     * @param settings window-owned preferences to edit and persist
     * @param home action invoked by Back or Escape
     */
    BackgroundPage(BackgroundSettings settings, Runnable home) { this(new BorderPane(), settings, home); }
    private BackgroundPage(BorderPane root, BackgroundSettings settings, Runnable home) {
        super(root); this.settings = settings; this.home = home;
        MenuStyle.shell(root, "Option", true);
        for (String name : CATEGORY_TITLES) {
            Button button = ModeLayout.action(name, false); button.setPrefWidth(202.5); button.setMinHeight(45);
            button.setMaxWidth(Double.MAX_VALUE); button.setStyle("-fx-font-size: 17.4px; -fx-padding: 10 11;");
            Label arrow = MenuStyle.label("›", 15, MenuStyle.MENU_TEXT, false); arrow.setStyle("-fx-text-fill: -page;");
            Label title = MenuStyle.label(name, 17.4, MenuStyle.MENU_MUTED, false);
            Region gap = new Region(); HBox.setHgrow(gap, Priority.ALWAYS);
            HBox content = new HBox(title, gap, arrow); content.setAlignment(Pos.CENTER_LEFT); content.setPrefWidth(178);
            button.setText(""); button.setAccessibleText(name); button.setGraphic(content);
            button.setOnAction(e -> { category = name; build(); }); categories.add(button);
        }
        back.setOnAction(e -> home.run());
        VBox sidebar = MenuStyle.sidebar("Option", "Make Pong yours.", categories.toArray(new Node[0]));
        sidebar.setMinWidth(202.5); sidebar.setMaxWidth(202.5);
        Region space = new Region(); VBox.setVgrow(space, Priority.ALWAYS);
        sidebar.getChildren().addAll(space, back);
        panel.setMinWidth(0); panel.setMaxWidth(Double.MAX_VALUE);
        HBox columns = new HBox(46, sidebar, panel); HBox.setHgrow(panel, Priority.ALWAYS);
        root.setCenter(columns);
        restore.setPrefWidth(Region.USE_COMPUTED_SIZE); restore.setAlignment(Pos.CENTER_RIGHT);
        restore.setStyle("-fx-font-size: 13px;");
        restore.setOnAction(e -> { settings.defaults(category); apply(); build(); });
        notice.setWrapText(true);
        notice.managedProperty().bind(notice.textProperty().isNotEmpty()); notice.visibleProperty().bind(notice.managedProperty());
        build();
    }
    private void build() {
        capture = -1;
        if (scene != null) scene.getProperties().remove(KEY_CAPTURE);
        if (preview != null) { preview.close(); preview = null; }
        panel.getChildren().clear(); controls.clear(); controls.addAll(categories);
        for (int i = 0; i < categories.size(); i++) {
            boolean selected = CATEGORY_TITLES[i].equals(category);
            Button button = categories.get(i); MenuStyle.selected(button, selected);
            HBox content = (HBox) button.getGraphic(); content.getChildren().get(2).setVisible(selected);
            content.getChildren().get(0).setStyle("-fx-font-family: 'Chakra Petch" + (selected ? " SemiBold" : "")
                    + "'; -fx-font-size: 17.4px; -fx-text-fill: " + (selected ? "-page" : "-muted") + ";");
        }
        panel.getChildren().add(MenuStyle.label(category, 30.7, MenuStyle.MENU_TEXT, true));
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
        bottom.setAlignment(Pos.CENTER_RIGHT); bottom.setPadding(new Insets(8.7, 0, 0, 0));
        panel.getChildren().add(gap);
        panel.getChildren().add(bottom);
        controls.add(restore); controls.add(back); notice.setText(settings.notice);
        if (scene != null) { installKeyboard(categories.get(index())); apply(); }
    }
    private int index() { return java.util.Arrays.asList(CATEGORY_TITLES).indexOf(category); }
    private void subtitle(String text) {
        Label label = MenuStyle.label(text, 14.8, MenuStyle.MENU_MUTED, false); label.setWrapText(true);
        panel.getChildren().add(label); VBox.setMargin(label, new Insets(8, 0, 20.5, 0));
    }
    private void backgrounds() {
        subtitle("Choose a colour pairing for menus and both courts.");
        GridPane grid = new GridPane(); grid.setHgap(5.6); grid.setVgap(5.6);
        int index = 0;
        for (BackgroundTheme theme : BackgroundTheme.values()) {
            Button button = new Button(); button.getStyleClass().add("palette-choice");
            button.setPrefSize(148, 45); button.setMinSize(148, 45);
            Rectangle outside = new Rectangle(32.3, 24.1, Color.web(theme.page)); outside.setStroke(Color.web(theme.edge)); outside.setArcWidth(3); outside.setArcHeight(3);
            Rectangle inside = new Rectangle(22.6, 15, Color.web(theme.court)); inside.setStroke(Color.web(theme.edge));
            javafx.scene.layout.StackPane pair = new javafx.scene.layout.StackPane(outside, inside);
            Label name = new Label(theme.title); name.setStyle("-fx-font-size: 13.8px;");
            Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
            HBox graphic = new HBox(5.6, pair, name, space); graphic.setAlignment(Pos.CENTER_LEFT); graphic.setPrefWidth(132);
            button.setGraphic(graphic); button.setAccessibleText(theme.title); MenuStyle.selected(button, settings.theme == theme);
            button.setStyle("-fx-padding: 5 6; -fx-border-width: 1;");
            button.setOnAction(e -> { settings.select(theme); apply(); build(); });
            grid.add(button, index % 2, index / 2); controls.add(button); index++;
        }
        preview = new ModePreview(previewBoss, false); preview.setWidth(326); preview.setHeight(158);
        Button classic = small("Classic", () -> { });
        Button boss = small("Boss", () -> { });
        classic.setOnAction(e -> { previewBoss = false; preview.select(false, false); MenuStyle.selected(classic, true); MenuStyle.selected(boss, false); });
        boss.setOnAction(e -> { previewBoss = true; preview.select(true, false); MenuStyle.selected(classic, false); MenuStyle.selected(boss, true); });
        MenuStyle.selected(classic, !previewBoss); MenuStyle.selected(boss, previewBoss);
        Region titleGap = new Region(); HBox.setHgrow(titleGap, Priority.ALWAYS);
        HBox title = new HBox(5, MenuStyle.label(settings.theme.title, 15.9, MenuStyle.MENU_TEXT, true), titleGap,
                MenuStyle.label("Court preview", 11.5, MenuStyle.MENU_MUTED, false)); title.setAlignment(Pos.CENTER_LEFT);
        VBox card = new VBox(9, preview, MenuStyle.segments(classic, boss)); card.setPadding(new Insets(11.3));
        card.setStyle("-fx-border-color: -line; -fx-border-radius: 7;");
        Label note = MenuStyle.label("Player and power-up colours stay the same.", 12.3, MenuStyle.MENU_MUTED, false); note.setWrapText(true);
        VBox sample = new VBox(8.2, title, card, note); sample.setMinWidth(349); sample.setMaxWidth(349);
        panel.getChildren().add(new HBox(20.5, grid, sample));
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
        panel.getChildren().add(row("Window mode", "Full screen keeps the original court proportions.", MenuStyle.segments(window, full)));
        Button english = small("English", () -> { settings.chinese = false; save(); build(); });
        Button chinese = small("中文", () -> { settings.chinese = true; save(); build(); });
        MenuStyle.selected(english, !settings.chinese); MenuStyle.selected(chinese, settings.chinese);
        panel.getChildren().add(row("Language", "Apply to every menu and message.", MenuStyle.segments(english, chinese)));
        Button motion = toggle(settings.reducedMotion, () -> { settings.reducedMotion = !settings.reducedMotion; save(); build(); });
        panel.getChildren().add(row("Reduce motion", "Less shaking, trails and transitions.", motion));
    }
    private void bindings() {
        subtitle("Choose move keys for both game modes.");
        HBox players = new HBox(30);
        for (int player = 0; player < 2; player++) {
            Rectangle stripe = new Rectangle(3, 16.4, Color.web(player == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT));
            stripe.setArcWidth(2); stripe.setArcHeight(2);
            HBox heading = new HBox(7, stripe, MenuStyle.label(player == 0 ? "Player 1" : "Player 2", 17.9, MenuStyle.MENU_TEXT, true));
            heading.setAlignment(Pos.CENTER_LEFT);
            VBox group = new VBox(8, heading); group.setPrefWidth(320); group.setPadding(new Insets(13, 0, 0, 0));
            group.setStyle("-fx-border-color: -line transparent transparent transparent;"); VBox.setMargin(heading, new Insets(0, 0, 6, 0));
            for (int direction = 0; direction < 2; direction++) {
                final int at = player * 2 + direction;
                Button key = small(settings.keyName(at), () -> capture(at)); UiText.verbatim(key);
                key.setPrefWidth(54); key.setMinWidth(54); key.setMinHeight(39); key.setStyle("-fx-font-size: 17.4px; -fx-background-color: -surface; -fx-border-color: -edge; -fx-padding: 6.6 10;");
                Label label = MenuStyle.label(direction == 0 ? "Move up" : "Move down", 15.4, MenuStyle.MENU_MUTED, false);
                Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
                HBox row = new HBox(10, label, spacer, key); row.setAlignment(Pos.CENTER_LEFT); group.getChildren().add(row);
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
        Button master = toggle(settings.sound, () -> { settings.sound = !settings.sound; save(); build(); });
        addAudioRow(row("Sound effects", "Master switch for your selected sounds.", master));
        Slider volume = new Slider(0, 100, settings.volume * 100);
        volume.setMinWidth(282); volume.setPrefWidth(282); volume.setMaxWidth(282);
        Label percent = MenuStyle.label(Math.round(settings.volume * 100) + "%", 14, MenuStyle.MENU_TEXT, false);
        percent.setMinWidth(48); percent.setPrefWidth(48); percent.setMaxWidth(48); percent.setAlignment(Pos.CENTER_RIGHT);
        volume.valueProperty().addListener((p, old, value) -> { settings.volume = value.doubleValue() / 100; settings.save(); percent.setText(Math.round(value.doubleValue()) + "%"); notice.setText(settings.notice); });
        controls.add(volume);
        HBox volumeControl = new HBox(11, volume, percent); volumeControl.setAlignment(Pos.CENTER_RIGHT);
        addAudioRow(row("Effects volume", "Use the slider or ← / → to adjust.", volumeControl));
        GridPane grid = new GridPane(); grid.setHgap(12); grid.setVgap(8);
        SoundCue[] original = {SoundCue.BUTTON, SoundCue.PADDLE, SoundCue.WALL, SoundCue.BRICK,
                SoundCue.SHIELD, SoundCue.CORE, SoundCue.LOST, SoundCue.VICTORY};
        for (int i = 0; i < original.length; i++) grid.add(soundChoice(original[i]), i % 4, i / 4);
        grid.add(soundChoice(SoundCue.PICKUP), 0, 2);
        VBox about = new VBox(8, MenuStyle.label("Sound selection", 17.4, MenuStyle.MENU_TEXT, true),
                MenuStyle.label("Mix the sounds you want.", 12.8, MenuStyle.MENU_MUTED, false),
                MenuStyle.label("Select to preview.", 12.8, MenuStyle.MENU_MUTED, false));
        about.setPrefWidth(228); about.setMinWidth(228); about.setMaxWidth(228);
        HBox choices = new HBox(20.5, about, grid); choices.setAlignment(Pos.TOP_LEFT); choices.setPadding(new Insets(10, 0, 0, 0));
        HBox.setMargin(grid, new Insets(10, 0, 0, 0));
        panel.getChildren().add(choices);
    }
    private VBox soundChoice(SoundCue cue) {
        SVGPath glyph = new SVGPath(); glyph.setContent(cue.path); glyph.setFill(Color.TRANSPARENT);
        glyph.setStrokeWidth(1.5); glyph.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        glyph.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND); glyph.setScaleX(.85); glyph.setScaleY(.85);
        Button button = new Button(); button.setGraphic(glyph); button.setMinSize(30, 30); button.setMaxSize(30, 30);
        button.setStyle("-fx-padding: 2;"); button.getStyleClass().add("sound-choice");
        UiRuntime.silent(button); MenuStyle.selected(button, settings.cues.contains(cue));
        Runnable paint = () -> glyph.setStroke(Color.web(settings.cues.contains(cue) ? settings.theme.page : "#F4F3EF")); paint.run();
        button.setAccessibleText(cue.title);
        button.setOnAction(e -> {
            boolean enabling = !settings.cues.remove(cue); if (enabling) settings.cues.add(cue);
            settings.save(); MenuStyle.selected(button, enabling); paint.run(); notice.setText(settings.notice);
            if (enabling) UiRuntime.sound(button, cue);
        });
        controls.add(button);
        VBox cell = new VBox(3, button, MenuStyle.label(cue.title, 13, MenuStyle.MENU_TEXT, false));
        cell.setAlignment(Pos.CENTER); cell.setMinWidth(92); cell.setPrefWidth(92); cell.setMaxWidth(92);
        return cell;
    }
    private void addAudioRow(HBox row) {
        row.setMinHeight(64); row.setPadding(new Insets(10, 0, 10, 0)); panel.getChildren().add(row);
    }
    private HBox row(String title, String description, Node value) {
        Label detail = MenuStyle.label(description, 13, MenuStyle.MENU_MUTED, false); detail.setWrapText(true);
        VBox text = new VBox(5, MenuStyle.label(title, 17.4, MenuStyle.MENU_TEXT, true), detail);
        HBox.setHgrow(text, Priority.ALWAYS); text.setMinWidth(0);
        HBox row = new HBox(18, text, value); row.setAlignment(Pos.CENTER_LEFT); row.setMinHeight(82); row.setPadding(new Insets(16, 0, 16, 0)); row.setStyle("-fx-border-color: transparent transparent -line transparent;"); return row;
    }
    private Button toggle(boolean selected, Runnable action) {
        Button button = small(selected ? "On" : "Off", action);
        javafx.scene.shape.Circle knob = new javafx.scene.shape.Circle(6.1);
        knob.setStyle("-fx-fill: " + (selected ? "-page" : "-muted") + ";");
        javafx.scene.layout.StackPane track = new javafx.scene.layout.StackPane(knob);
        track.setAlignment(selected ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT); track.setPadding(new Insets(2));
        track.setMinSize(34.3, 19); track.setMaxSize(34.3, 19);
        track.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: " + (selected ? ACCENT : "-edge")
                + "; -fx-background-color: " + (selected ? ACCENT : "-surface") + ";");
        button.setGraphic(track); button.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT); button.setGraphicTextGap(8);
        button.setStyle("-fx-font-family: 'Barlow'; -fx-font-size: 14.8px; -fx-padding: 5 0 5 5;"); return button;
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
        installKeyboard(categories.get(0));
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
