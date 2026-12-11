package org.comp2059.pong.fx;

import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/** Fails explicitly when the packaged application is missing a required presentation asset. */
final class UiResources {
    private UiResources() { }
    static URL url(String path) { return Objects.requireNonNull(UiResources.class.getResource(path), "Missing interface asset: " + path); }
    static InputStream open(String path) { return Objects.requireNonNull(UiResources.class.getResourceAsStream(path), "Missing interface asset: " + path); }
}
