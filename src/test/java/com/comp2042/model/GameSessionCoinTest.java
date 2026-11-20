package com.comp2042.model;

import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.GoldCoin;
import com.comp2042.model.coin.RainbowCoin;
import com.comp2042.model.coin.RedCoin;
import com.comp2042.model.coin.SilverCoin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that eating each coin inside a running {@link GameSession} has its effect on the game.
 * Normal difficulty (walls on), 20x20 board, snake head at (10,10) moving left, so the
 * first tick puts the head on (9,10), where the test places the coin.
 */
class GameSessionCoinTest {

    private static final Point FIRST_STEP = new Point(9, 10);
    private GameSession session;

    @BeforeEach
    void setUp() {
        session = new GameSession(new Game(20, 20, true, Difficulty.NORMAL), new Obstacle(20, 20, new Random(2)), new Random(2));
        session.steer(Direction.LEFT);
    }

    /** Places a red coin straight ahead and eats it. */
    private void eatRedCoinAhead() {
        Point ahead = session.getSnake().getHead();
        Direction d = session.getDirection();
        ahead.translate(d.dx(), d.dy());
        session.placeCoin(new RedCoin(ahead));
        session.tick();
    }

    @Test
    void eatingACoinGrowsTheSnakeAndScores() {
        session.placeCoin(new RedCoin(FIRST_STEP));
        session.tick();
        assertEquals(2, session.getSnake().getBody().size());
        assertEquals(5, session.getGame().getScorePoints());
    }

    @Test
    void theNextCoinAppearsOnAFreeCell() {
        session.placeCoin(new RedCoin(FIRST_STEP));
        session.tick();
        Point next = session.getCoin().getPos();
        assertNotEquals(session.getSnake().getHead(), next);
        assertFalse(session.getSnake().getBody().contains(next));
    }

    @Test
    void goldCoinScoresFifteen() {
        session.placeCoin(new GoldCoin(FIRST_STEP));
        session.tick();
        assertEquals(15, session.getGame().getScorePoints());
    }

    @Test
    void rainbowSpeedBoostLastsUntilTheNextCoin() {
        session.placeCoin(new RainbowCoin(FIRST_STEP));
        session.tick();
        assertEquals(Difficulty.NORMAL.speed() + RainbowCoin.SPEED_BONUS, session.currentSpeed());

        eatRedCoinAhead();
        assertEquals(Difficulty.NORMAL.speed(), session.currentSpeed());
    }

    @Test
    void blueCoinLetsTheSnakeThroughTheWall() {
        session.placeCoin(new BlueCoin(FIRST_STEP));
        session.tick();
        session.steer(Direction.UP);
        for (int i = 0; i < 11; i++) {
            session.tick();
        }
        assertEquals(GameState.RUNNING, session.getState());
        assertEquals(new Point(9, 19), session.getSnake().getHead());
    }

    @Test
    void blueCoinEffectEndsWithTheNextCoin() {
        session.placeCoin(new BlueCoin(FIRST_STEP));
        session.tick();
        eatRedCoinAhead(); // head now (8,10)
        session.steer(Direction.UP);
        for (int i = 0; i < 11; i++) {
            session.tick();
        }
        assertEquals(GameState.OVER, session.getState());
    }

    /** Bug B6 end to end: obstacles lower the winning target by exactly the cells they fill. */
    @Test
    void silverCoinAddsObstaclesAndLowersTheTarget() {
        session.placeCoin(new SilverCoin(FIRST_STEP));
        session.tick();
        int obstacles = session.getObstacle().getObstacles().size();
        assertTrue(obstacles >= 3, "a silver coin adds at least 3 obstacles");

        // 400 cells - 2 for the starting snake - the obstacles; one coin already eaten
        Game game = session.getGame();
        int left = 400 - 2 - obstacles - 1;
        for (int i = 0; i < left - 1; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon());
        game.incScore();
        assertTrue(game.gameWon());
    }

    @Test
    void newCoinNeverLandsOnAnObstacle() {
        session.placeCoin(new SilverCoin(FIRST_STEP));
        session.tick();
        assertFalse(session.getObstacle().getObstacles().contains(session.getCoin().getPos()));
    }
}
