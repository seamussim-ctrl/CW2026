package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.GoldCoin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Tests that a {@link GameSession} tells its {@link GameListener}s what happens, and only once. */
class GameListenerTest {

    private GameSession session;
    private final List<Coin> eaten = new ArrayList<>();
    private final List<GameState> states = new ArrayList<>();

    @BeforeEach
    void setUp() {
        session = new GameSession(new Game(20, 20, false, Difficulty.NORMAL), new Obstacle(20, 20, new Random(5)), new Random(5));
        session.addListener(new GameListener() {
            @Override
            public void coinEaten(Coin coin) {
                eaten.add(coin);
            }

            @Override
            public void stateChanged(GameState state) {
                states.add(state);
            }
        });
    }

    @Test
    void eatingACoinIsReportedWithThatCoin() {
        Coin gold = new GoldCoin(new Point(9, 10));
        session.placeCoin(gold);
        session.steer(Direction.LEFT);
        session.tick();
        assertEquals(1, eaten.size());
        assertSame(gold, eaten.get(0));
    }

    @Test
    void movingWithoutEatingReportsNoCoin() {
        session.placeCoin(new GoldCoin(new Point(0, 0)));
        session.steer(Direction.UP);
        session.tick();
        assertEquals(0, eaten.size());
    }

    @Test
    void stateChangesAreReportedOnceEach() {
        session.steer(Direction.UP);
        session.steer(Direction.UP); // still RUNNING: no second report
        session.togglePause();
        session.togglePause();
        assertEquals(List.of(GameState.RUNNING, GameState.PAUSED, GameState.RUNNING), states);
    }

    @Test
    void dyingIsReported() {
        session.steer(Direction.UP);
        for (int i = 0; i < 11; i++) {
            session.tick();
        }
        assertEquals(GameState.OVER, states.get(states.size() - 1));
    }
}
