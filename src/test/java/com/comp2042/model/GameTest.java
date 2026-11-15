package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterisation tests for {@link Game}: they pin down the behaviour of the
 * original code that is correct, so later refactoring cannot change it unnoticed.
 */
class GameTest {

    @Test
    void normalDifficultyKeepsWallsAtNormalSpeed() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        assertEquals(8.5, game.getSpeed());
        assertFalse(game.isNoBorder());
    }

    @Test
    void easyDifficultyRemovesWalls() {
        Game game = new Game(20, 20, true, Difficulty.EASY);
        assertEquals(8.5, game.getSpeed());
        assertTrue(game.isNoBorder());
    }

    @Test
    void hardDifficultyIsFasterWithWalls() {
        Game game = new Game(20, 20, true, Difficulty.HARD);
        assertEquals(13, game.getSpeed());
        assertFalse(game.isNoBorder());
    }

    @Test
    void cellSizeIs20UpToHeight50() {
        assertEquals(20, new Game(20, 50, true, Difficulty.NORMAL).getMultiplier());
    }

    @Test
    void cellSizeDropsTo10AboveHeight50() {
        assertEquals(10, new Game(20, 51, true, Difficulty.NORMAL).getMultiplier());
    }

    @Test
    void pointsAccumulateAndResetToZero() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        assertEquals(0, game.getScorePoints());

        game.addPoints(5);
        game.addPoints(15);
        assertEquals(20, game.getScorePoints());

        game.resetScore();
        assertEquals(0, game.getScorePoints());
    }

    @Test
    void gameIsWonOnlyWhenEveryFreeCellHasBeenEaten() {
        // 2x2 board: 4 cells minus the 2-cell starting snake leaves 2 coins to win.
        Game game = new Game(2, 2, false, Difficulty.NORMAL);
        assertFalse(game.gameWon());

        game.incScore();
        assertFalse(game.gameWon());

        game.incScore();
        assertTrue(game.gameWon());
    }

    @Test
    void obstaclesLowerTheWinningScoreByOneEach() {
        // 3x3 board: 9 cells - 2 for the snake = 7 coins to win.
        // 2 obstacles take 2 more cells, so the board is full after 5 coins.
        Game game = new Game(3, 3, true, Difficulty.NORMAL);
        game.decMaxScore(2);
        for (int i = 0; i < 4; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon());

        game.incScore();
        assertTrue(game.gameWon());
    }

    @Test
    void resetRestoresTheWinningScoreLoweredByObstacles() {
        // 3x3 board: 7 coins to win. Obstacles lower it, a reset (TAB) must bring it back.
        Game game = new Game(3, 3, true, Difficulty.NORMAL);
        game.decMaxScore(2);
        game.resetScore();
        for (int i = 0; i < 6; i++) {
            game.incScore();
        }
        assertFalse(game.gameWon());

        game.incScore();
        assertTrue(game.gameWon());
    }

    /**
     * Bug B11: an unknown difficulty left the speed at 0, so the game never moved.
     * With the {@link Difficulty} enum an unknown value cannot be written; only null is left.
     */
    @Test
    void missingDifficultyIsRejected() {
        assertThrows(NullPointerException.class, () -> new Game(20, 20, true, null));
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void everyDifficultyMoves(Difficulty difficulty) {
        assertTrue(new Game(20, 20, true, difficulty).getSpeed() > 0);
    }
}
