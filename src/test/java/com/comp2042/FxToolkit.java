package com.comp2042;

import javafx.application.Platform;

/**
 * Starts the JavaFX toolkit once per test run. {@link Snake} and {@link Coin} create
 * JavaFX images when they are built, and that needs the toolkit running.
 */
public final class FxToolkit {

    private static boolean started = false;

    private FxToolkit() {
    }

    /** Starts the toolkit if it is not running yet; safe to call from every test class. */
    public static synchronized void start() {
        if (started) {
            return;
        }
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyRunning) {
            // another test class started it first
        }
        Platform.setImplicitExit(false);
        started = true;
    }
}
