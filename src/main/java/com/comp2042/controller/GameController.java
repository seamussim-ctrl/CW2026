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
 * Runs a game window: a Timeline redraws at a steady {@link #FPS} frames per second and calls
 * {@link GameSession#tick()} whenever enough time has passed for the snake's next move, and key
 * presses are turned into session calls (arrows steer, P pauses or carries on,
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
    /** Frames drawn per second. The snake still moves at its own speed, which is never above this. */
    public static final double FPS = 24;
    /** Seconds between two frames. */
    private static final double FRAME_SECONDS = 1 / FPS;
    /** The game loop: one {@link #frame()} every {@link #FRAME_SECONDS}, at a fixed rate. */
    private final Timeline animation;
    /** Seconds of game time since the snake last moved; a move happens each time it reaches one beat. */
    private double sinceLastMove = 0;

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
        // A fixed frame rate instead of changing the Timeline's rate on every speed change:
        // setRate() on a running Timeline re-times the current cycle, which made moves uneven.
        animation = new Timeline(new KeyFrame(Duration.seconds(FRAME_SECONDS), event -> frame()));
        animation.setCycleCount(Animation.INDEFINITE);
    }

    /** One frame: make the moves that are due at the snake's current speed, then redraw. */
    private void frame() {
        sinceLastMove += FRAME_SECONDS;
        double beat = 1 / session.currentSpeed();
        while (sinceLastMove >= beat) {
            sinceLastMove -= beat;
            session.tick();
            beat = 1 / session.currentSpeed(); // a rainbow coin may have just changed the speed
        }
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
            sinceLastMove = 0;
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
