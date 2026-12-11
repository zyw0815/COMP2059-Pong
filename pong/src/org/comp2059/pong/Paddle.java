package org.comp2059.pong;

import java.awt.Rectangle;

/** Owns a paddle's position, dimensions and vertical movement within its playfield. */
public class Paddle {
    static final int DEFAULT_WIDTH = 10;
    static final int DEFAULT_HEIGHT = 110;

    private final int width;
    private int height;
    private int x;
    private int y;
    private double resizeRemainder;
    private PlayfieldBounds playfield = PlayfieldBounds.UNINITIALIZED;
    private boolean enabled = true;

    /** Creates the off-field paddle used before the table is laid out. */
    public Paddle() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT, -DEFAULT_WIDTH, -DEFAULT_HEIGHT);
    }

    /**
     * Creates a paddle with original dimensions at the specified location.
     *
     * @param width width in pixels
     * @param height height in pixels
     * @param xLoc horizontal position of the left edge in pixels
     * @param yLoc vertical position of the top edge in pixels
     */
    public Paddle(int width, int height, int xLoc, int yLoc) {
        this.width = width;
        this.height = height;
        x = xLoc;
        y = yLoc;
    }

    /**
     * Places the paddle directly during layout or controlled setup.
     * Use {@link #move(int)} for playfield-clamped movement during play.
     *
     * @param xLoc horizontal position of the left edge in pixels
     * @param yLoc vertical position of the top edge in pixels
     */
    public void setLocation(int xLoc, int yLoc) {
        x = xLoc;
        y = yLoc;
        resizeRemainder = 0;
    }

    /**
     * Returns a copy of the paddle's whole-pixel drawing bounds.
     *
     * @return a rectangle independent of the paddle's geometry
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }

    int getWidth() {
        return width;
    }

    int getHeight() {
        return height;
    }

    void resize(int nextHeight) {
        if (nextHeight == height) return;
        double center = y + height / 2.0 + resizeRemainder;
        height = nextHeight;
        int top = (int) Math.round(center - nextHeight / 2.0);
        y = Math.max(playfield.top, Math.min(top, Math.max(playfield.top, playfield.bottom - height)));
        // Retain the half-pixel center hidden by an odd whole-pixel height.
        resizeRemainder = y == top ? center - (y + height / 2.0) : 0;
    }

    double getMinX() {
        return x;
    }

    double getMaxX() {
        return x + (double) width;
    }

    double getMinY() {
        return y;
    }

    double getMaxY() {
        return y + (double) height;
    }

    double getCenterX() {
        return x + width / 2.0;
    }

    boolean isEmpty() {
        return width <= 0 || height <= 0;
    }

    /**
     * Uses the owning table's bounds for subsequent moves.
     *
     * @param playfield the non-null bounds of the owning table
     */
    void setPlayfieldBounds(PlayfieldBounds playfield) {
        this.playfield = playfield;
    }

    /**
     * Sets whether play can move the paddle.
     *
     * @param enabled true to allow movement
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Moves an enabled paddle within its own table's vertical playfield bounds.
     * If its height exceeds the field, its top edge stays at the upper
     * boundary. A disabled paddle keeps its current position.
     *
     * @param distance the requested vertical displacement in pixels
     */
    public void move(int distance) {
        if (enabled) {
            int lowestTop = Math.max(playfield.top, playfield.bottom - height);
            int requested = y + distance;
            y = Math.max(playfield.top, Math.min(requested, lowestTop));
            if (y != requested) resizeRemainder = 0;
        }
    }

}
