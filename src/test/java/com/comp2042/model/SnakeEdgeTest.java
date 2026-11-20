package com.comp2042.model;

import com.comp2042.model.coin.RedCoin;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boundary tests for all four board edges on a 20x20 board, from the head's start at (10,10).
 * The last cell inside the board is the boundary value; one more move is the first value outside.
 */
class SnakeEdgeTest {

    private static final RedCoin FAR_AWAY = new RedCoin(new Point(-5, -5));

    private static void step(Snake snake, Direction dir, int times) {
        for (int i = 0; i < times; i++) {
            snake.move(dir);
            snake.ateCoin(FAR_AWAY);
        }
    }

    private static Snake moved(boolean wraps, Direction dir, int steps) {
        Snake snake = new Snake(20, 20, wraps, new Obstacle(20, 20));
        step(snake, dir, steps);
        return snake;
    }

    @ParameterizedTest(name = "{0}: alive at ({2},{3}) after {1} moves, dead after one more")
    @CsvSource({"UP, 10, 10, 0", "DOWN, 9, 10, 19", "LEFT, 10, 0, 10"})
    void wallsKillOnlyOneStepPastTheLastCell(Direction dir, int steps, int x, int y) {
        Snake snake = moved(false, dir, steps);
        assertFalse(snake.isDead());
        assertEquals(new Point(x, y), snake.getHead());

        snake.move(dir);
        assertTrue(snake.isDead());
    }

    @ParameterizedTest(name = "{0}: wraps to ({2},{3}) after {1} moves")
    @CsvSource({"UP, 11, 10, 19", "DOWN, 10, 10, 0", "LEFT, 11, 19, 10"})
    void withoutWallsEveryEdgeWraps(Direction dir, int steps, int x, int y) {
        Snake snake = moved(true, dir, steps);
        assertFalse(snake.isDead());
        assertEquals(new Point(x, y), snake.getHead());
    }

    /** The right edge needs a turn first, because moving right at the start reverses into the body. */
    @ParameterizedTest(name = "walls off = {0}")
    @ValueSource(booleans = {false, true})
    void rightEdge(boolean wraps) {
        Snake snake = moved(wraps, Direction.UP, 1);
        step(snake, Direction.RIGHT, 9);
        assertEquals(new Point(19, 9), snake.getHead());

        step(snake, Direction.RIGHT, 1);
        assertEquals(!wraps, snake.isDead());
        if (wraps) {
            assertEquals(new Point(0, 9), snake.getHead());
        }
    }
}
