package org.comp2059.pong.fx;

import javafx.geometry.Point2D;
import javafx.scene.transform.Affine;
import org.comp2059.pong.GameSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("TC-019.15 Preview actors stay aligned after resizing")
class PongArtworkTest {
    @ParameterizedTest
    @CsvSource({"615.6, 326.8", "615.6, 263.1", "543.2, 263.1", "500, 280", "326, 158", "760, 360"})
    void mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas(double width, double height) {
        GameSession game = new GameSession();
        game.reset(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
        GameSession.Snapshot state = game.snapshot();
        Affine mapping = PongArtwork.previewTransform(width, height);
        Point2D left = mapping.transform(state.getLeftPaddle().getX(), 0);
        Point2D right = mapping.transform(state.getRightPaddle().getX() + state.getRightPaddle().getWidth(), 0);
        Point2D centre = mapping.transform(PongView.FIELD_WIDTH / 2.0, PongView.FIELD_HEIGHT / 2.0);
        Point2D topLeft = mapping.transform(0, 0);
        Point2D bottomRight = mapping.transform(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
        assertAll(() -> assertEquals(left.getX(), width - right.getX(), 1e-9, "equal paddle edge gaps"),
                () -> assertEquals(width / 2, centre.getX(), 1e-9, "horizontal centre line"),
                () -> assertEquals(height / 2, centre.getY(), 1e-9, "vertical centre"),
                () -> assertEquals(width - topLeft.getX(), bottomRight.getX(), 1e-9, "horizontal bounds"),
                () -> assertEquals(height - topLeft.getY(), bottomRight.getY(), 1e-9, "vertical bounds"));
    }
}
