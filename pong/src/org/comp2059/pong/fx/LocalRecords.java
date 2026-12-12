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
    /** Window-owned store used to persist completed games and load Records. */
    final HistoryStore store;
    private final List<Capture> pending = new ArrayList<>();

    /**
     * Creates the completion boundary shared across page replacements.
     * @param store persistent completed-game store
     */
    LocalRecords(HistoryStore store) { this.store = store; }

    /**
     * Allocates a stable identity and once-only recorder for a new playable game.
     * @param match captured participant names and match setup
     * @return a new per-game capture
     */
    Capture begin(MatchIdentity match) { return new Capture(match); }

    /**
     * Summarises results still awaiting storage.
     * @return a retry message, or an empty string when none are pending
     */
    String pendingMessage() { return pending.isEmpty() ? "" : pending.size() + " result(s) not saved. Retry before closing Pong."; }

    /** Retries every pending capture, retaining any that still fail to save. */
    void retry() {
        for (Capture capture : new ArrayList<>(pending)) {
            try { capture.recorder.retry(); capture.notice = "Result saved."; pending.remove(capture); }
            catch (IOException e) { capture.notice = "Not saved. Open Records to retry."; }
        }
    }

    /** Per-game identity and completion recorder; a failed save remains owned by the window. */
    final class Capture {
        /** Participant names and setup captured when Play was activated. */
        final MatchIdentity match;
        private final String id = UUID.randomUUID().toString();
        private final CompletionRecorder recorder = new CompletionRecorder(store);
        private String notice = "";

        /**
         * Allocates a stable record ID and once-only recorder for one game.
         * @param match immutable participant names and setup
         */
        Capture(MatchIdentity match) { this.match = match; }

        /**
         * Records a classic result only when its rally also completes the game.
         * @param result completed-rally result; nonterminal rallies are ignored
         * @param activeNanos simulated active-play time, excluding waits and pause
         */
        void classic(RoundResult result, long activeNanos) {
            complete(result.isGameComplete(), () -> new GameRecord.Score(result.getLeftScore(), result.getRightScore(),
                    0, 0, result.getScoringPlayer() == 1, activeNanos));
        }

        /**
         * Records a naturally completed Boss encounter once.
         * @param result terminal encounter result, or null before completion
         */
        void boss(BreakoutResult result) {
            if (result != null) complete(true, () -> new GameRecord.Score(result.score, 0, result.phase,
                    result.lives, result.victory, result.activeNanos));
        }

        /**
         * Returns the latest save or retry feedback for this game.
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
