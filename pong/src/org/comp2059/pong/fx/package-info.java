/**
 * Builds the JavaFX interface and manages window-owned presentation resources.
 *
 * <p>{@link org.comp2059.pong.fx.FxPongApplication} creates pages and coordinates
 * navigation. Page subclasses share the display and release lifecycle defined
 * by {@link org.comp2059.pong.fx.FxPage}. Input adapters translate JavaFX events
 * into logical actions, while game views draw immutable model snapshots.
 *
 * <p>This package contains menus, setup forms, live demonstrations, artwork,
 * themes, language, key mappings and sound. It also connects completed games to
 * the history service. Pages release their timers, event handlers and callbacks
 * when closed. These responsibilities stay on the JavaFX application thread,
 * separate from gameplay rules and CSV encoding.
 */
package org.comp2059.pong.fx;
