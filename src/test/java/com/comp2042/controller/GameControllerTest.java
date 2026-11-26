package com.comp2042.controller;

import com.comp2042.FxToolkit;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.GameState;
import com.comp2042.model.HighScores;
import com.comp2042.model.Obstacle;
import com.comp2042.view.GameView;
import com.comp2042.view.Sounds;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests that {@link GameController} turns key presses into the right session calls. */
class GameControllerTest {

    /** A silent {@link Sounds} that only remembers whether it is muted. */
    private static final class FakeSounds implements Sounds {
        boolean muted;

        public void coin() {
        }

        public boolean toggleMute() {
            muted = !muted;
            return muted;
        }

        public boolean isMuted() {
            return muted;
        }
    }

    private GameSession session;
    private GameController controller;
    private FakeSounds sounds;
    private boolean wentBackToMenu;

    @TempDir
    Path dir;

    @BeforeAll
    static void startFx() {
        FxToolkit.start();
    }

    @BeforeEach
    void setUp() {
        Game game = new Game(20, 20, false, Difficulty.NORMAL);
        session = new GameSession(game, new Obstacle(20, 20), new Random(1));
        HighScores scores = new HighScores(dir.resolve("highscores.properties"));
        sounds = new FakeSounds();
        controller = new GameController(session, new GameView(game), null, () -> wentBackToMenu = true,
                scores, "NORMAL.classic", sounds);
    }

    private void press(KeyCode code) {
        controller.handle(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    @Test
    void arrowKeyStartsTheGame() {
        press(KeyCode.UP);
        assertEquals(GameState.RUNNING, session.getState());
    }

    @Test
    void pKeyPausesAndCarriesOn() {
        press(KeyCode.UP);
        press(KeyCode.P);
        assertEquals(GameState.PAUSED, session.getState());
        press(KeyCode.P);
        assertEquals(GameState.RUNNING, session.getState());
    }

    @Test
    void mKeyMutesAndUnmutes() {
        press(KeyCode.M);
        assertTrue(sounds.muted);
        press(KeyCode.M);
        assertFalse(sounds.muted);
    }

    @Test
    void tabStartsANewRound() {
        press(KeyCode.UP);
        press(KeyCode.TAB);
        assertEquals(GameState.READY, session.getState());
    }

    @Test
    void escapeGoesBackToTheMenu() {
        press(KeyCode.ESCAPE);
        assertTrue(wentBackToMenu);
    }

    @Test
    void otherKeysChangeNothing() {
        press(KeyCode.Q);
        assertEquals(GameState.READY, session.getState());
    }
}
