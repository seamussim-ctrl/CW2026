package com.comp2042.model;

import com.comp2042.model.level.Level;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests that the menu's {@link GameSettings} reach the game. */
class GameSettingsTest {

    private static final List<Level> CAMPAIGN = List.of(
            new Level("One", 1, Set.of()), new Level("Two", 1, Set.of()), new Level("Three", 1, Set.of()));

    @Test
    void defaultsAreWhatTheGameAlwaysUsedBefore() {
        GameSettings defaults = GameSettings.defaults();
        assertEquals(Difficulty.NORMAL, defaults.difficulty());
        assertTrue(defaults.powerUps());
        assertEquals(List.of(Level.CLASSIC), defaults.levels(CAMPAIGN));
    }

    @Test
    void newGameUsesTheChosenDifficultyAndPowerUps() {
        Game game = new GameSettings(Difficulty.HARD, false, GameSettings.CLASSIC, false).newGame();
        assertEquals(Difficulty.HARD.speed(), game.getSpeed());
        assertFalse(game.isPowerUp());
        assertEquals(GameSettings.BOARD_SIZE, game.getWidth());
        assertEquals(GameSettings.BOARD_SIZE, game.getHeight());
    }

    @Test
    void campaignStartsAtTheChosenLevelAndRunsToTheEnd() {
        List<Level> levels = new GameSettings(Difficulty.NORMAL, true, 2, false).levels(CAMPAIGN);
        assertEquals(List.of("Two", "Three"), levels.stream().map(Level::name).toList());
    }

    @Test
    void firstAndLastLevelAreValidStarts() {
        assertEquals(3, new GameSettings(Difficulty.NORMAL, true, 1, false).levels(CAMPAIGN).size());
        assertEquals(1, new GameSettings(Difficulty.NORMAL, true, 3, false).levels(CAMPAIGN).size());
    }

    @Test
    void levelPastTheEndIsRejected() {
        GameSettings settings = new GameSettings(Difficulty.NORMAL, true, 4, false);
        assertThrows(IllegalArgumentException.class, () -> settings.levels(CAMPAIGN));
    }

    @Test
    void eachDifficultyAndLevelChoiceHasItsOwnScoreKey() {
        assertEquals("NORMAL.classic", GameSettings.defaults().scoreKey());
        assertEquals("HARD.level2", new GameSettings(Difficulty.HARD, true, 2, false).scoreKey());
        // power-ups do not split the scores
        assertEquals(new GameSettings(Difficulty.EASY, true, 1, false).scoreKey(),
                new GameSettings(Difficulty.EASY, false, 1, false).scoreKey());
        // Flip mode has its own best
        assertEquals("NORMAL.classic.flip", new GameSettings(Difficulty.NORMAL, true, GameSettings.CLASSIC, true).scoreKey());
    }

    @Test
    void negativeLevelIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GameSettings(Difficulty.NORMAL, true, -1, false));
    }

    @Test
    void aDifficultyMustBeChosen() {
        assertThrows(NullPointerException.class, () -> new GameSettings(null, true, GameSettings.CLASSIC, false));
    }
}
