package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GameListener;
import com.comp2042.model.GameSession;
import com.comp2042.model.HighScores;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;
import com.comp2042.view.Sounds;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Runs a game window: a Timeline calls {@link GameSession#tick()} at the snake's speed and
 * redraws, and key presses are turned into session calls (arrows steer, P pauses or carries on,
 * M mutes, TAB restarts, +/- switch fullscreen, ESC goes back to the menu). It listens to the
 * session to play the coin sound.
 */
public class GameController {
    private final GameSession session;
    private final GameView gameView;
    private final Stage stage;
    private final Runnable backToMenu;
    private final HighScores highScores;
    private final String scoreKey;
    private final Sounds sounds;
    /** True once this game's score has been recorded, so it is recorded only once. */
    private boolean scoreRecorded = false;
    /** The game loop: one {@link #step()} per beat. Its rate is the snake's speed in moves per second. */
    private final Timeline animation;

    /**
     * Wires a game window: the loop, the keys, the coin sound.
     *
     * @param session    the round being played
     * @param gameView   draws the round
     * @param stage      the game window (for fullscreen)
     * @param backToMenu what ESC does after this game's loop has stopped
     * @param highScores where the best scores are kept
     * @param scoreKey   which best score this game competes for
     * @param sounds     plays the sound effects
     */
    public GameController(GameSession session, GameView gameView, Stage stage, Runnable backToMenu,
                          HighScores highScores, String scoreKey, Sounds sounds) {
        this.session = session;
        this.gameView = gameView;
        this.stage = stage;
        this.backToMenu = backToMenu;
        this.highScores = highScores;
        this.scoreKey = scoreKey;
        this.sounds = sounds;
        session.addListener(new GameListener() {
            @Override
            public void coinEaten(Coin coin) {
                sounds.coin();
            }
        });
        animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> step()));
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(session.currentSpeed());
    }

    /** One beat of the game loop: move, pick up any speed change, redraw. */
    private void step() {
        session.tick();
        animation.setRate(session.currentSpeed());
        recordScoreIfFinished();
        gameView.render(session);
    }

    /** When the game has just ended, saves the score if it is a best and shows the result. */
    private void recordScoreIfFinished() {
        if (session.getState().isFinished() && !scoreRecorded) {
            scoreRecorded = true;
            boolean newBest = highScores.submit(scoreKey, session.getGame().getScorePoints());
            gameView.showBest(highScores.best(scoreKey), newBest);
        }
    }

    /** Starts the game loop; the snake waits for the first arrow key. */
    public void start() {
        gameView.showBest(highScores.best(scoreKey), false);
        gameView.setMuted(sounds.isMuted());
        gameView.render(session);
        animation.play();
    }

    /**
     * Handles a key press in the game window.
     *
     * @param event the key event
     */
    public void handle(KeyEvent event) {
        Direction pressed = directionFor(event.getCode());
        if (pressed != null) {
            session.steer(pressed);
        }

        if (event.getCode().equals(KeyCode.P)) {
            session.togglePause();
        }

        if (event.getCode().equals(KeyCode.M)) {
            gameView.setMuted(sounds.toggleMute());
            gameView.render(session);
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            session.reset();
            scoreRecorded = false;
            gameView.showBest(highScores.best(scoreKey), false);
            animation.setRate(session.currentSpeed());
        }

        if (isZoomInKey(event.getCode())) {
            gameView.setFullscreen(true, stage);
        }

        if (isZoomOutKey(event.getCode())) {
            gameView.setFullscreen(false, stage);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            // stop this game's loop, otherwise it keeps ticking behind the menu
            animation.stop();
            backToMenu.run();
        }

        gameView.render(session);
    }

    /**
     * Checks whether a key switches to fullscreen.
     *
     * @param code the key that was pressed
     * @return true for "+": the +/= key (EQUALS, PLUS on some layouts) or the number pad's ADD
     */
    public static boolean isZoomInKey(KeyCode code) {
        return code == KeyCode.PLUS || code == KeyCode.EQUALS || code == KeyCode.ADD;
    }

    /**
     * Checks whether a key switches back to the normal window.
     *
     * @param code the key that was pressed
     * @return true for "-": the main minus key or the number pad's SUBTRACT
     */
    public static boolean isZoomOutKey(KeyCode code) {
        return code == KeyCode.MINUS || code == KeyCode.SUBTRACT;
    }

    /**
     * Maps a key to the direction it steers the snake in.
     *
     * @param code the key that was pressed
     * @return the direction for an arrow key, or null for any other key
     */
    static Direction directionFor(KeyCode code) {
        switch (code) {
            case UP:
                return Direction.UP;
            case DOWN:
                return Direction.DOWN;
            case LEFT:
                return Direction.LEFT;
            case RIGHT:
                return Direction.RIGHT;
            default:
                return null;
        }
    }
}
