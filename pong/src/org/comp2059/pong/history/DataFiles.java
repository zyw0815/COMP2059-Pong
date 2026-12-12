package org.comp2059.pong.history;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/** Selects local storage for development launches and self-contained Windows/macOS games. */
public final class DataFiles {
    private DataFiles() { }

    /**
     * Resolves the shared directory for history and preferences without creating or migrating files.
     * An explicit {@code pong.dataDir} has priority. With {@code -Dpong.packaged=true}, Windows
     * uses LOCALAPPDATA/Pong (or user.home/AppData/Local/Pong if unavailable), and macOS uses
     * user.home/Library/Application Support/Pong. Otherwise, the enclosing Maven project supplies
     * {@code pong/data}, independently of the launch working directory.
     * @return absolute, normalized local data directory
     * @throws IllegalStateException if the development project or supported user directory cannot be located
     */
    public static Path directory() {
        String override = System.getProperty("pong.dataDir");
        if (override != null) return Paths.get(override).toAbsolutePath().normalize();
        if (Boolean.getBoolean("pong.packaged")) {
            return userDirectory(System.getProperty("os.name", ""),
                    System.getProperty("user.home"), System.getenv("LOCALAPPDATA"));
        }
        try {
            Path location = Paths.get(DataFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return projectDirectory(location);
        } catch (URISyntaxException e) { throw new IllegalStateException("Cannot locate application data", e); }
    }

    /**
     * Searches enclosing directories for the development Maven project.
     * No files or directories are created.
     * @param location code-source location from which to search upwards
     * @return the absolute normalized data path beside pom.xml, or under pong when
     *         the enclosing directory contains pong/pom.xml
     * @throws IllegalStateException if no enclosing Maven project is found
     */
    static Path projectDirectory(Path location) {
        for (Path p = location; p != null; p = p.getParent()) {
            if (Files.isRegularFile(p.resolve("pom.xml"))) return p.resolve("data").toAbsolutePath().normalize();
            if (Files.isRegularFile(p.resolve("pong/pom.xml"))) return p.resolve("pong/data").toAbsolutePath().normalize();
        }
        throw new IllegalStateException("Launch from the Maven project or set -Dpong.packaged=true");
    }

    /**
     * Resolves the packaged game's Windows or macOS data directory.
     * An absolute Windows LOCALAPPDATA takes priority over the home-directory fallback.
     * @param osName operating-system name, matched case-insensitively
     * @param home absolute user-home path, required when no usable Windows override exists
     * @param localAppData Windows local application-data path, or null when unavailable
     * @return normalized absolute Pong data directory without creating it
     * @throws IllegalStateException for an unsupported OS or a missing absolute home
     *         when that home is required
     */
    static Path userDirectory(String osName, String home, String localAppData) {
        String os = osName.toLowerCase(Locale.ROOT);
        if (os.startsWith("windows")) {
            if (localAppData != null && !localAppData.trim().isEmpty()) {
                Path local = Paths.get(localAppData);
                if (local.isAbsolute()) return local.resolve("Pong").normalize();
            }
            return userHome(home).resolve("AppData/Local/Pong").normalize();
        }
        if (os.startsWith("mac")) {
            return userHome(home).resolve("Library/Application Support/Pong").normalize();
        }
        throw new IllegalStateException("Packaged data directories require Windows or macOS");
    }

    private static Path userHome(String home) {
        Path directory = home == null || home.trim().isEmpty() ? null : Paths.get(home);
        if (directory == null || !directory.isAbsolute()) {
            throw new IllegalStateException("Cannot locate an absolute user home for packaged data");
        }
        return directory.normalize();
    }
}
