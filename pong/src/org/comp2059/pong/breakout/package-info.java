/**
 * Implements solo and cooperative brick challenges and the three-phase Boss encounter.
 *
 * <p>{@link org.comp2059.pong.breakout.BreakoutSession} owns the ball, paddles,
 * shield formations, moving core, projectiles, pickups and progression rules.
 * {@link org.comp2059.pong.breakout.BreakoutController} applies held input and
 * frame timestamps, including pause and disposal. Immutable snapshots and
 * completion results provide data for rendering and result recording.
 *
 * <p>The automatic preview runs an isolated encounter with the same rules.
 * Sessions reuse shared power-up and paddle-deflection logic, but do not share
 * mutable state with classic Pong. JavaFX drawing and file persistence remain
 * outside this package; the owning thread supplies each advancement step.
 */
package org.comp2059.pong.breakout;
