/**
 * Coordinates classic Pong sessions, logical input, computer opponents and live previews.
 *
 * <p>{@link org.comp2059.pong.control.PongSessionController} converts monotonic
 * clock readings into ball ticks and continuous paddle movement.
 * {@link org.comp2059.pong.control.PaddleInput} accepts logical actions without
 * depending on JavaFX key events. Game flow and navigation replace sessions and
 * close their resources when the user leaves a game.
 *
 * <p>Computer steering and home previews use the same model rules as playable
 * sessions. Previews own isolated games and do not save results. All operations
 * run on the caller's owning thread, keeping timing and input separate from
 * scene construction and drawing.
 */
package org.comp2059.pong.control;
