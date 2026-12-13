package org.comp2059.pong;

/**
 * Immutable edge coordinates shared by the ball and paddles of one table.
 * The table creates new bounds on reset using its own dimensions.
 */
public final class PlayfieldBounds {
    /** Zero-sized bounds used before a session is laid out. */
    static final PlayfieldBounds UNINITIALIZED = new PlayfieldBounds(0, 0, 0, 0);

    /** Left scoring-line X coordinate in pixels. */
    final int left;
    /** Right scoring-line X coordinate in pixels. */
    final int right;
    /** Top wall Y coordinate in pixels. */
    final int top;
    /** Bottom wall Y coordinate in pixels. */
    final int bottom;

    /**
     * Stores the four edges in the table's coordinate system.
     *
     * @param left left scoring line in pixels
     * @param right right scoring line in pixels
     * @param top top wall in pixels
     * @param bottom bottom wall in pixels
     */
    public PlayfieldBounds(int left, int right, int top, int bottom) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
    }

    /** Returns the left scoring line in pixels.
     * @return the left scoring line in pixels
     */
    public int getLeft() {
        return left;
    }

    /** Returns the right scoring line in pixels.
     * @return the right scoring line in pixels
     */
    public int getRight() {
        return right;
    }

    /** Returns the top wall in pixels.
     * @return the top wall in pixels
     */
    public int getTop() {
        return top;
    }

    /** Returns the bottom wall in pixels.
     * @return the bottom wall in pixels
     */
    public int getBottom() {
        return bottom;
    }
}
