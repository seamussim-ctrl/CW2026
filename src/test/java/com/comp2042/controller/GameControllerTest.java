package com.comp2042.controller;

import com.comp2042.FxToolkit;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for starting a new {@link GameController}.
 * Bug B8: key and lastKey are static, so after ESC to the menu the next game
 * started moving in whatever direction the last game ended in.
 */
class GameControllerTest {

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
    void newGameStartsMovingLeftWhateverTheLastGameDid() {
        // the last game ended moving up, having turned from right
        GameController.key = KeyCode.UP;
        GameController.lastKey = KeyCode.RIGHT;

        Game game = new Game(20, 20, true, 'N');
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        Coin coin = new Coin(20, 20, snake, obstacle);
        new GameController(snake, coin, game, new GameView(game), obstacle, null);

        assertEquals(KeyCode.LEFT, GameController.key);
        assertEquals(KeyCode.LEFT, GameController.lastKey);
    }
}
