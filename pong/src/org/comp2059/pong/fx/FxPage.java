package org.comp2059.pong.fx;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/** A single-use page product that binds content into the window's shared dark scene. */
abstract class FxPage implements AutoCloseable {
    /** Logical page width before viewport scaling. */
    static final int WIDTH = 1024;
    /** Logical page height before viewport scaling. */
    static final int HEIGHT = 650;
    private final Parent root;
    private boolean shown;
    private boolean closed;

    /**
     * Stores the root and applies page styling.
     * @param root content to attach when this page is shown
     */
    FxPage(Parent root) {
        this.root = root;
        if (root instanceof Region) MenuStyle.pageRoot((Region) root);
    }

    // Template Method: attach content, bind its owned behaviour, and install only the first scene.
    /**
     * Shows this page and binds its behaviour to the window.
     * Creates the scene on the first call; later pages reuse it.
     * Each page instance can be shown only once.
     * @param stage shared application window
     * @throws IllegalStateException if this page was already shown or closed
     */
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

    /**
     * Binds callbacks after the page content is attached.
     * @param scene window scene
     * @param stage owning application window
     */
    abstract void bind(Scene scene, Stage stage);

    /** Releases page callbacks and resources on the first close() call. */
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
