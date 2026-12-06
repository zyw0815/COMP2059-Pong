package org.comp2059.pong.fx;

import javafx.scene.layout.Region;

/** A mode-labelled preview whose view and activity belong to one menu page. */
interface MenuPreview extends AutoCloseable {
    Region view();
    String modeName();
    void start();

    /** Releases the preview's animation and transient session. */
    @Override
    void close();
}
