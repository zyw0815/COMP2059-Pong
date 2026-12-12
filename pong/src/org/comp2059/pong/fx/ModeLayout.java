package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Aligned title, form and vertically centred court shared by the setup pages. */
final class ModeLayout extends BorderPane {
    /** Stack of setup sections below the title. */
    final VBox body = new VBox(22);
    /** Right column containing the court preview and optional name fields. */
    final VBox preview = new VBox(15);
    /** Bottom action row for Play and Back. */
    final HBox actions = new HBox(18);
    /** Fixed-width title, form and action column. */
    final VBox left;
    /** Expanding spacer that keeps actions below the setup form. */
    final Region space = new Region();
    /**
     * Creates the common setup-page shell and aligned columns.
     * @param title mode heading
     * @param subtitle supporting setup explanation
     */
    ModeLayout(String title, String subtitle) {
        MenuStyle.shell(this, "Setup", true);
        VBox.setVgrow(space, Priority.ALWAYS); actions.setAlignment(Pos.CENTER_LEFT);
        left = new VBox(MenuStyle.title(title, subtitle), body, space, actions);
        left.setMinWidth(MenuStyle.LEFT); left.setMaxWidth(MenuStyle.LEFT);
        VBox.setMargin(body, new Insets(40, 0, 0, 0));
        preview.setMinWidth(MenuStyle.PREVIEW_WIDTH); preview.setMaxWidth(MenuStyle.PREVIEW_WIDTH);
        Region centered = MenuStyle.centeredPreview(preview);
        HBox.setHgrow(centered, Priority.ALWAYS);
        setCenter(new HBox(MenuStyle.GUTTER, left, centered));
    }
    /**
     * Groups a setup control under a compact secondary label.
     * @param title section label
     * @param content control or control group
     * @return a new labelled section
     */
    static VBox section(String title, Node content) { return new VBox(6, MenuStyle.label(title, 13, MenuStyle.MENU_MUTED, false), content); }
    /**
     * Creates a setup action with the shared compact style.
     * @param text action label
     * @param primary whether to use the primary style and trailing arrow
     * @return a new action button
     */
    static Button action(String text, boolean primary) {
        Button button = new Button(text); button.setMinHeight(39); button.setPrefWidth(Region.USE_COMPUTED_SIZE);
        button.setAlignment(Pos.CENTER_LEFT); button.setStyle("-fx-font-family: 'Barlow'; -fx-font-size: 15.7px;");
        if (primary) {
            button.getStyleClass().add("primary"); button.setStyle("-fx-font-size: 17.4px; -fx-font-weight: 600; -fx-padding: 8.5 14;");
            javafx.scene.control.Label arrow = MenuStyle.label("→", 17, MenuStyle.MENU_TEXT, true); arrow.setStyle("-fx-text-fill: -page;");
            button.setGraphic(arrow); button.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT); button.setGraphicTextGap(22);
        }
        return button;
    }
}
