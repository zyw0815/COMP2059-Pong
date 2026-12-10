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
    final HistoryStore store;
    private final List<Capture> pending = new ArrayList<>();

    LocalRecords(HistoryStore store) { this.store = store; }

    Capture begin(MatchIdentity match) { return new Capture(match); }

    String pendingMessage() { return pending.isEmpty() ? "" : pending.size() + " result(s) not saved. Retry before closing Pong."; }

    void retry() {
        for (Capture capture : new ArrayList<>(pending)) {
            try { capture.recorder.retry(); capture.notice = "Result saved."; pending.remove(capture); }
            catch (IOException e) { capture.notice = "Not saved. Open Records to retry."; }
        }
    }

    final class Capture {
        final MatchIdentity match;
        private final String id = UUID.randomUUID().toString();
        private final CompletionRecorder recorder = new CompletionRecorder(store);
        private String notice = "";

        Capture(MatchIdentity match) { this.match = match; }

        void classic(RoundResult result, long activeNanos) {
            complete(result.isGameComplete(), () -> new GameRecord.Score(result.getLeftScore(), result.getRightScore(),
                    0, 0, result.getScoringPlayer() == 1, activeNanos));
        }

        void boss(BreakoutResult result) {
            if (result != null) complete(true, () -> new GameRecord.Score(result.score, 0, result.phase,
                    result.lives, result.victory, result.activeNanos));
        }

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
