package com.comp2042.controller;

import com.comp2042.app.ViewManager;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.GameSettings;
import com.comp2042.model.Obstacle;
import com.comp2042.view.GameView;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.util.Random;

/**
 * Controller for MainMenu.fxml: the player picks a difficulty and whether power-ups spawn,
 * and Start builds a game with those settings. The menu window is reused after ESC, so the
 * choices are still selected for the next game.
 */
public class MainMenuController {

    @FXML
    private ToggleButton easyToggle;
    @FXML
    private ToggleButton normalToggle;
    @FXML
    private ToggleButton hardToggle;
    @FXML
    private ToggleButton powerUpsToggle;

    private final ToggleGroup difficultyGroup = new ToggleGroup();
    private final ViewManager viewManager;

    /** @param viewManager switches between the menu and game windows */
    public MainMenuController(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    /** Called by the FXML loader once the buttons exist: groups them and selects the defaults. */
    @FXML
    private void initialize() {
        GameSettings defaults = GameSettings.defaults();
        bind(easyToggle, Difficulty.EASY);
        bind(normalToggle, Difficulty.NORMAL);
        bind(hardToggle, Difficulty.HARD);
        // a difficulty must always be chosen, so clicking the selected one does not clear it
        difficultyGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) {
                old.setSelected(true);
            }
        });
        for (Toggle t : difficultyGroup.getToggles()) {
            t.setSelected(t.getUserData() == defaults.difficulty());
        }
        powerUpsToggle.setSelected(defaults.powerUps());
        handlePowerUps();
    }

    private void bind(ToggleButton button, Difficulty difficulty) {
        button.setUserData(difficulty);
        button.setToggleGroup(difficultyGroup);
    }

    /** Called by the power-ups button: shows On or Off. */
    @FXML
    private void handlePowerUps() {
        powerUpsToggle.setText(powerUpsToggle.isSelected() ? "On" : "Off");
    }

    /** @return the settings the buttons show now */
    private GameSettings chosenSettings() {
        Difficulty difficulty = (Difficulty) difficultyGroup.getSelectedToggle().getUserData();
        return new GameSettings(difficulty, powerUpsToggle.isSelected());
    }

    /** Called by the Start button. */
    @FXML
    private void handleStart() {
        startGame(chosenSettings());
    }

    /**
     * Builds a round with the given settings and opens the game window.
     *
     * @param settings what the player chose
     */
    private void startGame(GameSettings settings) {
        Game game = settings.newGame();
        GameSession session = new GameSession(game, new Obstacle(game.getWidth(), game.getHeight()), new Random());
        GameView gameView = new GameView(game);

        Scene gameScene = new Scene(gameView.getRoot(), gameView.getWidth(), gameView.getHeight());
        Stage gameStage = viewManager.showGame(gameScene);
        GameController controller = new GameController(session, gameView, gameStage, viewManager::backToMenu);
        gameScene.setOnKeyPressed(controller::handle);
        controller.start();
    }
}
