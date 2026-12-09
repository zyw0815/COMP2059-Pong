package org.comp2059.pong.history;

import java.io.IOException;
import java.util.function.Supplier;

/** Captures at most one natural completion for one playable game and retries that same record. */
public final class CompletionRecorder {
    private final HistoryStore store;

    /** Creates an empty capture for a new playable game.
     * @param store local history destination
     */
    public CompletionRecorder(HistoryStore store) { this.store = store; }

    /** Accepts a natural terminal callback, ignoring incomplete updates and duplicate callbacks.
     * @param terminal true only for a naturally finished game
     * @param capture supplies the immutable result on first completion
     * @throws IOException if persistence failed; the result must remain retryable
     */
    public void complete(boolean terminal, Supplier<GameRecord> capture) throws IOException { }

    /** Retries the previously captured result without changing its identity or date.
     * @throws IOException if persistence is still unavailable
     */
    public void retry() throws IOException { }
}
