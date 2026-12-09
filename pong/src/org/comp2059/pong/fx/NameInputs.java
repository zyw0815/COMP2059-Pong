package org.comp2059.pong.fx;

import java.util.function.BiConsumer;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.comp2059.pong.history.MatchIdentity;

/** Two compact, labelled setup inputs; game identities validate and capture their values only on Play. */
final class NameInputs extends VBox {
    final TextField first = field("Player 1 name");
    final TextField second = field("Player 2 name");
    private final Label error = MenuStyle.label("", 13, MenuStyle.MENU_APRICOT, false);
    private final VBox secondBox;
    private boolean solo;
    private boolean computer;

    NameInputs(String one, String two, BiConsumer<String, String> change) {
        super(5);
        first.setText(one); second.setText(two);
        VBox firstBox = new VBox(5, MenuStyle.label("Player 1", 14, MenuStyle.MENU_MUTED, false), first);
        secondBox = new VBox(5, MenuStyle.label("Player 2", 14, MenuStyle.MENU_MUTED, false), second);
        getChildren().addAll(new HBox(14, firstBox, secondBox), error);
        first.textProperty().addListener((p, old, value) -> change.accept(value, second.getText()));
        second.textProperty().addListener((p, old, value) -> change.accept(first.getText(), value));
        error.setWrapText(true);
    }

    void configuration(boolean solo, boolean computer) {
        this.solo = solo; this.computer = computer;
        secondBox.setVisible(!solo && !computer); secondBox.setManaged(!solo && !computer);
        second.setDisable(solo || computer);
    }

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
        field.setPrefWidth(238); field.setMinHeight(38);
        field.setStyle("-fx-font-size: 17px; -fx-text-fill: " + MenuStyle.MENU_TEXT
                + "; -fx-control-inner-background: " + MenuStyle.PREVIEW_BACKGROUND
                + "; -fx-focus-color: " + MenuStyle.MENU_MINT + ";");
        return field;
    }
}
