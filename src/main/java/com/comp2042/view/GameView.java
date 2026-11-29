package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.GameState;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.level.Level;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.List;

/**
 * Draws a {@link GameSession}: the board, coin, snake and obstacles on a canvas, messages
 * (GAME OVER, YOU WON!, PAUSED) on top of it, and the score in a bar underneath. Builds its own pane, so other classes
 * only see {@link #getRoot()} instead of reaching into public canvas and label fields.
 */
public class GameView {

    private static final Color BACKGROUND_COLOR = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;
    /** Level walls use the menu buttons' colour, so they look different from silver-coin obstacles. */
    private static final Color WALL_COLOR = Color.web("55554b");
    private static final String CSS = "resources/views/styling.css";
    /** Height of the bar under the board that shows the score. */
    private static final double STATUS_BAR_HEIGHT = 30;

    private final Game game;
    private final double initX;
    private final double initY;
    private final Canvas gridCanvas;
    private final GraphicsContext gc;
    private final Label gameOverLabel;
    private final Label gameWonLabel;
    private final Label scoreLabel;
    private final Label readyLabel;
    private final Label pausedLabel;
    private boolean muted = false;
    private final VBox root;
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
        initX = game.getWidth() * game.getCellSize();
        initY = game.getHeight() * game.getCellSize();
        gridCanvas = new Canvas(initX, initY);
        gc = gridCanvas.getGraphicsContext2D();

        gameOverLabel = label("GAME OVER", "gameOverLabel");
        gameWonLabel = label("YOU WON!", "gameWonLabel");
        scoreLabel = label("Score: 0", "scoreLabel");
        scoreLabel.setVisible(true);
        readyLabel = label("", "readyLabel");
        pausedLabel = label("PAUSED\nP to carry on", "pausedLabel");

        // messages float over the board; the score has its own bar below it so it never hides a coin
        StackPane board = new StackPane(gridCanvas, gameOverLabel, gameWonLabel, readyLabel, pausedLabel);
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(readyLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(pausedLabel, Pos.CENTER);
        StackPane.setMargin(gameOverLabel, new Insets(20, 0, 0, 0));
        StackPane.setMargin(gameWonLabel, new Insets(20, 0, 0, 0));
        StackPane.setMargin(readyLabel, new Insets(10, 0, 0, 0));

        StackPane statusBar = new StackPane(scoreLabel);
        statusBar.setId("statusBar");
        statusBar.getStylesheets().add(CSS);
        statusBar.setMinHeight(STATUS_BAR_HEIGHT);
        statusBar.setPrefHeight(STATUS_BAR_HEIGHT);
        statusBar.setMaxHeight(STATUS_BAR_HEIGHT);

        root = new VBox(board, statusBar);
        root.setAlignment(Pos.CENTER);
        root.setId("gameRoot");
        root.getStylesheets().add(CSS);
    }

    /**
     * Makes a hidden message label styled by the stylesheet.
     *
     * @param text the label's text
     * @param id   its CSS id
     * @return the label
     */
    private static Label label(String text, String id) {
        Label label = new Label(text);
        label.setId(id);
        label.getStylesheets().add(CSS);
        label.setVisible(false);
        label.setTextAlignment(TextAlignment.CENTER);
        return label;
    }

    /**
     * Returns the pane holding the canvas and labels, to put in a Scene.
     *
     * @return the pane holding the canvas and labels, to put in a Scene
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Returns the width of the board in pixels when windowed.
     *
     * @return the width of the board in pixels when windowed
     */
    public double getWidth() {
        return initX;
    }

    /**
     * Returns the height of the board plus the score bar in pixels when windowed.
     *
     * @return the height of the board plus the score bar in pixels when windowed
     */
    public double getHeight() {
        return initY + STATUS_BAR_HEIGHT;
    }

    /**
     * Sets the line under GAME OVER / YOU WON!: the best score, or "New best!".
     *
     * @param best    the best score for this kind of game
     * @param newBest true if this game just set it
     */
    public void showBest(int best, boolean newBest) {
        String line = newBest ? "New best: " + best + "!" : "Best: " + best;
        gameOverLabel.setText("GAME OVER\n" + line);
        gameWonLabel.setText("YOU WON!\n" + line);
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
        scoreLabel.setText(statusText(session) + (muted ? "   Sound off" : ""));
        readyLabel.setText(readyText(session));
        readyLabel.setVisible(session.getState() == GameState.READY);
        pausedLabel.setVisible(session.getState() == GameState.PAUSED);
    }

    /**
     * Shows or hides "Sound off" in the score bar.
     *
     * @param muted true to show in the score bar that the sound is off
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /**
     * The line under the board: the score, plus the level's progress on a campaign level.
     *
     * @param session the game
     * @return e.g. "Score: 35" or "Score: 35   Box 3/8"
     */
    static String statusText(GameSession session) {
        String score = "Score: " + session.getGame().getScorePoints() + (session.isFlipOnEat() ? "  Flip" : "");
        Level level = session.getLevel();
        if (level.isEndless()) {
            return score;
        }
        return score + "   " + level.name() + " " + session.getCoinsThisLevel() + "/" + level.target();
    }

    /**
     * The message shown while the game waits for the first arrow key.
     *
     * @param session the game
     * @return e.g. "Pillars - press an arrow key"
     */
    static String readyText(GameSession session) {
        if (session.getLevel().isEndless()) {
            return "Press an arrow key";
        }
        return session.getLevel().name() + " - press an arrow key";
    }

    /**
     * Switches the window to fullscreen (scaling the board up to fit the screen) or back.
     *
     * @param fullScreen true for fullscreen
     * @param stage      the game window
     */
    public void setFullscreen(boolean fullScreen, Stage stage) {
        stage.setFullScreen(fullScreen);

        double xScaling = (Screen.getPrimary().getVisualBounds().getHeight() - STATUS_BAR_HEIGHT) / initY;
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
        scoreLabel.setStyle(fullScreen ? "-fx-font-size: 20;" : "");
    }

    /**
     * Clears the canvas and draws the coin, the snake, then the walls and obstacles.
     *
     * @param coin     the coin
     * @param snake    the snake
     * @param obstacle the walls and obstacles
     */
    private void drawBoard(Coin coin, Snake snake, Obstacle obstacle) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(sprites.coin(coin.spriteName()), (coin.getPos().x * game.getCellSize()) * fullScale, (coin.getPos().y * game.getCellSize()) * fullScale, game.getCellSize() * fullScale - 3 * fullScale, game.getCellSize() * fullScale - 3 * fullScale);

        drawSnake(snake);

        for (Point point : obstacle.getObstacles()) {
            gc.setFill(obstacle.isWall(point) ? WALL_COLOR : OBSTACLE_COLOR);
            gc.fillRect(point.x * game.getCellSize() * fullScale, point.y * game.getCellSize() * fullScale, game.getCellSize() * fullScale, game.getCellSize() * fullScale);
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
     *
     * @param snake the snake to draw
     */
    private void drawSnake(Snake snake) {
        int w = game.getWidth();
        int h = game.getHeight();
        List<Point> parts = snake.getBody();
        parts.add(snake.getHead()); // tail first, head last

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
        drawPart(sprites.head, snake.getHead(), snake.getHeading().degrees());
    }

    /**
     * Draws one snake sprite into a cell.
     *
     * @param image   the sprite
     * @param cell    the cell
     * @param degrees clockwise rotation
     */
    private void drawPart(Image image, Point cell, int degrees) {
        double size = spriteSize(game.getCellSize(), fullScale);
        sprites.drawRotated(gc, image,
                cellOrigin(cell.x, game.getCellSize(), fullScale),
                cellOrigin(cell.y, game.getCellSize(), fullScale),
                size, degrees);
    }
}
