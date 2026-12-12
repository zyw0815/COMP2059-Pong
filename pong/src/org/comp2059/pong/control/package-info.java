/**
 * Session timing, logical input, computer steering and classic-game previews.
 *
 * <p>{@link org.comp2059.pong.control.PongSessionController} uses a monotonic
 * clock to advance ball ticks and paddle movement.
 * {@link org.comp2059.pong.control.PaddleInput} accepts movement actions
 * without JavaFX events. Game flow and navigation close sessions when replacing them.
 *
 * <p>The computer and previews use the playable model's rules. Previews run
 * separate games and do not save results. Calls run on the caller's thread;
 * scene layout and drawing remain in the JavaFX package.
 */
package org.comp2059.pong.control;
