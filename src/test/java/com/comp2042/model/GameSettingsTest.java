package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests that the menu's {@link GameSettings} reach the game. */
class GameSettingsTest {

    @Test
    void defaultsAreWhatTheGameAlwaysUsedBefore() {
        GameSettings defaults = GameSettings.defaults();
        assertEquals(Difficulty.NORMAL, defaults.difficulty());
        assertTrue(defaults.powerUps());
    }

    @Test
    void newGameUsesTheChosenDifficultyAndPowerUps() {
        Game game = new GameSettings(Difficulty.HARD, false).newGame();
        assertEquals(Difficulty.HARD.speed(), game.getSpeed());
        assertFalse(game.isPowerUp());
        assertEquals(GameSettings.BOARD_SIZE, game.getWidth());
        assertEquals(GameSettings.BOARD_SIZE, game.getHeight());
    }

    @Test
    void aDifficultyMustBeChosen() {
        assertThrows(NullPointerException.class, () -> new GameSettings(null, true));
    }
}
