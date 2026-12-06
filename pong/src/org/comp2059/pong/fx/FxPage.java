package org.comp2059.pong.fx;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** A page product with a fixed, single-use display sequence and owned bindings. */
abstract class FxPage implements AutoCloseable {
    private final Parent root;
    private boolean shown;
    private boolean closed;

    FxPage(Parent root) {
        this.root = root;
    }

    // Template Method: each page binds its own behaviour before the scene becomes visible.
    final void show(Stage stage) {
        if (shown || closed) {
            throw new IllegalStateException("A page can only be shown once");
        }
        shown = true;
        Scene scene = new Scene(root);
        bind(scene, stage);
        stage.setScene(scene);
        stage.sizeToScene();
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
