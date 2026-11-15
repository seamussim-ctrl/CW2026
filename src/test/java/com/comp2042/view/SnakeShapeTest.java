package com.comp2042.view;

import com.comp2042.model.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SnakeShape} on a 20x20 board. The expected turn angles are the ones the
 * original {@code turnArray} code produced, so the snake looks the same as before.
 */
class SnakeShapeTest {

    private static final int W = 20;
    private static final int H = 20;

    private static Point p(int x, int y) {
        return new Point(x, y);
    }

    @Test
    void stepBetweenNeighbours() {
        assertEquals(Direction.LEFT, SnakeShape.step(p(5, 5), p(4, 5), W, H));
        assertEquals(Direction.UP, SnakeShape.step(p(5, 5), p(5, 4), W, H));
    }

    @Test
    void stepAcrossTheBoardEdgeCountsAsOneCell() {
        // wrapping off the left edge lands in column 19
        assertEquals(Direction.LEFT, SnakeShape.step(p(0, 5), p(19, 5), W, H));
        assertEquals(Direction.DOWN, SnakeShape.step(p(5, 19), p(5, 0), W, H));
    }

    @Test
    void stepBetweenCellsThatAreNotNeighboursIsNull() {
        assertNull(SnakeShape.step(p(5, 5), p(7, 5), W, H));
        assertNull(SnakeShape.step(p(5, 5), p(5, 5), W, H));
    }

    @ParameterizedTest(name = "part in front at ({0},{1}) -> {2} degrees")
    @CsvSource({"10, 9, 0", "11, 10, 90", "10, 11, 180", "9, 10, 270"})
    void tailPointsAtThePartInFrontOfIt(int x, int y, int degrees) {
        assertEquals(degrees, SnakeShape.tailAngle(p(10, 10), p(x, y), W, H));
    }

    @Test
    void straightPartsAreNotTurns() {
        assertFalse(SnakeShape.isTurn(p(11, 10), p(10, 10), p(9, 10), W, H));
        assertFalse(SnakeShape.isTurn(p(10, 11), p(10, 10), p(10, 9), W, H));
    }

    @Test
    void aPartThatWrapsAcrossTheEdgeInAStraightLineIsNotATurn() {
        assertFalse(SnakeShape.isTurn(p(1, 5), p(0, 5), p(19, 5), W, H));
    }

    @Test
    void cornersAreTurns() {
        assertTrue(SnakeShape.isTurn(p(11, 10), p(10, 10), p(10, 9), W, H));
    }

    @Test
    void straightPartsAreRotatedByTheirAxis() {
        assertEquals(270, SnakeShape.bodyAngle(p(11, 10), p(10, 10), W, H));
        assertEquals(0, SnakeShape.bodyAngle(p(10, 11), p(10, 10), W, H));
    }

    /**
     * The snake goes {@code first}, then {@code then}, bending at (10,10).
     * Same angles as the original code: LEFT-UP / DOWN-RIGHT 180, LEFT-DOWN / UP-RIGHT 270,
     * RIGHT-UP / DOWN-LEFT 90, UP-LEFT / RIGHT-DOWN 0.
     */
    @ParameterizedTest(name = "{0} then {1} -> {2} degrees")
    @CsvSource({
            "LEFT, UP, 180", "DOWN, RIGHT, 180",
            "LEFT, DOWN, 270", "UP, RIGHT, 270",
            "RIGHT, UP, 90", "DOWN, LEFT, 90",
            "UP, LEFT, 0", "RIGHT, DOWN, 0",
    })
    void turnSpriteMatchesTheOriginalGame(Direction first, Direction then, int degrees) {
        Point bend = p(10, 10);
        Point towardTail = p(bend.x - first.dx(), bend.y - first.dy());
        Point towardHead = p(bend.x + then.dx(), bend.y + then.dy());
        assertEquals(degrees, SnakeShape.turnAngle(towardTail, bend, towardHead, W, H));
    }
}
