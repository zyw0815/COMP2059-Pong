package org.comp2059.pong.fx;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.comp2059.pong.history.DataFiles;
import org.comp2059.pong.history.GameRecord;
import org.comp2059.pong.history.HistoryStore;
import org.comp2059.pong.history.MatchIdentity;

/** CI-only real-view and persistence check; never included in the distributable. */
public final class PackageSmoke {
    private PackageSmoke() { }

    /**
     * Opens the production MAIN view with isolated storage, verifies it and closes its window.
     * @param args one expected absolute user-data path
     * @throws Exception if startup, resources or persistence fail
     */
    public static void main(String[] args) throws Exception {
        Path expected = Paths.get(args[0]).toAbsolutePath().normalize();
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.startup(() -> {
            FxPongApplication application = new FxPongApplication();
            Stage stage = new Stage();
            try {
                application.start(stage);
                PauseTransition wait = new PauseTransition(Duration.seconds(1));
                wait.setOnFinished(event -> {
                    try {
                        verify(stage, expected);
                        System.out.println("PACKAGE_SMOKE_PASS " + expected);
                    } catch (Throwable error) {
                        failure.set(error);
                    } finally {
                        application.stop();
                        stage.close();
                        Platform.exit();
                        done.countDown();
                    }
                });
                wait.play();
            } catch (Throwable error) {
                failure.set(error);
                stage.close();
                Platform.exit();
                done.countDown();
            }
        });
        if (!done.await(40, TimeUnit.SECONDS)) throw new AssertionError("JavaFX startup timed out");
        if (failure.get() != null) throw new AssertionError("Packaged game check failed", failure.get());
    }

    private static void verify(Stage stage, Path expected) throws Exception {
        check(stage.isShowing() && stage.getScene().getWidth() > 0, "MAIN window");
        check(stage.getScene().getRoot().lookupAll(".button").size() >= 4, "MAIN controls");
        for (String resource : new String[] {"help.tsv", "zh.tsv", "presentation.css",
                "fonts/Barlow-Regular.ttf", "fonts/ChakraPetch-SemiBold.ttf",
                "fonts/Barlow-OFL.txt", "fonts/ChakraPetch-OFL.txt",
                "sounds/button.wav", "sounds/paddle.wav", "sounds/wall.wav", "sounds/brick.wav",
                "sounds/shield.wav", "sounds/core.wav", "sounds/pickup.wav",
                "sounds/lost.wav", "sounds/victory.wav"}) {
            check(PackageSmoke.class.getResource(resource) != null, resource);
        }
        check(Boolean.getBoolean("pong.packaged"), "launcher packaged flag");
        check(DataFiles.directory().equals(expected), "user storage location");
        check(!Files.exists(expected), "fresh isolated data directory");
        BackgroundSettings settings = new BackgroundSettings(expected.resolve("settings.properties"));
        settings.chinese = true;
        settings.select(BackgroundTheme.COCOA);
        BackgroundSettings reloaded = new BackgroundSettings(expected.resolve("settings.properties"));
        check(reloaded.chinese && reloaded.theme == BackgroundTheme.COCOA, "preferences reload");
        HistoryStore history = new HistoryStore(expected.resolve("history.csv"));
        GameRecord record = new GameRecord("95dfb390-3f28-4e31-8fda-8fc5fe06df07", Instant.now(),
                new MatchIdentity("张, 三", "Computer", MatchIdentity.Mode.COMPUTER, "EASY", true),
                new GameRecord.Score(11, 5, 0, 0, true, 12_000_000_000L));
        check(history.save(record), "history save");
        GameRecord loaded = new HistoryStore(expected.resolve("history.csv")).read().get(0);
        check(loaded.id.equals(record.id) && loaded.match.first.equals("张, 三"), "history reload");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
