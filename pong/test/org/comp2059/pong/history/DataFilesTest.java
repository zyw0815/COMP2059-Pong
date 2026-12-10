package org.comp2059.pong.history;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class DataFilesTest {
    @TempDir Path directory;
    private String previousDirectory;
    private String previousPackaged;

    @BeforeEach void isolateLaunchProperties() {
        previousDirectory = System.getProperty("pong.dataDir");
        previousPackaged = System.getProperty("pong.packaged");
        System.clearProperty("pong.dataDir"); System.clearProperty("pong.packaged");
    }

    @AfterEach void restoreLaunchProperties() {
        restore("pong.dataDir", previousDirectory); restore("pong.packaged", previousPackaged);
    }

    @Test void explicitRelativeDirectoryOverridesPackagedMode() {
        Path relative = java.nio.file.Paths.get("chosen", "..", "override-data");
        System.setProperty("pong.dataDir", relative.toString());
        System.setProperty("pong.packaged", "true");
        assertEquals(relative.toAbsolutePath().normalize(), DataFiles.directory());
    }

    @Test void developmentStillUsesTheLoadedMavenProject() {
        Path selected = DataFiles.directory();
        assertEquals("data", selected.getFileName().toString());
        assertTrue(selected.isAbsolute());
        assertTrue(Files.isRegularFile(selected.getParent().resolve("pom.xml")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"false", "not-true"})
    void onlyAnEnabledPackagedFlagChangesTheDefault(String value) {
        Path development = DataFiles.directory();
        System.setProperty("pong.packaged", value);
        assertEquals(development, DataFiles.directory());
    }

    @Test void packagedFlagDoesNotUseTheDevelopmentProject() {
        Path development = DataFiles.directory();
        System.setProperty("pong.packaged", "true");
        String os = System.getProperty("os.name", "");
        String normalized = os.toLowerCase(Locale.ROOT);
        if (normalized.startsWith("windows") || normalized.startsWith("mac")) {
            assertEquals(DataFiles.userDirectory(os, System.getProperty("user.home"),
                    System.getenv("LOCALAPPDATA")), DataFiles.directory());
            assertNotEquals(development, DataFiles.directory());
        } else {
            assertThrows(IllegalStateException.class, DataFiles::directory);
        }
    }

    @Test void windowsPrefersAnAbsoluteLocalAppDataWithoutNeedingHome() {
        Path local = directory.resolve("cache/../Local");
        Path selected = DataFiles.userDirectory("Windows 11", null, local.toString());
        assertEquals(directory.resolve("Local/Pong"), selected);
        assertFalse(Files.exists(selected), "resolving a directory must not create storage");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "relative-cache"})
    void windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute(String local) {
        Path home = directory.resolve("home");
        assertEquals(home.resolve("AppData/Local/Pong"),
                DataFiles.userDirectory("Windows 10", home.toString(), local));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Mac OS X", "macOS"})
    void macUsesApplicationSupportAndIgnoresWindowsEnvironment(String os) {
        Path home = directory.resolve("home");
        assertEquals(home.resolve("Library/Application Support/Pong"),
                DataFiles.userDirectory(os, home.toString(), directory.resolve("Local").toString()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"relative-home"})
    void missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory(String home) {
        assertThrows(IllegalStateException.class, () -> DataFiles.userDirectory("macOS", home, null));
        assertThrows(IllegalStateException.class, () -> DataFiles.userDirectory("Windows 11", home, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Linux", "Darwin"})
    void unsupportedPackagedPlatformsFailInsteadOfSelectingWindowsStorage(String os) {
        String home = directory.toString();
        assertThrows(IllegalStateException.class,
                () -> DataFiles.userDirectory(os, home, home));
    }

    @Test void developmentChoosesTheNearestEnclosingMavenProject() throws Exception {
        Files.createFile(directory.resolve("pom.xml"));
        Path nested = Files.createDirectories(directory.resolve("nested"));
        Files.createFile(nested.resolve("pom.xml"));
        assertEquals(nested.resolve("data"), DataFiles.projectDirectory(nested.resolve("target/classes")));
    }

    @Test void repositoryRootCanLocateThePongModule() throws Exception {
        Path module = Files.createDirectories(directory.resolve("repository/pong"));
        Files.createFile(module.resolve("pom.xml"));
        assertEquals(module.resolve("data"),
                DataFiles.projectDirectory(directory.resolve("repository/out/classes")));
    }

    @Test void missingDevelopmentProjectHasAnExplicitFailure() {
        Path missing = directory.resolve("app/game.jar");
        assertThrows(IllegalStateException.class,
                () -> DataFiles.projectDirectory(missing));
    }

    @Test void savingCreatesUserStorageWithoutMigratingOrReplacingDevelopmentHistory() throws Exception {
        HistoryStore development = new HistoryStore(directory.resolve("project/data/history.csv"));
        GameRecord old = CompletionRecorderTest.sample(); development.save(old);
        byte[] before = Files.readAllBytes(directory.resolve("project/data/history.csv"));
        Path userData = DataFiles.userDirectory("macOS", directory.resolve("home").toString(), null);
        assertFalse(Files.exists(userData));
        HistoryStore packaged = new HistoryStore(userData.resolve("history.csv"));
        assertTrue(packaged.read().isEmpty(), "development data is not migrated automatically");
        GameRecord current = CompletionRecorderTest.sample(); packaged.save(current);
        assertEquals(current.id, new HistoryStore(userData.resolve("history.csv")).read().get(0).id);
        assertArrayEquals(before, Files.readAllBytes(directory.resolve("project/data/history.csv")));
        assertEquals(old.id, development.read().get(0).id);
    }

    private static void restore(String key, String value) {
        if (value == null) System.clearProperty(key); else System.setProperty(key, value);
    }
}
