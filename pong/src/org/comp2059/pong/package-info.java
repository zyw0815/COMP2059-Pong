/**
 * Models classic Pong physics, scoring and power-up state independently of JavaFX.
 *
 * <p>{@link org.comp2059.pong.GameSession} owns one game's ball, paddles, scores
 * and held controls. Collision queries and paddle deflection keep contact rules
 * separate from rendering. Immutable snapshots expose the current state, while
 * score and round observers report completed changes on the owning thread.
 *
 * <p>The challenge mode reuses effect and deflection rules from this package,
 * but each session retains its own mutable state. Controllers supply input and
 * elapsed time; the model does not create timers or write game records.
 */
package org.comp2059.pong;
