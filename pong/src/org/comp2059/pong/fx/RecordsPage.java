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
    private final Label explanation = MenuStyle.label("", 15, MenuStyle.MENU_MUTED, false);
    private boolean ranking;

    RecordsPage(LocalRecords records, Runnable home) { this(new BorderPane(), records, home); }

    private RecordsPage(BorderPane root, LocalRecords records, Runnable home) {
        super(root); this.root = root; this.records = records;
        root.setPadding(new Insets(26, 60, 24, 60));
        Label path = MenuStyle.label("Pong / Records", 16, MenuStyle.MENU_MUTED, false); path.setMinHeight(44);
        group.getItems().addAll(groups()); group.getSelectionModel().selectFirst();
        group.setConverter(new javafx.util.StringConverter<String>() {
            @Override public String toString(String value) { return groupTitle(value); }
            @Override public String fromString(String value) { throw new UnsupportedOperationException("Read-only choices"); }
        });
        group.setPrefWidth(360); group.setStyle("-fx-font-size: 15px;");
        for (Button button : new Button[] {history, rankings, retry, back}) button.setPrefWidth(150);
        explanation.setWrapText(true); explanation.setMinHeight(42);
        root.setTop(new VBox(10, path, MenuStyle.label("Records", 40, MenuStyle.MENU_TEXT, false),
                new HBox(14, history, rankings, group), explanation));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(MenuStyle.label("No completed games in this view yet.", 18, MenuStyle.MENU_MUTED, false));
        table.setStyle("-fx-base: " + MenuStyle.PREVIEW_BACKGROUND + "; -fx-control-inner-background: "
                + MenuStyle.PREVIEW_BACKGROUND + "; -fx-text-background-color: " + MenuStyle.MENU_TEXT
                + "; -fx-font-size: 14px; -fx-selection-bar: #344456;");
        column("Rank", 48, r -> r.rank); column("Players", 170, r -> players(r.game));
        column("Completed", 168, r -> DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", java.util.Locale.ENGLISH).withZone(ZoneId.systemDefault()).format(r.game.completedAt));
        column("Configuration", 190, r -> groupTitle(r.game.match.group()));
        column("Result", 190, r -> result(r.game)); column("Active time", 92, r -> duration(r.game.score.activeNanos));
        BorderPane.setMargin(table, new Insets(12, 0, 12, 0)); root.setCenter(table);
        status.setWrapText(true); status.setMinHeight(34);
        root.setBottom(new VBox(8, status, new HBox(20, back, retry),
                MenuStyle.label("Tab  Navigate     ↑ / ↓  Browse rows     Esc  Back", 14, MenuStyle.MENU_MUTED, false)));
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
        table.getColumns().add(column);
    }

    private void refresh() {
        group.setVisible(ranking); group.setManaged(ranking);
        history.setText(ranking ? "History" : "✓  History");
        rankings.setText(ranking ? "✓  Rankings" : "Rankings");
        explanation.setText(ranking ? "Victories only · Classic: score margin, then active time. Boss: completion lives, then active time. Equal performance shares a rank."
                : "Newest first · All naturally completed games. Local two-player Pong is history-only; abandoned games and demos are not saved.");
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
        } catch (IOException e) { table.getItems().clear(); status.setText("History could not be read. Check pong/data permissions. " + records.pendingMessage()); }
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

    private static String players(GameRecord r) { return r.match.first + (r.match.second.isEmpty() ? "" : " / " + r.match.second); }
    private static String result(GameRecord r) {
        if (r.match.mode == MatchIdentity.Mode.LOCAL) return (r.score.victory ? r.match.first : r.match.second) + " wins · " + r.score.points + ":" + r.score.opponent;
        if (r.match.mode == MatchIdentity.Mode.COMPUTER) return (r.score.victory ? "Won" : "Lost") + " · " + r.score.points + ":" + r.score.opponent;
        return (r.score.victory ? "Won" : "Lost") + " · " + r.score.points + " pts · P" + r.score.phase + " · " + r.score.lives + " lives";
    }
    private static String duration(long nanos) { long seconds = nanos / 1_000_000_000L; return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60); }
    @Override void bind(Scene scene, Stage stage) { history.requestFocus(); }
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
