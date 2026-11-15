package com.comp2042.controller;

import com.comp2042.FxToolkit;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for starting a new {@link GameController}.
 * Bug B8: the direction used to be static, so after ESC to the menu the next game
 * started moving in whatever direction the last game ended in. It is now a field of each
 * controller, so a new game always starts from its own default.
 */
class GameControllerTest {

    @BeforeAll
    static void startFx() {
        FxToolkit.start();
    }

    @Test
    void newGameStartsMovingLeft() {
        Game game = new Game(20, 20, true, Difficulty.NORMAL);
        Obstacle obstacle = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, obstacle);
        Coin coin = new Coin(20, 20, snake, obstacle);
        GameController controller = new GameController(snake, coin, game, new GameView(game), obstacle, null);

        assertEquals(Direction.LEFT, controller.getDirection());
    }
}
