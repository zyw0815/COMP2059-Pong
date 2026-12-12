/**
 * Classic Pong physics, scores, held controls and power-up rules.
 *
 * <p>{@link org.comp2059.pong.GameSession} manages the ball, paddles and scores
 * for one game. Contact queries and paddle deflection handle collisions.
 * Views read snapshots; score and round observers receive completed changes.
 *
 * <p>Boss encounters reuse the effect and deflection rules, with separate game
 * state. Controllers drive input and time on the same thread. The model does
 * not schedule timers or save results.
 */
package org.comp2059.pong;
