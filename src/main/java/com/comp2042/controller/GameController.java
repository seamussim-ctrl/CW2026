package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.GoldCoin;
import com.comp2042.model.coin.RainbowCoin;
import com.comp2042.model.coin.SilverCoin;
import com.comp2042.view.GameView;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Random;

public class GameController {
    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    private Obstacle obstacle;

    public static KeyCode key = KeyCode.LEFT;
    public static KeyCode lastKey = KeyCode.LEFT;
    private boolean keyPressed = false;

    private int legacyScoreMultiplier = 2;

    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        // key and lastKey are static, so a new game must not inherit the last game's direction
        key = KeyCode.LEFT;
        lastKey = KeyCode.LEFT;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snek.getDead()) {
            return;
        } else {

            if (key.equals(KeyCode.LEFT)) {
                snek.move('L');
            } else if (key.equals(KeyCode.RIGHT)) {
                snek.move('R');
            } else if (key.equals(KeyCode.UP)) {
                snek.move('U');
            } else if (key.equals(KeyCode.DOWN)) {
                snek.move('D');
            }

            if (!snek.getDead() && snek.ateCoin(coin)) {
                powerCoin();
                game.incScore();
                if (game.gameWon()) {
                    gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
                    return;
                }
                newCoin();
            }

            keyPressed = false;

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
            }

            gameView.gameWon();
            gameView.gameOver(snek);
            gameView.updateScoreLabel();
        }
    }));

    public void handle(KeyEvent event) {
        if (event.getCode().isArrowKey()) animation.play();

        if (valKey(event.getCode()) && !keyPressed) {
            lastKey = key;
            key = event.getCode();
            keyPressed = true;
            gameView.turnDir(snek);
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
        }

        if (isZoomInKey(event.getCode())) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (isZoomOutKey(event.getCode())) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            // stop this game's loop, otherwise it keeps ticking behind the menu
            animation.stop();
            MainMenuController mainMenuController = new MainMenuController();
            mainMenuController.getViewManager().getPrimaryStage().show();
            mainMenuController.getViewManager().getGameStage().close();
        }
    }

    /**
     * Checks whether a key switches to fullscreen.
     *
     * @param code the key that was pressed
     * @return true for "+": the +/= key (EQUALS, PLUS on some layouts) or the number pad's ADD
     */
    static boolean isZoomInKey(KeyCode code) {
        return code == KeyCode.PLUS || code == KeyCode.EQUALS || code == KeyCode.ADD;
    }

    /**
     * Checks whether a key switches back to the normal window.
     *
     * @param code the key that was pressed
     * @return true for "-": the main minus key or the number pad's SUBTRACT
     */
    static boolean isZoomOutKey(KeyCode code) {
        return code == KeyCode.MINUS || code == KeyCode.SUBTRACT;
    }

    private boolean valKey(KeyCode pressed) {
        return isValidTurn(pressed, key);
    }

    /**
     * Checks whether a key press may change the snake's direction.
     *
     * @param pressed the key that was pressed
     * @param current the direction the snake is currently moving in
     * @return true if {@code pressed} is an arrow key that does not reverse the snake
     */
    static boolean isValidTurn(KeyCode pressed, KeyCode current) {
        if (!pressed.isArrowKey()) return false;
        if (pressed.equals(KeyCode.LEFT)) return !current.equals(KeyCode.RIGHT);
        if (pressed.equals(KeyCode.RIGHT)) return !current.equals(KeyCode.LEFT);
        if (pressed.equals(KeyCode.DOWN)) return !current.equals(KeyCode.UP);
        if (pressed.equals(KeyCode.UP)) return !current.equals(KeyCode.DOWN);
        return false;
    }

    private void reset() {

        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        int unusedObstacleCount = new Random().nextInt(game.getWidth() * game.getHeight() / 20) + 3;

        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        lastKey = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();
        gameView.clearTurns();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)){
            Random rnd = new Random();
            obstacle.newObstacles(snek, coin, rnd.nextInt(game.getWidth() * game.getHeight()/ 20) +3);
            game.decMaxScore(obstacle.getObstacles().size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    /** The kinds of coin that can spawn. */
    enum CoinType { RED, GOLD, RAINBOW, BLUE, SILVER }

    /** Number of equally likely rolls the power-up coin choice is made from. */
    static final int COIN_ROLLS = 12;

    /**
     * Chooses which coin to spawn from a random roll.
     *
     * @param roll               a roll in the range 0 to {@link #COIN_ROLLS} - 1
     * @param obstaclesOnBoard   true if obstacles are already on the board (no second silver coin then)
     * @return the type of coin to spawn
     */
    static CoinType chooseCoinType(int roll, boolean obstaclesOnBoard) {
        if (roll == 1) {
            return CoinType.GOLD;
        } else if (roll == 2) {
            return CoinType.RAINBOW;
        } else if (roll == 3) {
            return CoinType.BLUE;
        } else if (roll == 4 && !obstaclesOnBoard) {
            return CoinType.SILVER;
        }
        return CoinType.RED;
    }

    private void newCoin() {
        CoinType type = CoinType.RED;
        if (game.isPowerUp()) {
            int roll = new Random().nextInt(COIN_ROLLS);
            type = chooseCoinType(roll, !obstacle.getObstacles().isEmpty());
        }
        int w = game.getWidth();
        int h = game.getHeight();
        switch (type) {
            case GOLD:
                coin = new GoldCoin(w, h, snek, obstacle);
                break;
            case RAINBOW:
                coin = new RainbowCoin(w, h, snek, obstacle);
                break;
            case BLUE:
                coin = new BlueCoin(w, h, snek, obstacle);
                break;
            case SILVER:
                coin = new SilverCoin(w, h, snek, obstacle);
                break;
            default:
                coin = new Coin(w, h, snek, obstacle);
        }
    }
}
