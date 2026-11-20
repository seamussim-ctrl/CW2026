package com.comp2042.controller;

import com.comp2042.app.Main;
import com.comp2042.app.ViewManager;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.Obstacle;
import com.comp2042.view.GameView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Random;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    private static final Difficulty DIFFICULTY = Difficulty.NORMAL;

    private ViewManager viewManager = Main.getViewManager();

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setScene(launchSnake(gameStage));
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    /** Builds a new round and its window contents; ESC in the game comes back to this menu. */
    private Scene launchSnake(Stage gameStage) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, DIFFICULTY);
        GameSession session = new GameSession(game, new Obstacle(game.getWidth(), game.getHeight()), new Random());
        GameView gameView = new GameView(game);

        Runnable backToMenu = () -> {
            viewManager.getPrimaryStage().show();
            gameStage.close();
        };
        GameController controller = new GameController(session, gameView, gameStage, backToMenu);

        Scene gameScene = new Scene(gameView.getRoot(), gameView.getWidth(), gameView.getHeight());
        gameScene.setOnKeyPressed(controller::handle);
        controller.start();
        return gameScene;
    }
}
