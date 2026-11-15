package com.comp2042.view;

import com.comp2042.FxToolkit;
import com.comp2042.controller.GameController;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void restoreKeys() {
        GameController.key = KeyCode.LEFT;
        GameController.lastKey = KeyCode.LEFT;
    }

    @Test
    void clearTurnsForgetsEveryRememberedTurn() {
        Game game = new Game(20, 20, true, 'N');
        GameView view = new GameView(game);
        Snake snake = new Snake(20, 20, false, new Obstacle(20, 20));

        // turning from LEFT to UP at the head's cell (10,10)
        GameController.lastKey = KeyCode.LEFT;
        GameController.key = KeyCode.UP;
        view.turnDir(snake);
        assertTrue(view.hasTurnAt(10, 10));

        view.clearTurns();
        assertFalse(view.hasTurnAt(10, 10));
    }
}
