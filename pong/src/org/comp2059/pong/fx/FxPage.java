package org.comp2059.pong.fx;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/** A single-use page product that binds content into the window's shared dark scene. */
abstract class FxPage implements AutoCloseable {
    static final int WIDTH = 1024;
    static final int HEIGHT = 650;
    private final Parent root;
    private boolean shown;
    private boolean closed;

    FxPage(Parent root) {
        this.root = root;
        if (root instanceof Region) MenuStyle.pageRoot((Region) root);
    }

    // Template Method: attach content, bind its owned behaviour, and install only the first scene.
    final void show(Stage stage) {
        if (shown || closed) {
            throw new IllegalStateException("A page can only be shown once");
        }
        shown = true;
        Scene scene = stage.getScene();
        boolean first = scene == null;
        if (first) {
            scene = new Scene(new LogicalViewport(root), WIDTH, HEIGHT, Color.web(MenuStyle.MENU_BACKGROUND));
        } else {
            scene.setFill(Color.web(MenuStyle.MENU_BACKGROUND));
            scene.setRoot(new LogicalViewport(root));
        }
        BackgroundTheme.current(scene).apply(scene);
        bind(scene, stage);
        if (first) stage.setScene(scene);
    }

    abstract void bind(Scene scene, Stage stage);

    abstract void release();

    /** Releases this page's callbacks and resources exactly once. */
    @Override
    public final void close() {
        if (!closed) {
            closed = true;
            release();
        }
    }
}
