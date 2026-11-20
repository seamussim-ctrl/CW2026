package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.RedCoin;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Obstacle#newObstacles(Snake, Coin, int)}.
 * Bug B5: x positions came from nextInt(x) + 1, so column 0 was never used, column x
 * was off the board, and the same cell could be picked twice.
 */
class ObstacleTest {

    @Test
    void obstaclesAreAlwaysInsideTheBoard() {
        for (long seed = 0; seed < 20; seed++) {
            Obstacle obstacle = new Obstacle(6, 4, new Random(seed));
            Snake snake = new Snake(6, 4, false, obstacle);
            Coin coin = new RedCoin(new Point(0, 0));
            obstacle.newObstacles(snake, coin, 15);

            for (Point p : obstacle.getObstacles()) {
                assertTrue(p.x >= 0 && p.x < 6, "x out of board: " + p);
                assertTrue(p.y >= 0 && p.y < 4, "y out of board: " + p);
            }
        }
    }

    @Test
    void columnZeroCanGetAnObstacle() {
        boolean seenColumnZero = false;
        for (long seed = 0; seed < 20 && !seenColumnZero; seed++) {
            Obstacle obstacle = new Obstacle(6, 4, new Random(seed));
            Snake snake = new Snake(6, 4, false, obstacle);
            Coin coin = new RedCoin(new Point(0, 0));
            obstacle.newObstacles(snake, coin, 15);
            seenColumnZero = obstacle.getObstacles().stream().anyMatch(p -> p.x == 0);
        }
        assertTrue(seenColumnZero);
    }

    @Test
    void noCellGetsTwoObstacles() {
        for (long seed = 0; seed < 20; seed++) {
            Obstacle obstacle = new Obstacle(6, 4, new Random(seed));
            Snake snake = new Snake(6, 4, false, obstacle);
            Coin coin = new RedCoin(new Point(0, 0));
            obstacle.newObstacles(snake, coin, 15);

            List<Point> placed = obstacle.getObstacles();
            assertEquals(placed.size(), new HashSet<>(placed).size(), "duplicate obstacle, seed " + seed);
        }
    }

    @Test
    void obstaclesNeverCoverTheSnakeOrTheCoin() {
        Obstacle obstacle = new Obstacle(6, 4, new Random(1));
        Snake snake = new Snake(6, 4, false, obstacle);
        Coin coin = new RedCoin(new Point(0, 0));
        obstacle.newObstacles(snake, coin, 15);

        assertFalse(obstacle.getObstacles().contains(snake.getHead()));
        assertFalse(obstacle.getObstacles().contains(coin.getPos()));
        for (Point part : snake.getBody()) {
            assertFalse(obstacle.getObstacles().contains(part));
        }
    }

    @Test
    void askingForMoreObstaclesThanFreeCellsFillsTheBoardAndStops() {
        // 3x3 board = 9 cells; the snake takes 2 and the coin 1, so only 6 are free.
        Obstacle obstacle = new Obstacle(3, 3, new Random(7));
        Snake snake = new Snake(3, 3, false, obstacle);
        Coin coin = new RedCoin(new Point(0, 0));
        obstacle.newObstacles(snake, coin, 20);
        assertEquals(6, obstacle.getObstacles().size());
    }

    @Test
    void noMoreBatchesOnceTheBoardHasOver50Obstacles() {
        Obstacle obstacle = new Obstacle(20, 20, new Random(4));
        Snake snake = new Snake(20, 20, false, obstacle);
        for (int i = 1; i <= 51; i++) {
            obstacle.getObstacles().add(new Point(i % 20, i / 20));
        }
        obstacle.newObstacles(snake, new RedCoin(new Point(0, 0)), 10);
        assertEquals(51, obstacle.getObstacles().size());
    }

    @Test
    void resetRemovesEveryObstacle() {
        Obstacle obstacle = new Obstacle(6, 4, new Random(1));
        Snake snake = new Snake(6, 4, false, obstacle);
        obstacle.newObstacles(snake, new RedCoin(new Point(0, 0)), 5);
        obstacle.reset();
        assertTrue(obstacle.getObstacles().isEmpty());
    }
}
