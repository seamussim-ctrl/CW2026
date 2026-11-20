package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Snake} movement and collisions on a 20x20 board.
 * The snake starts with its head at (10,10) and one body part at (11,10).
 */
class SnakeTest {

    private Obstacle obstacle;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(20, 20);
    }

    /** A coin that sits at a fixed cell, so a test can decide when the snake eats. */
    private Coin coinAt(Snake snake, Point cell) {
        return new Coin(20, 20, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(cell);
            }
        };
    }

    /** Moves one cell like a game tick does. With {@code grow} the snake eats a coin there. */
    private void step(Snake snake, Direction dir, boolean grow) {
        snake.move(dir);
        Point eaten = grow ? snake.getHead() : new Point(-5, -5);
        snake.ateCoin(coinAt(snake, eaten));
    }

    private Snake snakeOfLength(int length) {
        Snake snake = new Snake(20, 20, false, obstacle);
        for (int i = 2; i < length; i++) {
            step(snake, Direction.LEFT, true);
        }
        return snake;
    }

    @Test
    void movingLeftShiftsTheWholeSnake() {
        Snake snake = snakeOfLength(2);
        step(snake, Direction.LEFT, false);
        assertEquals(new Point(9, 10), snake.getHead());
        assertEquals(1, snake.getBody().size());
        assertEquals(new Point(10, 10), snake.getBody().get(0));
        assertFalse(snake.getDead());
    }

    @Test
    void eatingACoinGrowsTheSnake() {
        Snake snake = snakeOfLength(2);
        step(snake, Direction.LEFT, true);
        assertEquals(2, snake.getBody().size());
    }

    @Test
    void shortSnakeDiesWhenItRunsIntoItsOwnBody() {
        // length 3: head (9,10), body (11,10) (10,10). Turning back puts the head on (10,10).
        Snake snake = snakeOfLength(3);
        step(snake, Direction.RIGHT, false);
        assertTrue(snake.getDead());
    }

    @Test
    void longSnakeDiesWhenItRunsIntoItsOwnBody() {
        // length 5 doing a tight loop: left, up, right, then down into its own body.
        Snake snake = snakeOfLength(5);
        step(snake, Direction.UP, false);
        step(snake, Direction.RIGHT, false);
        step(snake, Direction.DOWN, false);
        assertTrue(snake.getDead());
    }

    @Test
    void snakeMayMoveIntoTheCellItsTailIsLeaving() {
        // length 4 going round a 2x2 square: the head enters the cell the tail leaves this tick.
        Snake snake = snakeOfLength(4);
        step(snake, Direction.UP, false);
        step(snake, Direction.RIGHT, false);
        step(snake, Direction.DOWN, false);
        assertFalse(snake.getDead());
    }

    @Test
    void snakeDiesAtTheWallWhenWallsAreOn() {
        Snake snake = snakeOfLength(2);
        for (int i = 0; i < 10; i++) {
            step(snake, Direction.LEFT, false);
        }
        assertFalse(snake.getDead());
        assertEquals(new Point(0, 10), snake.getHead());

        step(snake, Direction.LEFT, false);
        assertTrue(snake.getDead());
    }

    @Test
    void snakeThatHitsTheWallStaysWhereItWas() {
        Snake snake = snakeOfLength(3);
        for (int i = 0; i < 9; i++) {
            step(snake, Direction.LEFT, false);
        }
        assertEquals(new Point(0, 10), snake.getHead());
        snake.move(Direction.LEFT);
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 10), snake.getHead());
        assertEquals(2, snake.getBody().size());
    }

    @Test
    void snakeWrapsToTheOtherSideWithoutWalls() {
        Snake snake = new Snake(20, 20, true, obstacle);
        for (int i = 0; i < 11; i++) {
            step(snake, Direction.LEFT, false);
        }
        assertFalse(snake.getDead());
        assertEquals(new Point(19, 10), snake.getHead());
    }

    @Test
    void snakeDiesWhenItWrapsOntoAnObstacle() {
        // Easy mode (no walls): from (0,10) moving left wraps to (19,10), where an obstacle is.
        Snake snake = new Snake(20, 20, true, obstacle);
        for (int i = 0; i < 10; i++) {
            step(snake, Direction.LEFT, false);
        }
        obstacle.getObstacles().add(new Point(19, 10));
        step(snake, Direction.LEFT, false);
        assertTrue(snake.getDead());
    }

    @Test
    void blueCoinSnakeDiesWhenItWrapsOntoAnObstacle() {
        // Walls on, but a blue coin lets the snake pass through them.
        Snake snake = snakeOfLength(2);
        snake.ignoreBorders(true);
        for (int i = 0; i < 10; i++) {
            step(snake, Direction.UP, false);
        }
        assertEquals(new Point(10, 0), snake.getHead());
        obstacle.getObstacles().add(new Point(10, 19));
        step(snake, Direction.UP, false);
        assertTrue(snake.getDead());
    }

    @Test
    void snakeDiesWhenItHitsAnObstacle() {
        Snake snake = snakeOfLength(2);
        obstacle.getObstacles().add(new Point(9, 10));
        step(snake, Direction.LEFT, false);
        assertTrue(snake.getDead());
    }
}
