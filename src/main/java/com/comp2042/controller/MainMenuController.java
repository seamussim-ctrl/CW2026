package com.comp2042.controller;

import com.comp2042.app.ViewManager;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.GameSettings;
import com.comp2042.model.HighScores;
import com.comp2042.model.Obstacle;
import com.comp2042.model.level.Level;
import com.comp2042.model.level.LevelFormatException;
import com.comp2042.model.level.LevelLoader;
import com.comp2042.view.ClipSounds;
import com.comp2042.view.GameView;
import com.comp2042.view.Sounds;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Random;

/**
 * Controller for MainMenu.fxml: the player picks a difficulty, a level (Classic or a campaign
 * level to start from), whether power-ups spawn and whether Flip mode is on, and Start builds
 * a game with those settings. The menu window is reused after ESC, so the choices are still selected.
 */
public class MainMenuController {

    @FXML
    private ToggleButton easyToggle;
    @FXML
    private ToggleButton normalToggle;
    @FXML
    private ToggleButton hardToggle;
    @FXML
    private HBox levelRow;
    @FXML
    private ToggleButton powerUpsToggle;
    @FXML
    private ToggleButton flipToggle;
    @FXML
    private Label bestLabel;

    private final ToggleGroup difficultyGroup = new ToggleGroup();
    private final ToggleGroup levelGroup = new ToggleGroup();
    private final ViewManager viewManager;
    private final HighScores highScores = HighScores.inUserHome();
    /** One sound player for every game, so muting carries over to the next game. */
    private final Sounds sounds = new ClipSounds();
    private List<Level> campaign = List.of();

    /**
     * Creates the menu controller; called by the FXML loader through ViewManager.
     *
     * @param viewManager switches between the menu and game windows
     */
    public MainMenuController(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    /** Called by the FXML loader once the buttons exist: groups them and selects the defaults. */
    @FXML
    private void initialize() {
        GameSettings defaults = GameSettings.defaults();
        bind(easyToggle, difficultyGroup, Difficulty.EASY);
        bind(normalToggle, difficultyGroup, Difficulty.NORMAL);
        bind(hardToggle, difficultyGroup, Difficulty.HARD);
        selectByData(difficultyGroup, defaults.difficulty());

        loadCampaign();
        addLevelButton("Classic", GameSettings.CLASSIC, "The original game: no walls, play until the board is full");
        for (int i = 0; i < campaign.size(); i++) {
            Level level = campaign.get(i);
            addLevelButton(String.valueOf(i + 1), i + 1, level.name() + ": eat " + level.target() + " coins");
        }
        selectByData(levelGroup, defaults.startLevel());

        powerUpsToggle.setSelected(defaults.powerUps());
        handlePowerUps();
        flipToggle.setSelected(defaults.flip());
        flipToggle.setTooltip(new Tooltip("Flip: every coin turns the snake around, so the tail becomes the head"));
        handleFlip();

        difficultyGroup.selectedToggleProperty().addListener((obs, old, now) -> showBest());
        levelGroup.selectedToggleProperty().addListener((obs, old, now) -> showBest());
        showBest();
    }

    /** Shows the best score for the difficulty and level chosen now. */
    private void showBest() {
        if (difficultyGroup.getSelectedToggle() == null || levelGroup.getSelectedToggle() == null
                || bestLabel == null) {
            return; // mid-click: a group is about to be re-selected
        }
        bestLabel.setText("Best: " + highScores.best(chosenSettings().scoreKey()));
    }

    /** Reads the campaign; if a level file is broken the menu still offers Classic. */
    private void loadCampaign() {
        try {
            campaign = LevelLoader.campaign(GameSettings.BOARD_SIZE);
        } catch (LevelFormatException e) {
            System.err.println("Levels not available: " + e.getMessage());
            campaign = List.of();
        }
    }

    /**
     * Adds one button to the Level row.
     *
     * @param text       the button's text
     * @param startLevel the level it starts from ({@link GameSettings#CLASSIC} for Classic)
     * @param tooltip    what the level is, shown on hover
     */
    private void addLevelButton(String text, int startLevel, String tooltip) {
        ToggleButton button = new ToggleButton(text);
        button.getStyleClass().add("option");
        button.setTooltip(new Tooltip(tooltip));
        button.setId(startLevel == GameSettings.CLASSIC ? "levelClassic" : "level" + startLevel);
        bind(button, levelGroup, startLevel);
        levelRow.getChildren().add(button);
    }

    /**
     * Puts a button in a group that always keeps one button selected.
     *
     * @param button the button
     * @param group  its group
     * @param value  what the button stands for (a Difficulty or a level number)
     */
    private static void bind(ToggleButton button, ToggleGroup group, Object value) {
        button.setUserData(value);
        button.setToggleGroup(group);
        if (group.getToggles().size() == 1) {
            // clicking the selected button would clear the group; select it again instead
            group.selectedToggleProperty().addListener((obs, old, now) -> {
                if (now == null) {
                    old.setSelected(true);
                }
            });
        }
    }

    /**
     * Selects the button of a group that stands for a value.
     *
     * @param group the group
     * @param value the value to select
     */
    private static void selectByData(ToggleGroup group, Object value) {
        for (Toggle t : group.getToggles()) {
            t.setSelected(t.getUserData().equals(value));
        }
    }

    /** Called by the power-ups button: shows On or Off. */
    @FXML
    private void handlePowerUps() {
        powerUpsToggle.setText(powerUpsToggle.isSelected() ? "Power-ups On" : "Power-ups Off");
    }

    /** Called by the flip button: shows On or Off, and the best score for that mode. */
    @FXML
    private void handleFlip() {
        flipToggle.setText(flipToggle.isSelected() ? "Flip On" : "Flip Off");
        showBest();
    }

    /**
     * Returns the settings the buttons show now.
     *
     * @return the settings the buttons show now
     */
    private GameSettings chosenSettings() {
        Difficulty difficulty = (Difficulty) difficultyGroup.getSelectedToggle().getUserData();
        int startLevel = (Integer) levelGroup.getSelectedToggle().getUserData();
        return new GameSettings(difficulty, powerUpsToggle.isSelected(), startLevel, flipToggle.isSelected());
    }

    /** Called by the Start button. */
    @FXML
    private void handleStart() {
        startGame(chosenSettings());
    }

    /**
     * Builds a game with the given settings and opens the game window.
     *
     * @param settings what the player chose
     */
    private void startGame(GameSettings settings) {
        Game game = settings.newGame();
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        GameSession session = new GameSession(game, obstacle, new Random(), settings.levels(campaign), settings.flip());
        GameView gameView = new GameView(game);

        Scene gameScene = new Scene(gameView.getRoot(), gameView.getWidth(), gameView.getHeight());
        Stage gameStage = viewManager.showGame(gameScene);
        Runnable backToMenu = () -> {
            showBest(); // the game may have set a new best
            viewManager.backToMenu();
        };
        GameController controller = new GameController(session, gameView, gameStage, backToMenu,
                highScores, settings.scoreKey(), sounds);
        gameScene.setOnKeyPressed(controller::handle);
        controller.start();
        if (viewManager.isFullScreen()) {
            // the player chose fullscreen on the menu (or in the last game), so keep it (B15)
            gameView.setFullscreen(true, gameStage);
        }
    }
}
