package org.comp2059.pong.fx;

import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableCell;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.input.KeyCombination;

/** Window-local presentation services, independent of gameplay and persistent history. */
final class UiRuntime implements AutoCloseable {
    private static final BackgroundSettings DEFAULTS = new BackgroundSettings(null);
    final BackgroundSettings settings;
    final SoundPlayer sounds;
    private final Stage stage;
    private boolean translating;
    UiRuntime(Stage stage, BackgroundSettings settings) {
        this.stage = stage; this.settings = settings; sounds = new SoundPlayer(settings);
        for (String font : new String[] {"ChakraPetch-Regular", "ChakraPetch-SemiBold", "Barlow-Regular", "Barlow-SemiBold"})
            Font.loadFont(UiRuntime.class.getResourceAsStream("fonts/" + font + ".ttf"), 16);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
    }
    void install(Scene scene) {
        scene.getProperties().put(UiRuntime.class, this);
        scene.getStylesheets().add(UiRuntime.class.getResource("presentation.css").toExternalForm());
        scene.addEventFilter(ActionEvent.ACTION, event -> {
            if (event.getTarget() instanceof ButtonBase && !Boolean.TRUE.equals(((Node) event.getTarget()).getProperties().get("silentAction"))) sounds.play(SoundCue.BUTTON);
        });
    }
    void apply(Scene scene) {
        settings.theme.apply(scene);
        stage.setFullScreen(settings.fullscreen);
        observe(scene.getRoot());
        refresh(scene.getRoot());
    }
    private void observe(Node node) {
        if (node.getProperties().putIfAbsent("observedCopy", true) != null) return;
        String style = node.getStyle().replace("'Segoe UI'", "'Barlow'")
                .replace("#151a21", "-page").replace("#1c2530", "-surface").replace("#344456", "-edge");
        node.setStyle(style);
        if (node instanceof Labeled && !(node instanceof TableCell) && !Boolean.TRUE.equals(node.getProperties().get("verbatim"))) {
            Labeled label = (Labeled) node;
            if (label.textProperty().isBound()) return;
            node.getProperties().put("copySource", label.getText());
            label.textProperty().addListener((p, before, after) -> {
                if (!translating) { node.getProperties().put("copySource", after); translate(label); }
            });
            translate(label);
        }
        if (node instanceof Parent) {
            Parent parent = (Parent) node;
            for (Node child : parent.getChildrenUnmodifiable()) observe(child);
            parent.getChildrenUnmodifiable().addListener((ListChangeListener<Node>) change -> {
                while (change.next()) if (change.wasAdded()) for (Node child : change.getAddedSubList()) observe(child);
            });
        }
    }
    private void translate(Labeled label) {
        if (Boolean.TRUE.equals(label.getProperties().get("verbatim"))) return;
        Object source = label.getProperties().get("copySource");
        if (!(source instanceof String)) return;
        translating = true;
        try { label.setText(UiText.translate((String) source, settings.chinese)); }
        finally { translating = false; }
    }
    private void refresh(Node node) {
        if (node instanceof Labeled) translate((Labeled) node);
        if (node instanceof Parent) for (Node child : ((Parent) node).getChildrenUnmodifiable()) refresh(child);
    }
    static UiRuntime current(Scene scene) { return scene == null ? null : (UiRuntime) scene.getProperties().get(UiRuntime.class); }
    static BackgroundSettings settings(Node node) { return settings(node == null ? null : node.getScene()); }
    static BackgroundSettings settings(Scene scene) { UiRuntime runtime = current(scene); return runtime == null ? DEFAULTS : runtime.settings; }
    static void sound(Node node, SoundCue cue) { UiRuntime runtime = current(node.getScene()); if (runtime != null) runtime.sounds.play(cue); }
    static void silent(Node node) { node.getProperties().put("silentAction", true); }
    @Override public void close() { sounds.close(); }
}
