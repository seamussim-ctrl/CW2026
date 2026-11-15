package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private final SpriteRenderer sprites = new SpriteRenderer();

    private static final Color BACKGROUND_COLOR = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;

    public GameView(Game game) {
        this.game = game;
    }

    public void makeScene(Scene scene, Snake snek, Coin coin) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snek, obstacle, gc, false, 0);
    }

    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle, GraphicsContext gc, boolean a, int b) {
        drawGrid(coin, snek, gc);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(sprites.coin(coin.spriteName()), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        drawSnake(snek);
    }

    /**
     * Where a cell starts on the canvas, in pixels.
     *
     * @param cell       the cell's column (or row)
     * @param multiplier cell size in pixels at normal scale
     * @param scale      the fullscreen scale (1 when windowed)
     * @return the pixel position of the cell's left (or top) edge
     */
    static double cellOrigin(int cell, double multiplier, double scale) {
        return cell * multiplier * scale;
    }

    /**
     * How big a snake sprite is drawn, in pixels.
     *
     * @param multiplier cell size in pixels at normal scale
     * @param scale      the fullscreen scale (1 when windowed)
     * @return the sprite's width and height
     */
    static double spriteSize(double multiplier, double scale) {
        return multiplier * scale;
    }

    /**
     * Draws the tail, body parts and head. Each part's sprite and rotation come from the cells
     * on either side of it ({@link SnakeShape}), so nothing about past turns is stored.
     */
    private void drawSnake(Snake snek) {
        int w = game.getWidth();
        int h = game.getHeight();
        List<Point> parts = snek.getBody();
        parts.add(snek.getHead()); // tail first, head last

        for (int i = 0; i < parts.size() - 1; i++) {
            Point part = parts.get(i);
            Point towardHead = parts.get(i + 1);
            if (i == 0) {
                drawPart(sprites.tail, part, SnakeShape.tailAngle(part, towardHead, w, h));
            } else {
                Point towardTail = parts.get(i - 1);
                if (SnakeShape.isTurn(towardTail, part, towardHead, w, h)) {
                    drawPart(sprites.turn, part, SnakeShape.turnAngle(towardTail, part, towardHead, w, h));
                } else {
                    drawPart(sprites.body, part, SnakeShape.bodyAngle(towardTail, part, w, h));
                }
            }
        }
        drawPart(sprites.head, snek.getHead(), snek.getHeading().degrees());
    }

    private void drawPart(Image image, Point cell, int degrees) {
        double size = spriteSize(game.getMultiplier(), fullScale);
        sprites.drawRotated(gc, image,
                cellOrigin(cell.x, game.getMultiplier(), fullScale),
                cellOrigin(cell.y, game.getMultiplier(), fullScale),
                size, degrees);
    }

    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }

}
