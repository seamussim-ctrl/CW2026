package com.comp2042.controller;

import com.comp2042.app.ViewManager;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.Obstacle;
import com.comp2042.view.GameView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Random;

/** Controller for MainMenu.fxml: the Start button builds a new game and opens its window. */
public class MainMenuController {

    private static final int BOARD_WIDTH = 20;
    private static final int BOARD_HEIGHT = 20;
    private static final boolean POWER_UP = true;
    private static final Difficulty DIFFICULTY = Difficulty.NORMAL;

    private final ViewManager viewManager;

    /** @param viewManager switches between the menu and game windows */
    public MainMenuController(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    /** Called by the Start button. */
    public void handleStart() {
        Game game = new Game(BOARD_WIDTH, BOARD_HEIGHT, POWER_UP, DIFFICULTY);
        GameSession session = new GameSession(game, new Obstacle(game.getWidth(), game.getHeight()), new Random());
        GameView gameView = new GameView(game);

        Scene gameScene = new Scene(gameView.getRoot(), gameView.getWidth(), gameView.getHeight());
        Stage gameStage = viewManager.showGame(gameScene);
        GameController controller = new GameController(session, gameView, gameStage, viewManager::backToMenu);
        gameScene.setOnKeyPressed(controller::handle);
        controller.start();
    }
}
