package org.comp2059.pong.history;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Locates the same project data directory for Maven and IDE launches, independent of their working directory. */
public final class DataFiles {
    private DataFiles() { }

    /** Finds the Maven project enclosing the loaded classes; an explicit override supports isolated tests.
     * @return absolute pong/data path
     */
    public static Path directory() {
        String override = System.getProperty("pong.dataDir");
        if (override != null) return Paths.get(override).toAbsolutePath().normalize();
        try {
            Path location = Paths.get(DataFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (Path p = location; p != null; p = p.getParent()) {
                if (Files.isRegularFile(p.resolve("pom.xml"))) return p.resolve("data").toAbsolutePath().normalize();
                if (Files.isRegularFile(p.resolve("pong/pom.xml"))) return p.resolve("pong/data").toAbsolutePath().normalize();
            }
        } catch (URISyntaxException e) { throw new IllegalStateException("Cannot locate application data", e); }
        throw new IllegalStateException("Launch from the Maven project so pong/data can be located");
    }
}
