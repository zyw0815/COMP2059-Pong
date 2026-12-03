package org.comp2059.pong;

import java.awt.geom.Point2D;
import java.lang.reflect.Field;
import javax.swing.Timer;

/** Shared controlled geometry and reflection access for the legacy Swing regressions. */
final class CollisionFixtures {
    static final int RADIUS = 6;
    private static final PlayfieldBounds DEFAULT_FIELD = new PlayfieldBounds(3, 787, 3, 416);

    private CollisionFixtures() {
        // Static fixture access only.
    }

    static Ball ballAt(int x, int y, int dx, int dy) {
        return ballAt(DEFAULT_FIELD, x, y, dx, dy);
    }

    static Ball ballAt(PlayfieldBounds playfield, int x, int y, int dx, int dy) {
        Ball ball = new Ball(playfield, RADIUS, dx, dy);
        ball.setLocation(x, y);
        return ball;
    }

    static Paddle leftPaddle() {
        return new Paddle(10, 110, 5, 150);
    }

    static Paddle rightPaddle() {
        return new Paddle(10, 110, 775, 150);
    }

    static Point2D.Double velocity(Ball ball) {
        return new Point2D.Double(
                (Double) read(Ball.class, ball, "xSpeed"),
                (Double) read(Ball.class, ball, "ySpeed")
        );
    }

    static void printObservation(int caseNumber, String observation) {
        System.out.println("TC-006." + caseNumber + " " + observation);
    }

    static GameSession session(PongTable table) {
        return (GameSession) read(PongTable.class, table, "session");
    }

    static Timer ballTimer(PongTable table) {
        return timer(table, "ballClock");
    }

    static Timer inputTimer(PongTable table) {
        return timer(table, "inputClock");
    }

    private static Timer timer(PongTable table, String name) {
        Object timers = read(PongTable.class, table, "timers");
        return (Timer) read(SwingGameTimers.class, timers, name);
    }

    static Object read(Class<?> owner, Object object, String name) {
        return read(field(owner, name), object);
    }

    private static Field field(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access " + owner.getSimpleName() + "." + name, e);
        }
    }

    private static Object read(Field field, Object object) {
        try {
            return field.get(object);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read " + field, e);
        }
    }
}
