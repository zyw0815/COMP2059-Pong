package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/** Shared typography, aligned page shell and theme-aware interaction states. */
final class MenuStyle {
    /** Fixed left-column width in logical layout pixels. */
    static final double LEFT = 322.2;
    /** Horizontal gap between setup columns in logical pixels. */
    static final double GUTTER = 55.2;
    /** Preferred preview width in logical pixels. */
    static final double PREVIEW_WIDTH = 543.2;
    /** Preferred preview height in logical pixels. */
    static final double PREVIEW_HEIGHT = 263.1;
    /** Default page colour before a scene palette is installed. */
    static final String MENU_BACKGROUND = "#18232B";
    /** Default raised-surface colour for previews. */
    static final String PREVIEW_BACKGROUND = "#26363F";
    /** Semantic bright-text token, mapped to the current theme ink by label(). */
    static final String MENU_TEXT = "#f3f5f7";
    /** Semantic secondary-text token, mapped to the current theme muted colour by label(). */
    static final String MENU_MUTED = "#c0c6ca";
    /** Mint semantic accent for friendly actors and beneficial effects. */
    static final String MENU_MINT = "#79d8bc";
    /** Apricot semantic accent for contrasting actors and effects. */
    static final String MENU_APRICOT = "#f0b77b";
    /** Dark blue fill for Boss shield bricks. */
    static final String SHIELD_BLUE = "#17375e";
    /** Blue edge colour for Boss shield bricks. */
    static final String SHIELD_EDGE = "#3d75a5";
    /** Muted steel fill for mechanical Boss armour. */
    static final String BOSS_ARMOUR = "#455665";
    /** Light steel detail colour for mechanical Boss artwork. */
    static final String BOSS_LIGHT = "#a2b7c7";
    /** Red semantic warning colour shared by Boss projectiles and attack lanes. */
    static final String HAZARD_RED = "#ff737d";
    private MenuStyle() { }
    /**
     * Applies the shared root font and theme-aware page background.
     * @param root page region to style
     */
    static void pageRoot(Region root) { root.setStyle("-fx-background-color: -page; -fx-font-family: 'Barlow';"); }
    /**
     * Builds the Pong brand, section label and fixed-height header rule.
     * @param page English section label used by translation lookup
     * @return a new masthead with the standard bottom spacing
     */
    static VBox masthead(String page) {
        HBox mark = new HBox(3); mark.setAlignment(Pos.CENTER_LEFT); mark.setPrefHeight(18);
        mark.setId("pong-mark");
        for (int i = 0; i < 2; i++) {
            Rectangle paddle = new Rectangle(3, 13); paddle.setArcWidth(4); paddle.setArcHeight(4);
            paddle.setStyle("-fx-fill: -accent;"); paddle.setTranslateY(i * 3.0); mark.getChildren().add(paddle);
        }
        Label name = label("Pong", 19.5, MENU_TEXT, true); UiText.verbatim(name);
        HBox brand = new HBox(8.2, mark, name); brand.setAlignment(Pos.CENTER_LEFT); brand.setId("pong-brand");
        Label section = label(page, 10.5, MENU_MUTED, false); section.getStyleClass().add("lane");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox line = new HBox(brand, spacer, section); line.setAlignment(Pos.CENTER_LEFT);
        line.setMinHeight(41); line.setMaxHeight(41);
        line.setStyle("-fx-border-color: transparent transparent -line transparent; -fx-padding: 0 0 12.8 0;");
        VBox box = new VBox(line); box.setPadding(new Insets(0, 0, 25, 0)); return box;
    }
    /**
     * Builds keyboard hints and the current theme-name placeholder.
     * @param back whether to include the Escape/Back hint
     * @return a new fixed-height footer
     */
    static HBox footer(boolean back) {
        HBox keys = new HBox(5, key("↑"), key("↓"), label("Move focus", 13, MENU_MUTED, false),
                key("Enter"), label("Select", 13, MENU_MUTED, false));
        HBox.setMargin(keys.getChildren().get(3), new Insets(0, 0, 0, 14));
        if (back) {
            Label escape = key("Esc"); HBox.setMargin(escape, new Insets(0, 0, 0, 14));
            keys.getChildren().addAll(escape, label("Back", 13, MENU_MUTED, false));
        }
        Label theme = label("", 11.5, MENU_MUTED, false); theme.getStyleClass().add("theme-name");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        keys.getChildren().addAll(spacer, theme);
        keys.setAlignment(Pos.CENTER_LEFT); keys.setMinHeight(36); keys.setMaxHeight(36);
        keys.setStyle("-fx-border-color: -line transparent transparent transparent; -fx-padding: 11 0 0 0;");
        return keys;
    }
    private static Label key(String text) { Label key = label(text, 12, MENU_TEXT, false); key.getStyleClass().add("keycap"); UiText.verbatim(key); return key; }
    /**
     * Installs the shared header, footer and page insets.
     * @param root page shell to configure
     * @param page section label for the masthead
     * @param back whether the footer should show the Back hint
     */
    static void shell(BorderPane root, String page, boolean back) {
        root.setPrefSize(FxPage.WIDTH, FxPage.HEIGHT); root.setPadding(new Insets(40, 51.7, 30.7, 51.7));
        root.setTop(masthead(page)); root.setBottom(footer(back));
        BorderPane.setMargin(root.getBottom(), new Insets(25, 0, 0, 0));
    }
    /**
     * Arranges a main-menu sidebar and expanding content inside the shared shell.
     * @param root page container
     * @param sidebar left navigation column
     * @param content right content region
     */
    static void layout(BorderPane root, VBox sidebar, Region content) {
        shell(root, "Main", false);
        HBox columns = new HBox(40, sidebar, content); columns.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS); content.setMinWidth(0); content.setMaxWidth(Double.MAX_VALUE);
        root.setCenter(columns);
    }
    /**
     * Builds a large heading with its wrapped supporting description.
     * @param title main heading text
     * @param description explanation displayed below the heading
     * @return a new title block
     */
    static VBox title(String title, String description) {
        Label intro = label(description, 16, MENU_MUTED, false); intro.setWrapText(true);
        Label heading = label(title, 48.6, MENU_TEXT, true); heading.setMinHeight(Region.USE_PREF_SIZE); heading.setMaxHeight(Region.USE_PREF_SIZE);
        heading.getStyleClass().add("page-title");
        return new VBox(9.7, heading, intro);
    }
    /**
     * Builds a fixed-width navigation column below a title block.
     * @param title main heading text
     * @param description supporting description
     * @param content navigation nodes in display order
     * @return a new sidebar with standard title-to-menu spacing
     */
    static VBox sidebar(String title, String description, Node... content) {
        VBox choices = new VBox(3.3, content);
        VBox sidebar = new VBox(0, title(title, description), choices); VBox.setMargin(choices, new Insets(40, 0, 0, 0));
        sidebar.setMinWidth(LEFT); sidebar.setMaxWidth(LEFT);
        return sidebar;
    }
    /**
     * Centres a visual at its preferred size within an expandable viewport.
     * @param visual preview region
     * @return a wrapper that can shrink without stretching the visual
     */
    static Region centeredPreview(Region visual) {
        visual.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane viewport = new StackPane(visual); viewport.setMinSize(0, 0); return viewport;
    }
    /**
     * Creates a label using the shared font hierarchy and semantic text colours.
     * @param text initial text
     * @param size font size in logical pixels
     * @param colour CSS colour or a shared text-colour token
     * @param bold whether to use the semibold face
     * @return a new styled label
     */
    static Label label(String text, double size, String colour, boolean bold) {
        Label label = new Label(text); label.setMinHeight(Region.USE_PREF_SIZE);
        String ink = colour;
        if (MENU_TEXT.equals(colour)) ink = "-ink";
        else if (MENU_MUTED.equals(colour)) ink = "-muted";
        label.setStyle("-fx-font-family: '" + ((size >= 17.4 ? "Chakra Petch" : "Barlow") + (bold ? " SemiBold" : ""))
                + "'; -fx-text-fill: " + ink + "; -fx-font-size: " + size
                + "px; -fx-font-weight: " + (bold ? "600" : "normal") + ";"); return label;
    }
    /**
     * Applies the shared left-aligned navigation-button dimensions.
     * @param button navigation action to style
     */
    static void navigationButton(Button button) {
        button.setAlignment(Pos.CENTER_LEFT); button.setMinHeight(42); button.setPrefSize(LEFT, 42);
        button.setMaxWidth(Double.MAX_VALUE); button.setStyle("-fx-font-size: 18.4px;");
    }
    /**
     * Replaces button content with bound text and a right-aligned symbol.
     * @param button action whose text, font and fill remain the source of truth
     * @param symbol trailing symbol, kept outside translation
     * @return the arrow label so callers can control its visibility
     */
    static Label trailingArrow(Button button, String symbol) {
        Label text = new Label(); text.textProperty().bind(button.textProperty());
        Label arrow = new Label(symbol); UiText.verbatim(arrow);
        for (Label part : new Label[] {text, arrow}) {
            part.fontProperty().bind(button.fontProperty());
            part.textFillProperty().bind(button.textFillProperty());
        }
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        HBox line = new HBox(8, text, space, arrow); line.setAlignment(Pos.CENTER_LEFT);
        line.setMinWidth(0);
        line.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.max(0, button.getWidth() - button.getInsets().getLeft() - button.getInsets().getRight()),
                button.widthProperty(), button.insetsProperty()));
        button.setGraphic(line); button.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        return arrow;
    }
    /**
     * Groups buttons as compact segmented choices.
     * @param buttons choices in visual order
     * @return a new segment container
     */
    static HBox segments(Button... buttons) {
        HBox group = new HBox(3, buttons); group.setAlignment(Pos.CENTER_LEFT); group.getStyleClass().add("segments"); group.setMaxWidth(Region.USE_PREF_SIZE);
        for (Button button : buttons) { button.setMinHeight(29); button.setPrefWidth(Region.USE_COMPUTED_SIZE); button.setStyle("-fx-font-family: 'Barlow'; -fx-font-size: 14px; -fx-padding: 5 10;"); }
        return group;
    }
    /**
     * Styles a large pause or result action.
     * @param button action to style
     * @param primary whether to add the primary-action style
     */
    static void gameButton(Button button, boolean primary) {
        button.setMinHeight(48); button.setStyle("-fx-font-size: 22px;");
        button.getStyleClass().add("game-action");
        if (primary) button.getStyleClass().add("primary");
    }
    /**
     * Updates the shared selected pseudo-class independently of pointer hover.
     * @param button choice to update
     * @param selected whether the choice is active
     */
    static void selected(Button button, boolean selected) {
        button.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), selected);
    }
}
