package org.comp2059.pong.fx;

import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.comp2059.pong.history.GameRecord;
import org.comp2059.pong.history.HistoryStore;
import org.comp2059.pong.history.MatchIdentity;
import org.comp2059.pong.history.Rankings;

/** Browses local completions and comparable ranking groups without owning a playable session. */
final class RecordsPage extends FxPage {
    private final BorderPane root;
    private final LocalRecords records;
    private final TableView<Row> table = new TableView<>();
    private final ComboBox<String> group = new ComboBox<>();
    private final Button history = ModeLayout.action("History", false);
    private final Button rankings = ModeLayout.action("Rankings", false);
    private final Button retry = ModeLayout.action("Retry unsaved", false);
    private final Button back = ModeLayout.action("Back", false);
    private final Label status = MenuStyle.label("", 14, MenuStyle.MENU_APRICOT, false);
    private final Label explanation = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private boolean ranking;

    /**
     * Creates the history and rankings browser with pending-save retry controls.
     * @param records window-owned history and completion boundary
     * @param home action invoked by Back or Escape
     */
    RecordsPage(LocalRecords records, Runnable home) { this(new BorderPane(), records, home); }

    private RecordsPage(BorderPane root, LocalRecords records, Runnable home) {
        super(root); this.root = root; this.records = records;
        MenuStyle.shell(root, "Records", true);
        group.getItems().addAll(groups()); group.getSelectionModel().selectFirst();
        group.setConverter(new javafx.util.StringConverter<String>() {
            @Override public String toString(String value) { return UiText.text(root, groupTitle(value)); }
            @Override public String fromString(String value) { throw new UnsupportedOperationException("Read-only choices"); }
        });
        group.setPrefWidth(280); group.setStyle("-fx-font-size: 13px; -fx-background-color: transparent; -fx-border-color: transparent;");
        HBox tabs = MenuStyle.segments(history, rankings);
        explanation.setWrapText(false);
        javafx.scene.layout.Region space = new javafx.scene.layout.Region(); HBox.setHgrow(space, javafx.scene.layout.Priority.ALWAYS);
        HBox toolbar = new HBox(8, tabs, space, explanation, group); toolbar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox heading = new VBox(40, MenuStyle.label("Records", 48.6, MenuStyle.MENU_TEXT, true), toolbar);
        VBox main = new VBox(16, heading, table); VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        root.setCenter(main);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(MenuStyle.label("No completed games in this view yet.", 18, MenuStyle.MENU_MUTED, false));
        table.setStyle("-fx-font-size: 14.6px;");
        column("Rank", 100, r -> r.rank); column("Players", 170, r -> players(r.game));
        column("Completed", 168, r -> DateTimeFormatter.ofPattern(UiRuntime.settings(root).chinese ? "yyyy年M月d日 HH:mm" : "dd MMM yyyy HH:mm", UiRuntime.settings(root).chinese ? java.util.Locale.CHINESE : java.util.Locale.ENGLISH).withZone(ZoneId.systemDefault()).format(r.game.completedAt));
        column("Configuration", 190, r -> UiText.text(root, groupTitle(r.game.match.group())));
        column("Result", 190, r -> result(r.game)); column("Active time", 92, r -> duration(r.game.score.activeNanos));
        status.setWrapText(true); status.managedProperty().bind(status.textProperty().isNotEmpty()); status.visibleProperty().bind(status.managedProperty());
        retry.managedProperty().bind(retry.disabledProperty().not()); retry.visibleProperty().bind(retry.managedProperty());
        VBox bottom = new VBox(25, status, new HBox(18, back, retry), MenuStyle.footer(true));
        bottom.setPadding(new Insets(12, 0, 0, 0)); root.setBottom(bottom); BorderPane.setMargin(bottom, Insets.EMPTY);
        history.setOnAction(e -> { ranking = false; refresh(); });
        rankings.setOnAction(e -> { ranking = true; refresh(); });
        group.setOnAction(e -> refresh()); back.setOnAction(e -> home.run());
        retry.setOnAction(e -> { records.retry(); refresh(); });
        root.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ESCAPE && !group.isShowing()) { e.consume(); home.run(); } });
        refresh();
    }

    private void column(String title, int width, java.util.function.Function<Row, String> text) {
        TableColumn<Row, String> column = new TableColumn<>(title);
        column.setPrefWidth(width); column.setSortable(false);
        column.setCellValueFactory(data -> new SimpleStringProperty(text.apply(data.getValue())));
        column.setCellFactory(c -> new RecordCell(title));
        table.getColumns().add(column);
    }

    private void refresh() {
        table.getColumns().get(0).setVisible(ranking);
        table.getColumns().get(0).setMaxWidth(ranking ? 184 : 120);
        table.getColumns().get(2).setVisible(!ranking);
        table.getColumns().get(3).setVisible(!ranking);
        table.getColumns().get(0).setPrefWidth(ranking ? 184 : 100);
        table.getColumns().get(1).setPrefWidth(ranking ? 322 : 190);
        table.getColumns().get(4).setPrefWidth(ranking ? 230 : 190);
        table.getColumns().get(5).setPrefWidth(ranking ? 184 : 92);
        group.setVisible(ranking); group.setManaged(ranking);
        MenuStyle.selected(history, !ranking); MenuStyle.selected(rankings, ranking);
        explanation.setVisible(!ranking); explanation.setManaged(!ranking);
        explanation.setText("Newest first · Completed games");
        try {
            HistoryStore.Load loaded = records.store.load();
            List<GameRecord> selected = ranking ? Rankings.select(loaded.records, group.getValue()) : Rankings.history(loaded.records);
            List<Row> rows = new ArrayList<>();
            int rank = 0;
            GameRecord previous = null;
            for (GameRecord game : selected) {
                if (previous == null || Rankings.comparePerformance(previous, game) != 0) rank = rows.size() + 1;
                rows.add(new Row(ranking ? Integer.toString(rank) : "—", game)); previous = game;
            }
            table.setItems(FXCollections.observableArrayList(rows));
            status.setText((loaded.warning + " " + records.pendingMessage()).trim());
        } catch (IOException e) { table.getItems().clear(); status.setText("History could not be read. Check data-folder permissions. " + records.pendingMessage()); }
        retry.setDisable(records.pendingMessage().isEmpty());
    }

    private static List<String> groups() {
        List<String> result = new ArrayList<>();
        for (String level : new String[] {"EASY", "HARD"}) for (boolean items : new boolean[] {false, true}) {
            result.add(new MatchIdentity("A", "Computer", MatchIdentity.Mode.COMPUTER, level, items).group());
        }
        for (MatchIdentity.Mode mode : new MatchIdentity.Mode[] {MatchIdentity.Mode.SOLO, MatchIdentity.Mode.COOPERATIVE}) {
            for (boolean items : new boolean[] {false, true}) result.add(new MatchIdentity("A", "B", mode, "NONE", items).group());
        }
        return result;
    }

    private static String groupTitle(String key) {
        if (key == null) return "";
        String[] parts = key.split(" / ");
        if (parts.length != 3) return key;
        String mode;
        switch (parts[0]) {
            case "COMPUTER": mode = "Classic · " + ("EASY".equals(parts[1]) ? "Easy" : "Hard"); break;
            case "LOCAL": mode = "Classic · Two players"; break;
            case "SOLO": mode = "Boss · Solo"; break;
            default: mode = "Boss · Cooperative"; break;
        }
        return mode + " · " + parts[2];
    }

    private String players(GameRecord r) {
        if (r.match.mode == MatchIdentity.Mode.COMPUTER) return ranking ? r.match.first
                : r.match.first + " / " + UiText.text(root, "Computer");
        return r.match.first + (r.match.second.isEmpty() ? "" : " / " + r.match.second);
    }
    private String result(GameRecord r) {
        if (r.match.mode == MatchIdentity.Mode.LOCAL) return (r.score.victory ? r.match.first : r.match.second) + (UiRuntime.settings(root).chinese ? " 获胜 · " : " wins · ") + r.score.points + ":" + r.score.opponent;
        if (r.match.mode == MatchIdentity.Mode.COMPUTER) return UiText.text(root, r.score.victory ? "Won" : "Lost") + " · " + r.score.points + ":" + r.score.opponent;
        return UiText.text(root, (r.score.victory ? "Won" : "Lost") + " · " + r.score.points + " pts · P" + r.score.phase + " · " + r.score.lives + " lives");
    }
    private static String duration(long nanos) { long seconds = nanos / 1_000_000_000L; return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60); }
    private static String podium(int place) {
        if (place == 1) return "#e6c77d";
        return place == 2 ? "#c9d2df" : "#d6ad8c";
    }
    private static HBox crowns(int place, String rank) {
        HBox marks = new HBox(3); marks.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        marks.getChildren().add(MenuStyle.label(rank, 15, MenuStyle.MENU_TEXT, false));
        for (int i = 0; i < 4 - place; i++) {
            javafx.scene.shape.SVGPath crown = new javafx.scene.shape.SVGPath();
            crown.setContent("M2 4L6 7 10 2 14 7 18 4 16 12H4Z M4 15H16");
            crown.setFill(javafx.scene.paint.Color.web(podium(place), .24)); crown.setStroke(javafx.scene.paint.Color.web(podium(place)));
            crown.setStrokeWidth(1.4); crown.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            crown.setScaleX(.7); crown.setScaleY(.75); marks.getChildren().add(crown);
        }
        return marks;
    }
    private final class RecordCell extends javafx.scene.control.TableCell<Row, String> {
        private final String title;
        RecordCell(String title) { this.title = title; }
        @Override protected void updateItem(String value, boolean empty) {
            super.updateItem(value, empty); setText(empty ? null : value); setGraphic(null); setStyle("");
            setTooltip(empty || value == null ? null : new javafx.scene.control.Tooltip(value));
            if (empty || getIndex() >= table.getItems().size() || !ranking) return;
            Row row = table.getItems().get(getIndex());
            if ("—".equals(row.rank)) return;
            int place = Integer.parseInt(row.rank);
            if (place > 3) return;
            if ("Rank".equals(title)) { setText(null); setGraphic(crowns(place, row.rank)); }
            if ("Players".equals(title)) setStyle("-fx-font-family: 'Barlow SemiBold'; -fx-text-fill: " + podium(place) + ";");
        }
    }
    @Override void bind(Scene scene, Stage stage) {
        for (TableColumn<Row, ?> column : table.getColumns()) column.setText(UiText.text(root, column.getText()));
        refresh(); history.requestFocus();
    }
    @Override void release() {
        root.setOnKeyPressed(null); group.setOnAction(null);
        for (Button button : new Button[] {history, rankings, retry, back}) button.setOnAction(null);
    }
    private static final class Row {
        final String rank;
        final GameRecord game;
        Row(String rank, GameRecord game) { this.rank = rank; this.game = game; }
    }
}
