package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link GameSession}: the game loop and its {@link GameState}s, without JavaFX.
 * On a 20x20 board the snake starts with its head at (10,10), moving left.
 */
class GameSessionTest {

    private static GameSession session(int w, int h) {
        return new GameSession(new Game(w, h, false, Difficulty.NORMAL), new Obstacle(w, h, new Random(1)), new Random(1));
    }

    @Test
    void newSessionWaitsForTheFirstArrowKey() {
        GameSession s = session(20, 20);
        assertEquals(GameState.READY, s.getState());
        s.tick();
        assertEquals(new Point(10, 10), s.getSnake().getHead());
    }

    /** Bug B8: a new game must start moving left, whatever the last game did. */
    @Test
    void newSessionStartsMovingLeft() {
        GameSession last = session(20, 20);
        last.steer(Direction.UP);
        assertEquals(Direction.LEFT, session(20, 20).getDirection());
    }

    @Test
    void anArrowKeyStartsTheGame() {
        GameSession s = session(20, 20);
        s.steer(Direction.LEFT);
        assertEquals(GameState.RUNNING, s.getState());
        s.tick();
        assertEquals(new Point(9, 10), s.getSnake().getHead());
    }

    @Test
    void reversingIsRefusedButStillStartsTheGame() {
        GameSession s = session(20, 20);
        s.steer(Direction.RIGHT);
        assertEquals(GameState.RUNNING, s.getState());
        assertEquals(Direction.LEFT, s.getDirection());
    }

    @Test
    void onlyOneTurnCountsPerTick() {
        // UP then RIGHT before the snake moves would reverse it from LEFT within one step
        GameSession s = session(20, 20);
        s.steer(Direction.UP);
        s.steer(Direction.RIGHT);
        assertEquals(Direction.UP, s.getDirection());

        s.tick();
        s.steer(Direction.RIGHT);
        assertEquals(Direction.RIGHT, s.getDirection());
    }

    @Test
    void pauseStopsTheSnakeUntilTheNextArrowKey() {
        GameSession s = session(20, 20);
        s.steer(Direction.LEFT);
        s.togglePause();
        assertEquals(GameState.PAUSED, s.getState());
        s.tick();
        assertEquals(new Point(10, 10), s.getSnake().getHead());

        s.steer(Direction.LEFT);
        assertEquals(GameState.RUNNING, s.getState());
    }

    @Test
    void pauseBeforeTheGameStartsDoesNothing() {
        GameSession s = session(20, 20);
        s.togglePause();
        assertEquals(GameState.READY, s.getState());
    }

    @Test
    void hittingTheWallEndsTheGameAndKeysNoLongerRestartIt() {
        GameSession s = session(20, 20);
        s.steer(Direction.UP);
        for (int i = 0; i < 11; i++) {
            s.tick();
        }
        assertEquals(GameState.OVER, s.getState());

        s.steer(Direction.LEFT);
        assertEquals(GameState.OVER, s.getState());
    }

    @Test
    void resetStartsAFreshRound() {
        GameSession s = session(20, 20);
        s.steer(Direction.UP);
        for (int i = 0; i < 11; i++) {
            s.tick();
        }
        s.reset();
        assertEquals(GameState.READY, s.getState());
        assertEquals(Direction.LEFT, s.getDirection());
        assertEquals(new Point(10, 10), s.getSnake().getHead());
        assertEquals(0, s.getGame().getScorePoints());
    }

    @Test
    void eatingTheLastFreeCellWinsTheGame() {
        // 3x1 board: head (1,0), body (2,0), so the coin can only be at (0,0)
        GameSession s = session(3, 1);
        assertEquals(new Point(0, 0), s.getCoin().getPos());
        s.steer(Direction.LEFT);
        s.tick();
        assertEquals(GameState.WON, s.getState());
    }

    @Test
    void speedIsTheDifficultysSpeedBeforeAnyCoin() {
        assertEquals(Difficulty.NORMAL.speed(), session(20, 20).currentSpeed());
    }
}
