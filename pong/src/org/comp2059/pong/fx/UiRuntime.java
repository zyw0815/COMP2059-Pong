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
final class UiRuntime  {
    private static final BackgroundSettings DEFAULTS = new BackgroundSettings(null);
    /** Live preferences shared by pages within this application window. */
    final BackgroundSettings preferences;
    private static final String VERBATIM = "verbatim";
    private static final String COPY_SOURCE = "copySource";
    /** Window-owned sound output that applies current cue selections and volume. */
    final SoundPlayer sounds;
    private final Stage stage;
    private boolean translating;
    private final javafx.beans.value.ChangeListener<Boolean> windowFocus = (p, before, focused) -> {
        if (Boolean.TRUE.equals(focused)) applyWindowMode();
    };
    /**
     * Loads interface fonts and creates services tied to one window.
     * @param stage owning window
     * @param settings live preferences used by its pages
     */
    UiRuntime(Stage stage, BackgroundSettings settings) {
        this.stage = stage; this.preferences = settings; sounds = new SoundPlayer(settings);
        for (String font : new String[] {"ChakraPetch-Regular", "ChakraPetch-SemiBold", "Barlow-Regular", "Barlow-SemiBold"}) loadFont(font);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.focusedProperty().addListener(windowFocus);
    }
    private static void loadFont(String name) {
        try (java.io.InputStream stream = UiResources.open("fonts/" + name + ".ttf")) { Font.loadFont(stream, 16); }
        catch (java.io.IOException e) { throw new IllegalStateException("Cannot load interface font", e); }
    }
    /**
     * Registers the runtime, shared stylesheet and button-click audio filter.
     * @param scene shared window scene; install once when the scene is created
     */
    void install(Scene scene) {
        scene.getProperties().put(UiRuntime.class, this);
        scene.getStylesheets().add(UiResources.url("presentation.css").toExternalForm());
        scene.addEventFilter(ActionEvent.ACTION, event -> {
            if (event.getTarget() instanceof ButtonBase && !Boolean.TRUE.equals(((Node) event.getTarget()).getProperties().get("silentAction"))) sounds.play(SoundCue.BUTTON);
        });
    }
    /**
     * Applies the current theme, window mode and language to attached content.
     * New child nodes are observed so later interface text is translated as well.
     * @param scene window scene to refresh
     */
    void apply(Scene scene) {
        preferences.theme.apply(scene);
        applyWindowMode();
        observe(scene.getRoot());
        refresh(scene.getRoot());
    }
    private void applyWindowMode() {
        javafx.application.Platform.runLater(() -> {
            if (!stage.isShowing() || (preferences.fullscreen && !stage.isFocused())) return;
            if (stage.isFullScreen() != preferences.fullscreen) stage.setFullScreen(preferences.fullscreen);
        });
    }
    private void observe(Node node) {
        if (node.getProperties().putIfAbsent("observedCopy", true) != null) return;
        String style = node.getStyle().replace("'Segoe UI'", "'Barlow'")
                .replace("#151a21", "-page").replace("#1c2530", "-surface").replace("#344456", "-edge");
        node.setStyle(style);
        if (node.getAccessibleText() != null && !Boolean.TRUE.equals(node.getProperties().get(VERBATIM)))
            node.getProperties().put("accessibleSource", node.getAccessibleText());
        if (node instanceof Labeled && !(node instanceof TableCell)) observeCopy((Labeled) node);
        if (node instanceof Parent) observeChildren((Parent) node);
    }
    private void observeCopy(Labeled label) {
        if (label.textProperty().isBound() || Boolean.TRUE.equals(label.getProperties().get(VERBATIM))) return;
        label.getProperties().put(COPY_SOURCE, label.getText());
        label.textProperty().addListener((p, before, after) -> {
            if (!translating) { label.getProperties().put(COPY_SOURCE, after); translate(label); }
        });
        translate(label);
    }
    private void observeChildren(Parent parent) {
        for (Node child : parent.getChildrenUnmodifiable()) observe(child);
        parent.getChildrenUnmodifiable().addListener((ListChangeListener<Node>) change -> {
            while (change.next()) {
                if (change.wasAdded()) observeAdded(change.getAddedSubList());
            }
        });
    }
    private void observeAdded(java.util.List<? extends Node> children) {
        for (Node child : children) observe(child);
    }
    private void translate(Labeled label) {
        if (Boolean.TRUE.equals(label.getProperties().get(VERBATIM))) return;
        Object source = label.getProperties().get(COPY_SOURCE);
        if (!(source instanceof String)) return;
        translating = true;
        try { label.setText(UiText.translate((String) source, preferences.chinese)); }
        finally { translating = false; }
    }
    private void refresh(Node node) {
        if (node instanceof ModePreview) ((ModePreview) node).refreshAppearance();
        if (node instanceof HomePreview) ((HomePreview) node).refreshAppearance();
        Object accessible = node.getProperties().get("accessibleSource");
        if (accessible instanceof String) node.setAccessibleText(UiText.translate((String) accessible, preferences.chinese));
        if (node instanceof Labeled) translate((Labeled) node);
        if (node instanceof Parent) for (Node child : ((Parent) node).getChildrenUnmodifiable()) refresh(child);
    }
    /**
     * Finds the services installed on a scene.
     * @param scene scene to inspect, or null
     * @return its runtime, or null before installation
     */
    static UiRuntime current(Scene scene) { return scene == null ? null : (UiRuntime) scene.getProperties().get(UiRuntime.class); }
    /**
     * Finds preferences through a node's scene.
     * @param node attached node, or null
     * @return window preferences, or shared in-memory defaults before attachment
     */
    static BackgroundSettings settings(Node node) { return settings(node == null ? null : node.getScene()); }
    /**
     * Finds preferences associated with a scene.
     * @param scene scene to inspect, or null
     * @return installed preferences, or shared in-memory defaults
     */
    static BackgroundSettings settings(Scene scene) { UiRuntime runtime = current(scene); return runtime == null ? DEFAULTS : runtime.preferences; }
    /**
     * Routes a sound request through the node's window when a runtime is installed.
     * @param node node belonging to the requesting page
     * @param cue requested sound event
     */
    static void sound(Node node, SoundCue cue) { UiRuntime runtime = current(node.getScene()); if (runtime != null) runtime.sounds.play(cue); }
    /**
     * Excludes a control from the scene's automatic button-click sound filter.
     * @param node control whose action has its own audio behaviour
     */
    static void silent(Node node) { node.getProperties().put("silentAction", true); }
    /** Detaches the window-focus listener and stops all owned audio clips. */
    void close() { stage.focusedProperty().removeListener(windowFocus); sounds.close(); }
}
