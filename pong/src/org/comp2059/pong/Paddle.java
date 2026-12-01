package org.comp2059.pong;

import java.awt.Rectangle;

/** Owns a paddle's position, dimensions and vertical movement within its playfield. */
public class Paddle {
    static final int DEFAULT_WIDTH = 10;
    static final int DEFAULT_HEIGHT = 110;

    private static final int STEP_DIVISOR = 7;
    private static int defaultWidth = DEFAULT_WIDTH;
    private static int defaultHeight = DEFAULT_HEIGHT;

    private final int width;
    private final int height;
    private int x;
    private int y;
    private PlayfieldBounds playfield = PlayfieldBounds.UNINITIALIZED;
    private boolean enabled = true;

    /** Creates the off-field paddle used before the table is laid out. */
    public Paddle() {
        this(defaultWidth, defaultHeight, -defaultWidth, -defaultHeight);
    }

    /**
     * Creates a paddle with fixed dimensions at the specified location.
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
    }

    /**
     * Returns a copy of the paddle's whole-pixel drawing bounds.
     *
     * @return a rectangle independent of the paddle's geometry
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    /**
     * Sets dimensions for future paddles constructed before table layout.
     *
     * @param w default width in pixels
     * @param h default height in pixels
     */
    public static void setSizePaddle(int w, int h) {
        defaultWidth = w;
        defaultHeight = h;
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
            y = Math.max(playfield.top, Math.min(y + distance, lowestTop));
        }
    }

    /**
     * Moves up by the whole-pixel field step, using at least one pixel
     * when space remains. Disabled paddles do not move.
     */
    public void moveUp() {
        move(-fieldStep());
    }

    /**
     * Moves down by the whole-pixel field step, using at least one pixel
     * when space remains. Disabled paddles do not move.
     */
    public void moveDown() {
        move(fieldStep());
    }

    private int fieldStep() {
        int tableHeight = playfield.bottom - playfield.top;
        return Math.max(1, tableHeight / STEP_DIVISOR);
    }
}
