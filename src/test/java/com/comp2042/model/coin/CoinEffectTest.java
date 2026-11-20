package com.comp2042.model.coin;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests that each coin applies exactly its own effects, using a fake that records the calls. */
class CoinEffectTest {

    /** Records every effect call as text, e.g. "points 5", "speed 5.0". */
    private static final class Recorder implements CoinEffects {
        final List<String> calls = new ArrayList<>();

        public void addPoints(int points) {
            calls.add("points " + points);
        }

        public void boostSpeed(double bonus) {
            calls.add("speed " + bonus);
        }

        public void letSnakeWrap() {
            calls.add("wrap");
        }

        public void addObstacles() {
            calls.add("obstacles");
        }
    }

    private static List<String> effectsOf(Coin coin) {
        Recorder r = new Recorder();
        coin.applyEffect(r);
        return r.calls;
    }

    private static final Point CELL = new Point(0, 0);

    @Test
    void redCoinOnlyScores() {
        assertEquals(List.of("points 5"), effectsOf(new RedCoin(CELL)));
    }

    @Test
    void goldCoinScoresFifteen() {
        assertEquals(List.of("points 15"), effectsOf(new GoldCoin(CELL)));
    }

    @Test
    void rainbowCoinSpeedsTheSnakeUp() {
        assertEquals(List.of("points 5", "speed 5.0"), effectsOf(new RainbowCoin(CELL)));
    }

    @Test
    void blueCoinLetsTheSnakeWrap() {
        assertEquals(List.of("points 5", "wrap"), effectsOf(new BlueCoin(CELL)));
    }

    @Test
    void silverCoinAddsObstacles() {
        assertEquals(List.of("points 5", "obstacles"), effectsOf(new SilverCoin(CELL)));
    }
}
