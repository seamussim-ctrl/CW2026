package com.comp2042.model.coin;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link CoinFactory}.
 * Bug B1 (the rainbow coin could never spawn) is covered by {@link #rollsGiveEachCoinItsWeight()}:
 * every kind must come up exactly as often as its weight says.
 */
class CoinFactoryTest {

    private static final Point CELL = new Point(3, 4);

    /** Counts which coin class each roll 0..TOTAL_WEIGHT-1 gives. */
    private static Map<Class<?>, Integer> countAllRolls(boolean obstaclesOnBoard) {
        Map<Class<?>, Integer> counts = new HashMap<>();
        for (int roll = 0; roll < CoinFactory.TOTAL_WEIGHT; roll++) {
            counts.merge(CoinFactory.choose(roll, obstaclesOnBoard, CELL).getClass(), 1, Integer::sum);
        }
        return counts;
    }

    @Test
    void rollsGiveEachCoinItsWeight() {
        Map<Class<?>, Integer> counts = countAllRolls(false);
        assertEquals(12, CoinFactory.TOTAL_WEIGHT);
        assertEquals(8, counts.get(RedCoin.class));
        assertEquals(1, counts.get(GoldCoin.class));
        assertEquals(1, counts.get(RainbowCoin.class));
        assertEquals(1, counts.get(BlueCoin.class));
        assertEquals(1, counts.get(SilverCoin.class));
    }

    @Test
    void silverCoinDoesNotSpawnWhileObstaclesAreOnTheBoard() {
        Map<Class<?>, Integer> counts = countAllRolls(true);
        assertFalse(counts.containsKey(SilverCoin.class));
        assertEquals(9, counts.get(RedCoin.class));
    }

    @Test
    void rollsOutsideTheTableAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> CoinFactory.choose(-1, false, CELL));
        assertThrows(IllegalArgumentException.class, () -> CoinFactory.choose(CoinFactory.TOTAL_WEIGHT, false, CELL));
    }

    @Test
    void chosenCoinSitsOnTheGivenCell() {
        assertEquals(CELL, CoinFactory.choose(0, false, CELL).getPos());
    }

    @Test
    void withoutPowerUpsEveryCoinIsRed() {
        CoinFactory factory = new CoinFactory(false, new Random(3));
        for (int i = 0; i < 50; i++) {
            assertInstanceOf(RedCoin.class, factory.next(5, 5, List.of(), false));
        }
    }

    @Test
    void coinNeverLandsOnAnOccupiedCell() {
        // 3x3 board with everything but (2,2) occupied: the coin can only go there
        List<Point> occupied = new ArrayList<>();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if (x != 2 || y != 2) {
                    occupied.add(new Point(x, y));
                }
            }
        }
        for (long seed = 0; seed < 10; seed++) {
            assertEquals(new Point(2, 2), new CoinFactory(true, new Random(seed)).next(3, 3, occupied, false).getPos());
        }
    }

    @Test
    void fullBoardGivesNoCoinInsteadOfLoopingForever() {
        List<Point> occupied = List.of(new Point(0, 0), new Point(1, 0));
        CoinFactory factory = new CoinFactory(true, new Random(1));
        assertNull(factory.next(2, 1, occupied, false));
        assertNull(factory.red(2, 1, occupied));
    }
}
