package org.comp2059.pong.fx;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.comp2059.pong.RoundResult;
import org.comp2059.pong.breakout.BreakoutResult;
import org.comp2059.pong.history.CompletionRecorder;
import org.comp2059.pong.history.GameRecord;
import org.comp2059.pong.history.HistoryStore;
import org.comp2059.pong.history.MatchIdentity;

/** Window-owned completion boundary; failed records survive page replacement and can be retried from Records. */
final class LocalRecords {
    /** Store used by result capture and the Records page. */
    final HistoryStore store;
    private final List<Capture> pending = new ArrayList<>();

    /**
     * Creates result tracking that survives page changes.
     * @param store persistent completed-game store
     */
    LocalRecords(HistoryStore store) { this.store = store; }

    /**
     * Starts a per-game capture with a stable record ID.
     * @param match captured participant names and match setup
     * @return a new capture for the match
     */
    Capture begin(MatchIdentity match) { return new Capture(match); }

    /**
     * Reports how many completed results still need saving.
     * @return a retry message, or an empty string when none are pending
     */
    String pendingMessage() { return pending.isEmpty() ? "" : pending.size() + " result(s) not saved. Retry before closing Pong."; }

    /** Retries pending saves and keeps any that still fail. */
    void retry() {
        for (Capture capture : new ArrayList<>(pending)) {
            try { capture.recorder.retry(); capture.notice = "Result saved."; pending.remove(capture); }
            catch (IOException e) { capture.notice = "Not saved. Open Records to retry."; }
        }
    }

    /** Tracks one game's record ID, save status and retry data. */
    final class Capture {
        /** Names and setup captured when Play was pressed. */
        final MatchIdentity match;
        private final String id = UUID.randomUUID().toString();
        private final CompletionRecorder recorder = new CompletionRecorder(store);
        private String notice = "";

        /**
         * Creates a stable ID and once-only recorder for a game.
         * @param match captured participant names and setup
         */
        Capture(MatchIdentity match) { this.match = match; }

        /**
         * Saves a classic result if the rally ended the game.
         * @param result completed-rally result; nonterminal rallies are ignored
         * @param activeNanos simulated active-play time, excluding waits and pause
         */
        void classic(RoundResult result, long activeNanos) {
            complete(result.isGameComplete(), () -> new GameRecord.Score(result.getLeftScore(), result.getRightScore(),
                    0, 0, result.getScoringPlayer() == 1, activeNanos));
        }

        /**
         * Saves a completed Boss encounter once.
         * @param result terminal encounter result, or null before completion
         */
        void boss(BreakoutResult result) {
            if (result != null) complete(true, () -> new GameRecord.Score(result.score, 0, result.phase,
                    result.lives, result.victory, result.activeNanos));
        }

        /**
         * Returns this game's save status.
         * @return status text, or an empty string before a save attempt
         */
        String notice() { return notice; }

        private void complete(boolean terminal, Supplier<GameRecord.Score> score) {
            try {
                recorder.complete(terminal, () -> new GameRecord(id, Instant.now(), match, score.get()));
                if (terminal && !recorder.isPending()) notice = "Result saved.";
            } catch (IOException e) {
                notice = "Not saved. Open Records to retry.";
                if (!pending.contains(this)) pending.add(this);
            }
        }
    }
}
