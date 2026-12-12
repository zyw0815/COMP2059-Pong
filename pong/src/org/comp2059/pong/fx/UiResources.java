package org.comp2059.pong.fx;

import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/** Fails explicitly when the packaged application is missing a required presentation asset. */
final class UiResources {
    private UiResources() { }
    /**
     * Locates a packaged interface resource relative to this class's package.
     * @param path relative asset path, or an absolute classpath resource path
     * @return resource URL
     * @throws NullPointerException if the asset is missing
     */
    static URL url(String path) { return Objects.requireNonNull(UiResources.class.getResource(path), "Missing interface asset: " + path); }
    /**
     * Opens a packaged interface resource for reading.
     * @param path relative asset path, or an absolute classpath resource path
     * @return a stream that the caller must close
     * @throws NullPointerException if the asset is missing
     */
    static InputStream open(String path) { return Objects.requireNonNull(UiResources.class.getResourceAsStream(path), "Missing interface asset: " + path); }
}
