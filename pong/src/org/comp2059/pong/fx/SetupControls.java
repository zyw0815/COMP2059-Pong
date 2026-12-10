package org.comp2059.pong.fx;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

/** Compact radio choices shared by Classic and Breakout setup. */
final class SetupControls {
    private SetupControls() { }
    static final class Choice extends HBox {
        final ToggleButton first;
        final ToggleButton second;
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
        List<ButtonBase> controls() { return Arrays.asList(first, second); }
        private static ToggleButton option(String text) {
            ToggleButton button = new ToggleButton(text); button.getStyleClass().add("setup-choice");
            Circle outer = new Circle(6.9); outer.getStyleClass().add("radio-ring");
            Circle dot = new Circle(3.3); dot.getStyleClass().add("radio-dot"); dot.visibleProperty().bind(button.selectedProperty());
            StackPane radio = new StackPane(outer, dot); radio.setMinSize(14, 14); radio.setMaxSize(14, 14);
            button.setGraphic(radio); button.setGraphicTextGap(7.7); button.setMinHeight(34);
            return button;
        }
    }
    static final class PowerUps extends HBox {
        final ToggleButton toggle;
        final ToggleButton off;
        PowerUps(boolean selected, Consumer<Boolean> changed) {
            Choice choice = new Choice("On", "Off", !selected, value -> changed.accept(!value));
            toggle = choice.first; off = choice.second;
            toggle.setAccessibleText("Power-ups on"); off.setAccessibleText("Power-ups off");
            getChildren().add(choice);
        }
    }
}
