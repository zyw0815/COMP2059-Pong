package org.comp2059.pong.fx;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.comp2059.pong.PowerUpEffects.Type;

/** Compact setup controls shared by Classic and Breakout, with explicit selected and focus states. */
final class SetupControls {
    private static final String TRANSPARENT = "transparent";

    private SetupControls() { }

    static final class Choice extends HBox {
        final ToggleButton first;
        final ToggleButton second;

        Choice(String left, String right, boolean chooseRight, Consumer<Boolean> changed) {
            first = segment(left);
            second = segment(right);
            ToggleGroup group = new ToggleGroup();
            first.setToggleGroup(group);
            second.setToggleGroup(group);
            (chooseRight ? second : first).setSelected(true);
            group.selectedToggleProperty().addListener((p, old, selected) -> {
                if (selected == null) group.selectToggle(old);
            });
            first.setOnAction(event -> changed.accept(second.isSelected()));
            second.setOnAction(event -> changed.accept(second.isSelected()));
            getChildren().addAll(first, second);
        }

        List<ButtonBase> controls() { return Arrays.asList(first, second); }

        private static ToggleButton segment(String text) {
            ToggleButton button = new ToggleButton(text);
            button.setMinSize(0, 44);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            button.setPrefWidth(170);
            Runnable update = () -> {
                String border = button.isSelected() ? MenuStyle.MENU_MINT : TRANSPARENT;
                if (button.isFocused()) border = MenuStyle.MENU_TEXT;
                String background = button.isHover() ? MenuStyle.BOSS_ARMOUR : MenuStyle.PREVIEW_BACKGROUND;
                button.setStyle("-fx-font-size: 18px; -fx-padding: 6 8; -fx-background-radius: 3; "
                        + "-fx-border-radius: 3; -fx-border-width: 1.5; -fx-cursor: hand; -fx-background-color: "
                        + background + "; -fx-border-color: " + border + "; -fx-text-fill: "
                        + (button.isSelected() ? MenuStyle.MENU_MINT : MenuStyle.MENU_MUTED) + ";");
            };
            button.selectedProperty().addListener((p, old, value) -> update.run());
            button.hoverProperty().addListener((p, old, value) -> update.run());
            button.focusedProperty().addListener((p, old, value) -> update.run());
            update.run();
            return button;
        }
    }

    static final class PowerUps extends VBox {
        final ToggleButton toggle = new ToggleButton();
        final Button details = new Button("View effect details");
        private final HBox legend = new HBox(13);

        PowerUps(boolean selected, Consumer<Boolean> changed) {
            super(12);
            Circle knob = new Circle(8, Color.web(MenuStyle.MENU_TEXT));
            StackPane track = new StackPane(knob);
            track.setMinSize(50, 24);
            track.setMaxSize(50, 24);
            Region space = new Region();
            HBox.setHgrow(space, Priority.ALWAYS);
            HBox row = new HBox(MenuStyle.label("Power-ups", 21, MenuStyle.MENU_TEXT, false), space, track);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPrefWidth(336);
            toggle.setGraphic(row);
            toggle.setAccessibleText("Power-ups");
            toggle.setMinHeight(44);
            toggle.setMaxWidth(Double.MAX_VALUE);
            toggle.setSelected(selected);
            Runnable update = () -> {
                knob.setTranslateX(toggle.isSelected() ? 12 : -12);
                track.setStyle("-fx-background-radius: 20; -fx-background-color: "
                        + (toggle.isSelected() ? MenuStyle.MENU_MINT : MenuStyle.BOSS_ARMOUR) + ";");
                toggle.setStyle("-fx-padding: 0; -fx-background-color: transparent; -fx-border-radius: 3; "
                        + "-fx-border-color: " + (toggle.isFocused() || toggle.isHover()
                        ? MenuStyle.MENU_MUTED : TRANSPARENT) + "; -fx-cursor: hand;");
                legend.setOpacity(toggle.isSelected() ? 1 : .5);
            };
            toggle.selectedProperty().addListener((p, old, value) -> update.run());
            toggle.focusedProperty().addListener((p, old, value) -> update.run());
            toggle.hoverProperty().addListener((p, old, value) -> update.run());
            toggle.setOnAction(event -> changed.accept(toggle.isSelected()));
            String[] names = {"Long", "Short", "Fast", "Slow"};
            Type[] types = Type.values();
            for (int i = 0; i < types.length; i++) {
                HBox entry = new HBox(5, PowerUpIcons.icon(types[i]),
                        MenuStyle.label(names[i], 15, MenuStyle.MENU_MUTED, false));
                entry.setAlignment(Pos.CENTER_LEFT);
                legend.getChildren().add(entry);
            }
            details.setMinHeight(32);
            Runnable linkStyle = () -> details.setStyle("-fx-font-size: 16px; -fx-text-fill: "
                    + MenuStyle.MENU_MUTED + "; -fx-background-color: transparent; -fx-padding: 0; "
                    + "-fx-underline: true; -fx-border-radius: 2; -fx-border-color: "
                    + (details.isFocused() ? MenuStyle.MENU_MINT : TRANSPARENT) + "; -fx-cursor: hand;");
            details.focusedProperty().addListener((p, old, value) -> linkStyle.run());
            details.hoverProperty().addListener((p, old, value) -> details.setOpacity(Boolean.TRUE.equals(value) ? .75 : 1));
            linkStyle.run();
            getChildren().addAll(toggle, legend, details);
            update.run();
        }
    }
}
