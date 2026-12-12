/**
 * Stores completed games and derives history and comparable ranking groups.
 *
 * <p>Immutable match identities and game records capture player names, rules
 * and outcomes. {@link org.comp2059.pong.history.CompletionRecorder} captures
 * one terminal result and retries that same record after a failed save.
 * {@link org.comp2059.pong.history.HistoryStore} reads and writes versioned
 * UTF-8 CSV, checks record identities and replaces files atomically under a
 * save lock. Ranking rules compare compatible games without changing records.
 *
 * <p>{@link org.comp2059.pong.history.DataFiles} resolves storage locations for
 * development and packaged launches. File formats and persistence policy stay
 * outside the gameplay models and JavaFX pages.
 */
package org.comp2059.pong.history;
