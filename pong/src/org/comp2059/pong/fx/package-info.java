/**
 * JavaFX pages, rendering, input adapters and window settings.
 *
 * <p>{@link org.comp2059.pong.fx.FxPongApplication} creates pages and handles
 * navigation. {@link org.comp2059.pong.fx.FxPage} defines when pages bind and
 * release their resources. Input adapters pass logical actions to controllers;
 * views draw model snapshots.
 *
 * <p>Pages provide setup, previews, help, records, themes, language, key mappings
 * and sound. They send completed results to the history service and release
 * timers, handlers and callbacks on close. Presentation runs on the JavaFX thread.
 */
package org.comp2059.pong.fx;
