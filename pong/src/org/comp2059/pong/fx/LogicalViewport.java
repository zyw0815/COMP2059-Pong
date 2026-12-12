package org.comp2059.pong.fx;

import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;

/** Scales a fixed logical court uniformly, preserving all gameplay coordinates. */
final class LogicalViewport extends Pane {
    private final Parent content;
    private final Group group;
    /**
     * Wraps content in a uniformly scaled 1024 by 650 logical viewport.
     * @param content page content whose logical coordinates must stay fixed
     */
    LogicalViewport(Parent content) {
        this.content = content; group = new Group(content); group.setAutoSizeChildren(false); getChildren().add(group);
        setPrefSize(FxPage.WIDTH, FxPage.HEIGHT);
    }
    @Override protected void layoutChildren() {
        content.resize(FxPage.WIDTH, FxPage.HEIGHT);
        double scale = Math.min(getWidth() / FxPage.WIDTH, getHeight() / FxPage.HEIGHT);
        group.setScaleX(scale); group.setScaleY(scale);
        group.setLayoutX((getWidth() - FxPage.WIDTH) / 2);
        group.setLayoutY((getHeight() - FxPage.HEIGHT) / 2);
    }
}
