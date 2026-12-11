package org.comp2059.pong.history;

import java.io.IOException;
import java.util.function.Supplier;

/** Captures at most one natural completion for one playable game and retries that same record. */
public final class CompletionRecorder {
    private final HistoryStore store;
    private GameRecord captured;
    private boolean saved;

    /** Creates an empty capture for a new playable game.
     * @param store local history destination
     */
    public CompletionRecorder(HistoryStore store) { this.store = store; }

    /** Accepts a natural terminal callback, ignoring incomplete updates and duplicate callbacks.
     * @param terminal true only for a naturally finished game
     * @param capture supplies the immutable result on first completion
     * @throws IOException if persistence failed; the result must remain retryable
     */
    public void complete(boolean terminal, Supplier<GameRecord> capture) throws IOException {
        if (terminal && captured == null) {
            captured = capture.get();
            retry();
        }
    }

    /** Retries the previously captured result without changing its identity or date.
     * @throws IOException if persistence is still unavailable
     */
    public void retry() throws IOException {
        if (captured != null && !saved) {
            store.save(captured);
            saved = true;
        }
    }

    /** Reports whether a captured completion still needs persistence.
     * @return true after a failed save until retry succeeds
     */
    public boolean isPending() { return captured != null && !saved; }
}
