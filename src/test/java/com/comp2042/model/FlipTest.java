package com.comp2042.model;

import com.comp2042.model.coin.RedCoin;
import com.comp2042.model.level.Level;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests for Flip mode: {@link Snake#reverse()} and a {@link GameSession} that flips the snake
 * on every coin. 20x20 board; the snake starts with its head at (10,10) and tail at (11,10).
 */
class FlipTest {

    private static final RedCoin NOWHERE = new RedCoin(new Point(-5, -5));

    private static void step(Snake snake, Direction dir, boolean grow) {
        snake.move(dir);
        snake.ateCoin(grow ? new RedCoin(snake.getHead()) : NOWHERE);
    }

    @Test
    void twoCellSnakeSwapsHeadAndTail() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        snake.reverse();
        assertEquals(new Point(11, 10), snake.getHead());
        assertEquals(List.of(new Point(10, 10)), snake.getBody());
        assertEquals(Direction.RIGHT, snake.getHeading());
    }

    @Test
    void longerSnakeIsReadBackwardsAndHeadsAwayFromItsOldTail() {
        // grow to: tail (11,10), (10,10), (9,10), head (9,9) after turning up
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        step(snake, Direction.LEFT, true);
        step(snake, Direction.UP, true);
        assertEquals(new Point(9, 9), snake.getHead());

        snake.reverse();
        assertEquals(new Point(11, 10), snake.getHead());
        assertEquals(List.of(new Point(9, 9), new Point(9, 10), new Point(10, 10)), snake.getBody());
        assertEquals(Direction.RIGHT, snake.getHeading());
    }

    @Test
    void reversingTwiceGivesTheSameSnake() {
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));
        step(snake, Direction.LEFT, true);
        step(snake, Direction.DOWN, true);
        Point head = snake.getHead();
        List<Point> body = snake.getBody();

        snake.reverse();
        snake.reverse();
        assertEquals(head, snake.getHead());
        assertEquals(body, snake.getBody());
    }

    @Test
    void headingIsRightAcrossTheEdgeWhenTheSnakeWraps() {
        // Easy: the snake wraps from (0,10) to (19,10); its tail is then at (0,10)
        Snake snake = new Snake(20, 20, true, new Obstacle(20, 20));
        for (int i = 0; i < 11; i++) {
            step(snake, Direction.LEFT, false);
        }
        assertEquals(new Point(19, 10), snake.getHead());
        assertEquals(List.of(new Point(0, 10)), snake.getBody());

        snake.reverse();
        assertEquals(new Point(0, 10), snake.getHead());
        assertEquals(Direction.RIGHT, snake.getHeading()); // away from (19,10), across the edge
    }

    @Test
    void inFlipModeEatingACoinTurnsTheSnakeAround() {
        Game game = new Game(20, 20, false, Difficulty.NORMAL);
        GameSession session = new GameSession(game, new Obstacle(20, 20, new Random(1)), new Random(1),
                List.of(Level.CLASSIC), true);
        session.steer(Direction.LEFT);
        session.placeCoin(new RedCoin(new Point(9, 10)));
        session.tick();

        // the snake was tail (11,10), (10,10), head (9,10): now the head is at (11,10) going right
        assertEquals(new Point(11, 10), session.getSnake().getHead());
        assertEquals(Direction.RIGHT, session.getDirection());
        assertEquals(5, game.getScorePoints());

        session.tick();
        assertEquals(new Point(12, 10), session.getSnake().getHead());
        assertFalse(session.getSnake().isDead());
    }

    @Test
    void afterAFlipTheNewOppositeDirectionIsRefused() {
        GameSession session = new GameSession(new Game(20, 20, false, Difficulty.NORMAL),
                new Obstacle(20, 20, new Random(1)), new Random(1), List.of(Level.CLASSIC), true);
        session.steer(Direction.LEFT);
        session.placeCoin(new RedCoin(new Point(9, 10)));
        session.tick();
        session.steer(Direction.LEFT); // back into its own body
        assertEquals(Direction.RIGHT, session.getDirection());
    }

    @Test
    void withoutFlipModeTheSnakeKeepsGoing() {
        GameSession session = new GameSession(new Game(20, 20, false, Difficulty.NORMAL),
                new Obstacle(20, 20, new Random(1)), new Random(1));
        session.steer(Direction.LEFT);
        session.placeCoin(new RedCoin(new Point(9, 10)));
        session.tick();
        assertEquals(new Point(9, 10), session.getSnake().getHead());
        assertEquals(Direction.LEFT, session.getDirection());
    }
}
