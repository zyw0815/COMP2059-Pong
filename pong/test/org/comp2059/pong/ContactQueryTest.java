package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-017.1 Delegated contact queries")
class ContactQueryTest {
    private final PlayfieldBounds bounds = new PlayfieldBounds(3, 787, 3, 416);

    @ParameterizedTest
    @CsvSource({"10, -6, 1", "409, 6, -1"})
    void queriesWallPlane(double y, double dy, double normal) {
        ContactQuery query = new WallContactQuery(bounds);
        BallContact hit = query.find(new ContactQuery.Motion(100, y, 0, dy, 6, 1));
        assertNotNull(hit);
        assertAll(() -> assertEquals(1.0 / 6, hit.time, 1e-9),
                () -> assertEquals(0, hit.normalX),
                () -> assertEquals(normal, hit.normalY),
                () -> assertEquals(0, hit.depth));
    }

    @ParameterizedTest
    @CsvSource({"5, 4, 1", "415, 5, -1"})
    void queriesInitialWallOverlap(double y, double depth, double normal) {
        ContactQuery query = new WallContactQuery(bounds);
        BallContact hit = query.find(new ContactQuery.Motion(100, y, 0, 0, 6, 1));
        assertNotNull(hit);
        assertAll(() -> assertEquals(0, hit.time),
                () -> assertEquals(depth, hit.depth),
                () -> assertEquals(normal, hit.normalY));
    }

    @Test
    void rejectsWallOutsideRemainingTime() {
        ContactQuery query = new WallContactQuery(bounds);
        assertNull(query.find(new ContactQuery.Motion(100, 10, 0, -6, 6, 0.1)));
        assertNull(query.find(new ContactQuery.Motion(100, 200, 0, 0, 6, 1)));
    }

    @ParameterizedTest
    @CsvSource({"5, 22, -6, 1", "775, 768, 6, -1"})
    void queriesPaddleFrontFace(int paddleX, int x, int dx, int normal) {
        Paddle paddle = new Paddle(10, 110, paddleX, 150);
        ContactQuery query = new PaddleContactQuery(paddle, bounds);
        BallContact hit = query.find(new ContactQuery.Motion(x, 200, dx, 0, 6, 1));
        assertNotNull(hit);
        assertAll(() -> assertEquals(1.0 / 6, hit.time, 1e-9),
                () -> assertEquals(normal, hit.normalX),
                () -> assertEquals(0, hit.normalY),
                () -> assertEquals(paddleX, paddle.getX(), "queries do not move obstacles"));
    }

    @Test
    void delegatesCornerGeometryWithoutChangingIt() {
        Paddle paddle = new Paddle(10, 110, 5, 150);
        ContactQuery query = new PaddleContactQuery(paddle, bounds);
        BallContact hit = query.find(new ContactQuery.Motion(22, 144, -6, 6, 6, 1));
        BallContact expected = BallContact.sweptPaddle(22, 144, -6, 6, 6, paddle, 1);
        assertNotNull(hit);
        assertNotNull(expected);
        assertAll(() -> assertEquals(expected.time, hit.time),
                () -> assertEquals(expected.normalX, hit.normalX),
                () -> assertEquals(expected.normalY, hit.normalY),
                () -> assertEquals(expected.depth, hit.depth));
    }

    @Test
    void overlapPrecedesSweepAndEmptyPaddlesDoNotContact() {
        Paddle paddle = new Paddle(10, 110, 5, 150);
        ContactQuery query = new PaddleContactQuery(paddle, bounds);
        BallContact hit = query.find(new ContactQuery.Motion(18, 200, 6, 0, 6, 1));
        assertNotNull(hit);
        assertEquals(0, hit.time);
        assertEquals(3, hit.depth);
        ContactQuery empty = new PaddleContactQuery(new Paddle(0, 0, 0, 0), bounds);
        assertNull(empty.find(new ContactQuery.Motion(0, 0, 0, 0, 6, 1)));
    }
}
