package com.comp2042.app;

import com.comp2042.controller.MainMenuController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Owns the two windows: the menu window and the game window, and switches between them.
 * <p>
 * The menu controller used to fetch this object through a static {@code Main.getViewManager()};
 * now it is handed in when the FXML is loaded, so there is no global state to go stale.
 */
public class ViewManager {

    private static final String TITLE = "Snake Game";

    private final Stage menuStage;
    private final Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");
    private Stage gameStage;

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
        Parent root;
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/resources/views/MainMenu.fxml"));
            loader.setControllerFactory(type -> new MainMenuController(this));
            root = loader.load();
        } catch (IOException exception) {
            throw new UncheckedIOException("could not load the main menu", exception);
        }

        menuStage.setScene(new Scene(root));
        menuStage.setResizable(false);
        menuStage.getIcons().add(snakeLogo);
        menuStage.setTitle(TITLE);
        menuStage.show();
    }

    /**
     * Opens a new game window with the given contents and hides the menu.
     *
     * @param gameScene the game's scene
     * @return the game window
     */
    public Stage showGame(Scene gameScene) {
        gameStage = new Stage();
        gameStage.setTitle(TITLE);
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
        gameStage.setScene(gameScene);
        menuStage.hide();
        gameStage.show();
        return gameStage;
    }

    /** Closes the game window and shows the menu again. */
    public void backToMenu() {
        if (gameStage != null) {
            gameStage.close();
        }
        menuStage.show();
    }
}
