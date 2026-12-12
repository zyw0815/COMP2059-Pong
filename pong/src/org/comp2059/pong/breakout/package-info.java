/**
 * Solo and cooperative brick challenges and the three-phase Boss encounter.
 *
 * <p>{@link org.comp2059.pong.breakout.BreakoutSession} manages the ball, paddles,
 * shields, core, projectiles, pickups and phase progression.
 * {@link org.comp2059.pong.breakout.BreakoutController} handles input, frame
 * timing, pause and disposal. Snapshots and results supply rendering and save data.
 *
 * <p>Previews run separate encounters with the same rules. Sessions reuse the
 * classic model's effect and deflection rules without sharing game state.
 * Calls run on one thread; drawing and persistence are handled elsewhere.
 */
package org.comp2059.pong.breakout;
