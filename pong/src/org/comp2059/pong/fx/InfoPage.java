package org.comp2059.pong.fx;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.InvalidationListener;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Scrollable, topic-linked instructions use the same copy in both languages. */
final class InfoPage extends FxPage {
    private final BorderPane root;
    private final ScrollPane scroll = new ScrollPane();
    private final VBox reading = new VBox(20.5);
    private final List<Button> controls = new ArrayList<>();
    private final List<VBox> chapters = new ArrayList<>();
    private final List<Label> arrows = new ArrayList<>();
    private final InvalidationListener scrollPosition = change -> updateTopic();
    private final Runnable home;
    private int highlighted = -1;
    private MenuKeyboard keyboard;
    /**
     * Creates the scrollable six-topic help page with linked navigation.
     * @param home action invoked by Back or Escape
     */
    InfoPage(Runnable home) { this(new BorderPane(), home); }
    private InfoPage(BorderPane root, Runnable home) {
        super(root); this.root = root; this.home = home; MenuStyle.shell(root, "Info", true);
        String[] topics = {"Controls", "Classic Pong", "Breakout / Boss", "Power-ups", "Records & rankings", "Settings"};
        VBox choices = new VBox(4);
        for (int i = 0; i < topics.length; i++) {
            final int at = i;
            Button button = ModeLayout.action(topics[i], false); button.setPrefWidth(MenuStyle.LEFT); button.setMinHeight(35); button.setStyle("-fx-font-family: 'Barlow'; -fx-font-size: 15.2px; -fx-padding: 6.6 10;");
            arrows.add(MenuStyle.trailingArrow(button, "›"));
            button.setOnAction(e -> jump(at)); choices.getChildren().add(button); controls.add(button);
            chapters.add(new VBox(11.3, MenuStyle.label(topics[i], 22.5, MenuStyle.MENU_TEXT, true)));
        }
        for (int i = 0; i < chapters.size() - 1; i++) {
            chapters.get(i).setPadding(new Insets(0, 0, 20.5, 0));
            chapters.get(i).setStyle("-fx-border-color: transparent transparent -line transparent;");
        }
        readHelp(); reading.getChildren().addAll(chapters); reading.setPadding(new Insets(0, 16, 24, 0));
        scroll.setContent(reading); scroll.setFitToWidth(true); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinSize(0, 0);
        scroll.vvalueProperty().addListener(scrollPosition);
        scroll.viewportBoundsProperty().addListener(scrollPosition);
        reading.heightProperty().addListener(scrollPosition);
        for (VBox chapter : chapters) chapter.layoutYProperty().addListener(scrollPosition);
        Button back = ModeLayout.action("Back", false); back.setOnAction(e -> home.run()); controls.add(back);
        VBox sidebar = MenuStyle.sidebar("How to play", "Rules, controls and local records.", choices);
        javafx.scene.layout.Region space = new javafx.scene.layout.Region(); VBox.setVgrow(space, javafx.scene.layout.Priority.ALWAYS);
        sidebar.getChildren().addAll(space, back);
        HBox columns = new HBox(MenuStyle.GUTTER, sidebar, scroll); HBox.setHgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        root.setCenter(columns);
        root.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case PAGE_DOWN: scroll.setVvalue(Math.min(1, scroll.getVvalue() + .15)); e.consume(); break;
                case PAGE_UP: scroll.setVvalue(Math.max(0, scroll.getVvalue() - .15)); e.consume(); break;
                default: break;
            }
        });
    }
    private void readHelp() {
        String[] ids = {"controls", "classic", "boss", "items", "records", "settings"};
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(UiResources.open("help.tsv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] pair = line.split("\t", 2);
                int at = java.util.Arrays.asList(ids).indexOf(pair[0]);
                Label label = MenuStyle.label(pair[1], 15.6, MenuStyle.MENU_MUTED, false); label.setWrapText(true); label.setMaxWidth(Double.MAX_VALUE); label.setStyle(label.getStyle() + " -fx-line-spacing: 5px;");
                chapters.get(at).getChildren().add(label);
            }
        } catch (IOException e) { throw new IllegalStateException("Missing game instructions", e); }
    }
    private void jump(int index) {
        double available = reading.getHeight() - scroll.getViewportBounds().getHeight();
        scroll.setVvalue(available <= 0 ? 0 : Math.min(1, chapters.get(index).getLayoutY() / available));
        updateTopic();
    }
    private void updateTopic() {
        double available = Math.max(0, reading.getHeight() - scroll.getViewportBounds().getHeight());
        double readingLine = scroll.getVvalue() * available + Math.min(96, scroll.getViewportBounds().getHeight() * .2);
        int index = 0;
        for (int i = 1; i < chapters.size(); i++) {
            if (chapters.get(i).getLayoutY() > readingLine) break;
            index = i;
        }
        if (available > 0 && scroll.getVvalue() >= .999) index = chapters.size() - 1;
        if (highlighted == index) return;
        highlighted = index;
        for (int i = 0; i < chapters.size(); i++) {
            MenuStyle.selected(controls.get(i), index == i); arrows.get(i).setVisible(index == i);
        }
    }
    @Override void bind(Scene scene, Stage stage) {
        String keys = UiRuntime.settings(scene).keyName(0) + " / " + UiRuntime.settings(scene).keyName(1)
                + "     ·     " + UiRuntime.settings(scene).keyName(2) + " / " + UiRuntime.settings(scene).keyName(3);
        Label mapping = MenuStyle.label(keys, 18, MenuStyle.MENU_TEXT, true); UiText.verbatim(mapping); chapters.get(0).getChildren().add(1, mapping);
        keyboard = new MenuKeyboard(scene, controls, controls.get(0), home); jump(0);
    }
    @Override void release() { if (keyboard != null) { keyboard.close(); }
        scroll.vvalueProperty().removeListener(scrollPosition);
        scroll.viewportBoundsProperty().removeListener(scrollPosition);
        reading.heightProperty().removeListener(scrollPosition);
        for (VBox chapter : chapters) chapter.layoutYProperty().removeListener(scrollPosition);
        root.setOnKeyPressed(null); for (Button button : controls) button.setOnAction(null); }
}
