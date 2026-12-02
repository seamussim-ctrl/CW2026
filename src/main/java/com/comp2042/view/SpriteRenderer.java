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

    /** Sprite for the head (faces up when unrotated). */
    final Image head = load("snakehead");
    /** Sprite for a straight body part. */
    final Image body = load("snakebody");
    /** Sprite for a bend. */
    final Image turn = load("snaketurnleft");
    /** Sprite for the tail. */
    final Image tail = load("snaketail");

    /** Every coin's {@code spriteName()}, loaded up front. */
    private static final String[] COIN_SPRITES = {"goldcoin", "silvercoin", "bluecoin", "redcoin", "rainbowcoin"};

    private final Map<String, Image> coins = new HashMap<>();

    /**
     * Loads the snake and coin sprites. Coins used to be loaded the first time one appeared,
     * which read and decoded a PNG in the middle of a frame and made the game stutter.
     */
    SpriteRenderer() {
        for (String name : COIN_SPRITES) {
            coins.put(name, load(name));
        }
    }

    /**
     * Loads one sprite from the sprite folder.
     *
     * @param name the file name without ".png"
     * @return the image
     */
    private static Image load(String name) {
        return new Image(SPRITE_FOLDER + name + ".png");
    }

    /**
     * Gets a coin's image (loaded up front; any other name is loaded the first time it is needed).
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
