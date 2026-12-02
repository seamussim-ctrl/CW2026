package com.comp2042.app;

import com.comp2042.controller.GameController;
import com.comp2042.controller.MainMenuController;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Owns the two windows: the menu window and the game window, and switches between them.
 * <p>
 * The menu controller used to fetch this object through a static {@code Main.getViewManager()};
 * now it is handed in when the FXML is loaded, so there is no global state to go stale.
 * <p>
 * It also remembers whether the player chose fullscreen, so going from the menu to a game and
 * back keeps that choice (B15).
 */
public class ViewManager {

    private static final String TITLE = "Snake Game";
    /** The menu's size in {@code MainMenu.fxml}. */
    private static final double MENU_WIDTH = 550;
    private static final double MENU_HEIGHT = 400;
    /**
     * Shown when a window goes fullscreen. JavaFX's own hint says "Press ESC", but in this game ESC
     * goes back to the menu, so only "-" leaves fullscreen.
     */
    public static final String FULLSCREEN_HINT = "Press - to leave fullscreen";

    private final Stage menuStage;
    private final Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");
    private Stage gameStage;
    private Parent menuRoot;
    private boolean fullScreen = false;

    /**
     * Creates the window manager.
     *
     * @param menuStage the window the menu is shown in (the one JavaFX starts with)
     */
    public ViewManager(Stage menuStage) {
        this.menuStage = menuStage;
    }

    /** Loads the menu from FXML and shows it. */
    public void showMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/resources/views/MainMenu.fxml"));
            loader.setControllerFactory(type -> new MainMenuController(this));
            menuRoot = loader.load();
        } catch (IOException exception) {
            throw new UncheckedIOException("could not load the main menu", exception);
        }

        // the StackPane keeps the fixed-size menu in the middle of the screen in fullscreen
        StackPane frame = new StackPane(menuRoot);
        frame.setStyle("-fx-background-color: white;");
        Scene menuScene = new Scene(frame);
        menuScene.setOnKeyPressed(this::handleMenuKey);

        menuStage.setScene(menuScene);
        menuStage.setResizable(false);
        menuStage.getIcons().add(snakeLogo);
        menuStage.setTitle(TITLE);
        useOwnFullscreenKeys(menuStage);
        menuStage.show();
    }

    /**
     * The menu's keys: "+" and "-" switch fullscreen, the same keys as in a game.
     *
     * @param event the key event
     */
    private void handleMenuKey(KeyEvent event) {
        if (GameController.isZoomInKey(event.getCode())) {
            setMenuFullscreen(true);
        } else if (GameController.isZoomOutKey(event.getCode())) {
            setMenuFullscreen(false);
        }
    }

    /**
     * Switches the menu window to fullscreen, scaling the menu up to fit, or back.
     *
     * @param on true for fullscreen
     */
    private void setMenuFullscreen(boolean on) {
        fullScreen = on;
        menuStage.setFullScreen(on);
        Rectangle2D screen = Screen.getPrimary().getBounds();
        double scale = on ? menuScale(screen.getWidth(), screen.getHeight()) : 1;
        menuRoot.setScaleX(scale);
        menuRoot.setScaleY(scale);
    }

    /**
     * How much to scale the menu up in fullscreen: as large as fits, keeping its shape.
     *
     * @param screenWidth  the screen's width in pixels
     * @param screenHeight the screen's height in pixels
     * @return the scale factor (1 = the menu's normal size)
     */
    static double menuScale(double screenWidth, double screenHeight) {
        return Math.min(screenWidth / MENU_WIDTH, screenHeight / MENU_HEIGHT);
    }

    /**
     * Makes "-" (handled by each window's key handler) the only way out of fullscreen,
     * and shows {@link #FULLSCREEN_HINT} instead of JavaFX's "Press ESC" message.
     *
     * @param stage the window
     */
    private static void useOwnFullscreenKeys(Stage stage) {
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint(FULLSCREEN_HINT);
    }

    /**
     * Whether the player last chose fullscreen, so a new game window can open the same way.
     *
     * @return true if the windows should be fullscreen
     */
    public boolean isFullScreen() {
        return fullScreen;
    }

    /**
     * Opens a new game window with the given contents and hides the menu.
     *
     * @param gameScene the game's scene
     * @return the game window
     */
    public Stage showGame(Scene gameScene) {
        fullScreen = menuStage.isFullScreen();
        gameStage = new Stage();
        gameStage.setTitle(TITLE);
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
        gameStage.setScene(gameScene);
        useOwnFullscreenKeys(gameStage);
        menuStage.hide();
        gameStage.show();
        return gameStage;
    }

    /** Closes the game window and shows the menu again, fullscreen if the game was. */
    public void backToMenu() {
        if (gameStage != null) {
            fullScreen = gameStage.isFullScreen();
            gameStage.close();
        }
        menuStage.show();
        setMenuFullscreen(fullScreen);
    }
}
