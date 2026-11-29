package com.comp2042.model.coin;

import java.awt.Point;

/**
 * A coin on the board. Each kind of coin is a subclass that says how many points it is worth,
 * which sprite it uses and what it does when eaten ({@link #applyEffect}).
 * <p>
 * The original game decided what a coin did with a chain of
 * {@code coin.getClass().equals(...)} checks in the controller, so every new coin meant
 * editing that chain. Now a new coin is a new subclass plus one line in {@link CoinFactory}'s
 * spawn table (Open/Closed), and any coin can be used wherever a {@code Coin} is expected
 * (Liskov).
 */
public abstract class Coin {
    private final Point pos;

    /**
     * Places a coin; only subclasses create coins.
     *
     * @param pos the cell the coin sits on
     */
    protected Coin(Point pos) {
        this.pos = new Point(pos);
    }

    /**
     * Returns the coin's cell.
     *
     * @return a copy of the coin's cell
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Returns points added to the score when the coin is eaten.
     *
     * @return points added to the score when the coin is eaten
     */
    public abstract int getPoints();

    /**
     * Returns the name of this coin's sprite; the view loads {@code <name>.png}.
     *
     * @return the name of this coin's sprite; the view loads {@code <name>.png}
     */
    public abstract String spriteName();

    /**
     * Applies what eating this coin does. Every coin scores its points; power-up coins
     * override this and add their own effect.
     *
     * @param effects the game to apply the effect to
     */
    public void applyEffect(CoinEffects effects) {
        effects.addPoints(getPoints());
    }
}
