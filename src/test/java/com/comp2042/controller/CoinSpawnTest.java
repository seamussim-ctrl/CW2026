package com.comp2042.controller;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for the power-up coin choice in {@link GameController#chooseCoinType(int, boolean)}.
 * Bug B1: roll 1 was tested twice, so the rainbow coin could never spawn.
 */
class CoinSpawnTest {

    @Test
    void eachPowerUpRollGivesItsOwnCoin() {
        assertEquals(GameController.CoinType.GOLD, GameController.chooseCoinType(1, false));
        assertEquals(GameController.CoinType.RAINBOW, GameController.chooseCoinType(2, false));
        assertEquals(GameController.CoinType.BLUE, GameController.chooseCoinType(3, false));
        assertEquals(GameController.CoinType.SILVER, GameController.chooseCoinType(4, false));
    }

    @Test
    void silverCoinOnlySpawnsWhenNoObstaclesAreOnTheBoard() {
        assertEquals(GameController.CoinType.RED, GameController.chooseCoinType(4, true));
    }

    @Test
    void otherRollsGiveTheNormalRedCoin() {
        // boundaries of the roll range 0..11, plus a value in the middle
        assertEquals(GameController.CoinType.RED, GameController.chooseCoinType(0, false));
        assertEquals(GameController.CoinType.RED, GameController.chooseCoinType(5, false));
        assertEquals(GameController.CoinType.RED, GameController.chooseCoinType(11, false));
    }

    @Test
    void everyCoinTypeCanSpawn() {
        Set<GameController.CoinType> seen = EnumSet.noneOf(GameController.CoinType.class);
        for (int roll = 0; roll < GameController.COIN_ROLLS; roll++) {
            seen.add(GameController.chooseCoinType(roll, false));
        }
        assertEquals(EnumSet.allOf(GameController.CoinType.class), seen);
    }
}
