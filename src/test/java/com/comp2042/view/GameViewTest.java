package com.comp2042.view;

import com.comp2042.FxToolkit;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the turn sprites {@link GameView} remembers.
 * Bug B7: a reset (TAB) kept the old turns, so turn sprites from the last game were drawn
 * on the new snake's body.
 */
class GameViewTest {

    @BeforeAll
    static void startFx() {
        FxToolkit.start();
    }

    @Test
    void clearTurnsForgetsEveryRememberedTurn() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        GameView view = new GameView(game);
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));

        // turning from LEFT to UP at the head's cell (10,10)
        view.turnDir(snake, Direction.LEFT, Direction.UP);
        assertTrue(view.hasTurnAt(10, 10));

        view.clearTurns();
        assertFalse(view.hasTurnAt(10, 10));
    }
}
