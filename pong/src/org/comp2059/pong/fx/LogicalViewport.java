package org.comp2059.pong.fx;

import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/** Scales a fixed logical court uniformly, preserving all gameplay coordinates. */
final class LogicalViewport extends Pane {
    private final Parent content;
    private final Group group;
    LogicalViewport(Parent content) {
        this.content = content; group = new Group(content); getChildren().add(group);
        setPrefSize(FxPage.WIDTH, FxPage.HEIGHT);
    }
    @Override protected void layoutChildren() {
        if (content instanceof Region) ((Region) content).resize(FxPage.WIDTH, FxPage.HEIGHT);
        double scale = Math.min(getWidth() / FxPage.WIDTH, getHeight() / FxPage.HEIGHT);
        group.setScaleX(scale); group.setScaleY(scale);
        group.setLayoutX((getWidth() - FxPage.WIDTH) / 2);
        group.setLayoutY((getHeight() - FxPage.HEIGHT) / 2);
    }
}
