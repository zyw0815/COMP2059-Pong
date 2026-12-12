package org.comp2059.pong.fx;

import java.util.function.BiConsumer;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.comp2059.pong.history.MatchIdentity;

/** Two compact, labelled setup inputs; game identities validate and capture their values only on Play. */
final class NameInputs extends VBox {
    /** Player-one name field; entered names are retained verbatim. */
    final TextField first = field("Player 1 name");
    /** Player-two name field, hidden or disabled for solo and computer setups. */
    final TextField second = field("Player 2 name");
    private final Label error = MenuStyle.label("", 13, MenuStyle.MENU_APRICOT, false);
    private final VBox secondBox;
    private final Label secondRole = MenuStyle.label("Player 2", 14, MenuStyle.MENU_MUTED, false);
    private final Label opponent = MenuStyle.label("Computer", 17, MenuStyle.MENU_TEXT, false);
    private boolean solo;
    private boolean computer;

    /**
     * Creates labelled name fields and reports subsequent edits.
     * @param one initial player-one name
     * @param two initial player-two name
     * @param change callback receiving both current names after either is edited
     */
    NameInputs(String one, String two, BiConsumer<String, String> change) {
        super(12);
        first.setText(one); second.setText(two);
        VBox firstBox = new VBox(5, MenuStyle.label("Player 1", 14, MenuStyle.MENU_MUTED, false), first);
        opponent.setMinHeight(38); opponent.setMaxWidth(Double.MAX_VALUE);
        opponent.setStyle("-fx-font-size: 17px; -fx-border-color: transparent transparent -line transparent; -fx-padding: 6 2;");
        secondBox = new VBox(5, secondRole, second, opponent);
        firstBox.setMinWidth(0); secondBox.setMinWidth(0);
        firstBox.setPrefWidth((MenuStyle.PREVIEW_WIDTH - 20) / 2); secondBox.setPrefWidth((MenuStyle.PREVIEW_WIDTH - 20) / 2);
        getChildren().addAll(new HBox(20, firstBox, secondBox),
                MenuStyle.label("Names appear in your completed game records.", 13, MenuStyle.MENU_MUTED, false), error);
        error.managedProperty().bind(error.textProperty().isNotEmpty()); error.visibleProperty().bind(error.managedProperty());
        configuration(false, false);
        first.textProperty().addListener((p, old, value) -> change.accept(value, second.getText()));
        second.textProperty().addListener((p, old, value) -> change.accept(first.getText(), value));
        error.setWrapText(true);
    }

    /**
     * Shows only the name inputs required by the selected setup.
     * @param solo true to hide the second participant column
     * @param computer true to replace the second name field with a Computer label
     */
    void configuration(boolean solo, boolean computer) {
        this.solo = solo; this.computer = computer;
        secondRole.setText(computer ? "Opponent" : "Player 2");
        secondBox.setVisible(!solo); secondBox.setManaged(!solo);
        second.setVisible(!computer); second.setManaged(!computer);
        opponent.setVisible(computer); opponent.setManaged(computer);
        second.setDisable(solo || computer);
    }

    /**
     * Validates the currently required names and updates the inline error.
     * @return true when the names satisfy the match-identity rules
     */
    boolean valid() {
        try {
            MatchIdentity.Mode mode = solo ? MatchIdentity.Mode.SOLO : MatchIdentity.Mode.LOCAL;
            new MatchIdentity(first.getText(), computer ? "Computer" : second.getText(), mode, "NONE", false);
            error.setText(""); return true;
        } catch (IllegalArgumentException e) { error.setText("Use 1–24 characters per player name."); return false; }
    }

    private static TextField field(String label) {
        TextField field = new TextField();
        field.setAccessibleText(label);
        field.setPrefWidth((MenuStyle.PREVIEW_WIDTH - 20) / 2); field.setMinHeight(38);
        field.setStyle("-fx-font-size: 17px;");
        return field;
    }
}
