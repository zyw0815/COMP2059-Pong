package org.comp2059.pong.fx;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

/** Shared radio choices clear temporary highlighting on activation, retaining the selected marker. */
final class SetupControls {
    private static final String HIGHLIGHT = "choice-highlight";
    private SetupControls() { }
    /** Two radio-style choices with one retained selection. */
    static final class Choice extends HBox {
        /** Left option; reports false to the change callback. */
        final ToggleButton first;
        /** Right option; reports true to the change callback. */
        final ToggleButton second;
        /**
         * Creates a two-way choice with one initially selected option.
         * @param left left option label
         * @param right right option label
         * @param chooseRight whether the right option starts selected
         * @param changed receives true for the right selection or false for the left
         */
        Choice(String left, String right, boolean chooseRight, Consumer<Boolean> changed) {
            super(14); setAlignment(Pos.CENTER_LEFT);
            first = option(left); second = option(right);
            ToggleGroup group = new ToggleGroup(); first.setToggleGroup(group); second.setToggleGroup(group);
            (chooseRight ? second : first).setSelected(true);
            group.selectedToggleProperty().addListener((p, old, selected) -> {
                if (selected == null) group.selectToggle(old);
            });
            first.setOnAction(event -> changed.accept(second.isSelected()));
            second.setOnAction(event -> changed.accept(second.isSelected()));
            getChildren().addAll(first, second);
        }
        /**
         * Returns the choices in navigation order.
         * @return the left button followed by the right button
         */
        List<ButtonBase> controls() { return Arrays.asList(first, second); }
        private static void highlight(ToggleButton button, boolean active) {
            if (active && !button.getStyleClass().contains(HIGHLIGHT)) button.getStyleClass().add(HIGHLIGHT);
            else if (!active) button.getStyleClass().remove(HIGHLIGHT);
        }
        private static ToggleButton option(String text) {
            ToggleButton button = new ToggleButton(text); button.getStyleClass().add("setup-choice");
            Circle outer = new Circle(6.9); outer.getStyleClass().add("radio-ring");
            Circle dot = new Circle(3.3); dot.getStyleClass().add("radio-dot"); dot.visibleProperty().bind(button.selectedProperty());
            StackPane radio = new StackPane(outer, dot); radio.setMinSize(14, 14); radio.setMaxSize(14, 14);
            button.setGraphic(radio); button.setGraphicTextGap(7.7); button.setMinHeight(34);
            button.focusedProperty().addListener((p, before, focused) ->
                    highlight(button, Boolean.TRUE.equals(focused)));
            button.setOnMouseMoved(event -> {
                button.requestFocus(); highlight(button, true);
            });
            button.setOnMouseExited(event -> highlight(button, false));
            button.addEventHandler(ActionEvent.ACTION, event -> highlight(button, false));
            return button;
        }
    }
    /** On/Off choice for power-ups. */
    static final class PowerUps extends HBox {
        /** Power-ups On option. */
        final ToggleButton toggle;
        /** Power-ups Off option. */
        final ToggleButton off;
        /**
         * Creates the power-up On/Off choice.
         * @param selected whether power-ups start enabled
         * @param changed receives true when On is selected and false when Off is selected
         */
        PowerUps(boolean selected, Consumer<Boolean> changed) {
            Choice choice = new Choice("On", "Off", !selected, value -> changed.accept(!value));
            toggle = choice.first; off = choice.second;
            toggle.setAccessibleText("Power-ups on"); off.setAccessibleText("Power-ups off");
            getChildren().add(choice);
        }
    }
}
