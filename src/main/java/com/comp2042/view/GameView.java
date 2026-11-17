package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.GameState;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

/**
 * Draws a {@link GameSession}: the board, coin, snake and obstacles on a canvas, with the
 * score and a GAME OVER / YOU WON! message on top. Builds its own pane, so other classes
 * only see {@link #getRoot()} instead of reaching into public canvas and label fields.
 */
public class GameView {

    private static final Color BACKGROUND_COLOR = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;
    private static final String CSS = "resources/views/styling.css";

    private final Game game;
    private final double initX;
    private final double initY;
    private final Canvas gridCanvas;
    private final GraphicsContext gc;
    private final Label gameOverLabel;
    private final Label gameWonLabel;
    private final Label scoreLabel;
    private final StackPane root;
    private final SpriteRenderer sprites = new SpriteRenderer();

    private double fullScale = 1;
    private boolean fullsize = false;

    /**
     * Builds the canvas and labels for a board.
     *
     * @param game the board size and cell size to draw at
     */
    public GameView(Game game) {
        this.game = game;
        initX = game.getWidth() * game.getMultiplier();
        initY = game.getHeight() * game.getMultiplier();
        gridCanvas = new Canvas(initX, initY);
        gc = gridCanvas.getGraphicsContext2D();

        gameOverLabel = label("GAME OVER", "gameOverLabel");
        gameWonLabel = label("YOU WON!", "gameWonLabel");
        scoreLabel = label("Score: 0", "scoreLabel");
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);

        root = new StackPane(gridCanvas, gameOverLabel, gameWonLabel, scoreLabel);
        root.setPadding(new Insets(20));
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
    }

    private static Label label(String text, String id) {
        Label label = new Label(text);
        label.setId(id);
        label.getStylesheets().add(CSS);
        label.setVisible(false);
        return label;
    }

    /** @return the pane holding the canvas and labels, to put in a Scene */
    public Parent getRoot() {
        return root;
    }

    /** @return the width of the board in pixels when windowed */
    public double getWidth() {
        return initX;
    }

    /** @return the height of the board in pixels when windowed */
    public double getHeight() {
        return initY;
    }

    /**
     * Draws the round as it is now, with the message that matches its state.
     *
     * @param session the round to draw
     */
    public void render(GameSession session) {
        drawBoard(session.getCoin(), session.getSnake(), session.getObstacle());
        gameOverLabel.setVisible(session.getState() == GameState.OVER);
        gameWonLabel.setVisible(session.getState() == GameState.WON);
        scoreLabel.setText("Score: " + game.getScorePoints());
    }

    /**
     * Switches the window to fullscreen (scaling the board up to fit the screen) or back.
     *
     * @param fullScreen true for fullscreen
     * @param stage      the game window
     */
    public void setFullscreen(boolean fullScreen, Stage stage) {
        stage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(xScaling, yScaling);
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
        String messageSize = fullScreen ? "-fx-font-size: 50;" : "-fx-font-size: 15;";
        gameOverLabel.setStyle(messageSize);
        gameWonLabel.setStyle(messageSize);
        scoreLabel.setStyle(fullScreen ? "-fx-font-size: 35;" : "-fx-font-size: 15;");
    }

    private void drawBoard(Coin coin, Snake snek, Obstacle obstacle) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(sprites.coin(coin.spriteName()), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        drawSnake(snek);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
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
}
