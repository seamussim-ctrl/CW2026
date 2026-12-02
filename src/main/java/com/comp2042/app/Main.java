package com.comp2042.app;

import com.comp2042.view.PixelFonts;
import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the game: JavaFX calls {@link #start} with the main window, which shows the menu. */
public class Main extends Application {

    /** Creates the application; JavaFX calls this before {@link #start}. */
    public Main() {
    }

    /**
     * Loads the pixel fonts, then shows the main menu in the window JavaFX gives the application.
     *
     * @param primaryStage the application's first window
     */
    @Override
    public void start(Stage primaryStage) {
        PixelFonts.load();
        new ViewManager(primaryStage).showMainMenu();
    }

    /**
     * Launches the game.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
