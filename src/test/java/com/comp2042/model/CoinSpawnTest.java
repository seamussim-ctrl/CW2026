package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for the power-up coin choice in {@link GameSession#chooseCoinType(int, boolean)}.
 * Bug B1: roll 1 was tested twice, so the rainbow coin could never spawn.
 */
class CoinSpawnTest {

    @Test
    void eachPowerUpRollGivesItsOwnCoin() {
        assertEquals(GameSession.CoinType.GOLD, GameSession.chooseCoinType(1, false));
        assertEquals(GameSession.CoinType.RAINBOW, GameSession.chooseCoinType(2, false));
        assertEquals(GameSession.CoinType.BLUE, GameSession.chooseCoinType(3, false));
        assertEquals(GameSession.CoinType.SILVER, GameSession.chooseCoinType(4, false));
    }

    @Test
    void silverCoinOnlySpawnsWhenNoObstaclesAreOnTheBoard() {
        assertEquals(GameSession.CoinType.RED, GameSession.chooseCoinType(4, true));
    }

    @Test
    void otherRollsGiveTheNormalRedCoin() {
        // boundaries of the roll range 0..11, plus a value in the middle
        assertEquals(GameSession.CoinType.RED, GameSession.chooseCoinType(0, false));
        assertEquals(GameSession.CoinType.RED, GameSession.chooseCoinType(5, false));
        assertEquals(GameSession.CoinType.RED, GameSession.chooseCoinType(11, false));
    }

    @Test
    void everyCoinTypeCanSpawn() {
        Set<GameSession.CoinType> seen = EnumSet.noneOf(GameSession.CoinType.class);
        for (int roll = 0; roll < GameSession.COIN_ROLLS; roll++) {
            seen.add(GameSession.chooseCoinType(roll, false));
        }
        assertEquals(EnumSet.allOf(GameSession.CoinType.class), seen);
    }
}
