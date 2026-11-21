package com.comp2042.model;

import com.comp2042.model.coin.RedCoin;
import com.comp2042.model.coin.SilverCoin;
import com.comp2042.model.level.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for playing levels in a {@link GameSession}. Two small test levels on a 20x20 board:
 * "First" (target 2, a wall at (0,0)) and "Second" (target 1, a wall at (5,5)).
 * The snake starts at (10,10) moving left, so a coin at (9,10) is eaten on the first tick.
 */
class GameSessionLevelTest {

    private static final Level FIRST = new Level("First", 2, Set.of(new Point(0, 0)));
    private static final Level SECOND = new Level("Second", 1, Set.of(new Point(5, 5)));

    private Game game;
    private GameSession session;

    @BeforeEach
    void setUp() {
        game = new Game(20, 20, true, Difficulty.NORMAL);
        session = new GameSession(game, new Obstacle(20, 20, new Random(3)), new Random(3), List.of(FIRST, SECOND));
    }

    /** Places a red coin one step ahead of the head and plays the tick that eats it. */
    private void eatOneCoin() {
        session.steer(session.getDirection());
        Point ahead = session.getSnake().getHead();
        ahead.translate(session.getDirection().dx(), session.getDirection().dy());
        session.placeCoin(new RedCoin(ahead));
        session.tick();
    }

    @Test
    void gameStartsOnTheFirstLevelWithItsWalls() {
        assertEquals("First", session.getLevel().name());
        assertEquals(1, session.getLevelNumber());
        assertTrue(session.getObstacle().isWall(new Point(0, 0)));
    }

    @Test
    void belowTheTargetTheLevelCarriesOn() {
        eatOneCoin();
        assertEquals(1, session.getLevelNumber());
        assertEquals(1, session.getCoinsThisLevel());
        assertEquals(GameState.RUNNING, session.getState());
    }

    @Test
    void reachingTheTargetStartsTheNextLevel() {
        eatOneCoin();
        eatOneCoin();
        assertEquals("Second", session.getLevel().name());
        assertEquals(GameState.READY, session.getState());
        assertEquals(0, session.getCoinsThisLevel());
        // new walls, old walls gone, snake back at the start, score kept
        assertTrue(session.getObstacle().isWall(new Point(5, 5)));
        assertFalse(session.getObstacle().getObstacles().contains(new Point(0, 0)));
        assertEquals(new Point(10, 10), session.getSnake().getHead());
        assertEquals(10, game.getScorePoints());
    }

    @Test
    void finishingTheLastLevelWinsTheGame() {
        eatOneCoin();
        eatOneCoin();
        eatOneCoin();
        assertEquals(GameState.WON, session.getState());
    }

    @Test
    void resetGoesBackToTheFirstLevelWithNoScore() {
        eatOneCoin();
        eatOneCoin();
        session.reset();
        assertEquals("First", session.getLevel().name());
        assertEquals(0, game.getScorePoints());
    }

    @Test
    void wallsKillTheSnake() {
        // the wall at (0,0) is reached by going up 10 then left 10
        session.steer(Direction.UP);
        for (int i = 0; i < 10; i++) {
            session.tick();
        }
        session.steer(Direction.LEFT);
        for (int i = 0; i < 10; i++) {
            session.tick();
        }
        assertEquals(GameState.OVER, session.getState());
    }

    @Test
    void silverCoinCanSpawnOnALevelWithWallsAndOnlyNewObstaclesLowerTheTarget() {
        assertFalse(session.getObstacle().hasPlacedObstacles());
        session.steer(Direction.LEFT);
        session.placeCoin(new SilverCoin(new Point(9, 10)));
        session.tick();
        assertTrue(session.getObstacle().hasPlacedObstacles());
        int added = session.getObstacle().getObstacles().size() - 1; // minus the one wall

        // 400 cells - 2 snake - 1 wall - added obstacles, and one coin already eaten
        int left = 400 - 2 - 1 - added - 1;
        for (int i = 0; i < left - 1; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon());
        game.incScore();
        assertTrue(game.gameWon());
    }

    @Test
    void classicNeverMovesToAnotherLevel() {
        GameSession classic = new GameSession(game, new Obstacle(20, 20, new Random(3)), new Random(3));
        session = classic;
        for (int i = 0; i < 5; i++) {
            eatOneCoin();
        }
        assertEquals(Level.CLASSIC, classic.getLevel());
        assertEquals(GameState.RUNNING, classic.getState());
    }

    @Test
    void aGameNeedsALevel() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameSession(game, new Obstacle(20, 20), new Random(), List.of()));
    }
}
