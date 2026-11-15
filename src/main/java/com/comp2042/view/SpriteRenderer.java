package com.comp2042.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

/**
 * Loads the game's sprite images once and draws them rotated into a cell.
 * <p>
 * The images used to be fields of {@code Snake} and every coin class, which made the model
 * depend on JavaFX (so even model tests had to start the JavaFX toolkit). Keeping them here
 * gives each class one job: the model holds the game state, this class draws it.
 */
class SpriteRenderer {

    private static final String SPRITE_FOLDER = "resources/views/res/";

    final Image head = load("snakehead");
    final Image body = load("snakebody");
    final Image turn = load("snaketurnleft");
    final Image tail = load("snaketail");

    private final Map<String, Image> coins = new HashMap<>();

    private static Image load(String name) {
        return new Image(SPRITE_FOLDER + name + ".png");
    }

    /**
     * Gets a coin's image, loading it the first time it is needed.
     *
     * @param spriteName the coin's {@code spriteName()}, e.g. "goldcoin"
     * @return the image
     */
    Image coin(String spriteName) {
        return coins.computeIfAbsent(spriteName, SpriteRenderer::load);
    }

    /**
     * Draws an image filling a square, rotated clockwise about the square's centre.
     *
     * @param gc      where to draw
     * @param image   the sprite
     * @param x       left edge of the square in pixels
     * @param y       top edge of the square in pixels
     * @param size    side of the square in pixels
     * @param degrees clockwise rotation
     */
    void drawRotated(GraphicsContext gc, Image image, double x, double y, double size, int degrees) {
        gc.save();
        gc.translate(x + size / 2, y + size / 2);
        gc.rotate(degrees);
        gc.drawImage(image, -size / 2, -size / 2, size, size);
        gc.restore();
    }
}
