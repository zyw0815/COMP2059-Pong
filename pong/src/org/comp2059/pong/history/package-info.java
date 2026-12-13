/**
 * Completed-game storage, history and rankings.
 *
 * <p>Match identities and records capture names, rules and outcomes.
 * {@link org.comp2059.pong.history.CompletionRecorder} saves one terminal result
 * and retains it for retry after a write failure.
 * {@link org.comp2059.pong.history.HistoryStore} validates record IDs and reads
 * versioned UTF-8 CSV. Saves use a lock and atomic file replacement.
 *
 * <p>Ranking rules group comparable games without changing stored records.
 * {@link org.comp2059.pong.history.DataFiles} selects data paths for development
 * and packaged launches. Game models and views do not handle CSV encoding.
 */
package org.comp2059.pong.history;
