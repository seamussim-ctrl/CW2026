package com.comp2042.app;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the game: JavaFX calls {@link #start} with the main window, which shows the menu. */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        new ViewManager(primaryStage).showMainMenu();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
