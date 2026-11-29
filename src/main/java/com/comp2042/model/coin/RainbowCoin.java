package com.comp2042.model.coin;

import java.awt.Point;

/** 5 points, and the snake speeds up until the next coin. */
public class RainbowCoin extends Coin {

    /** Moves per second added to the snake's speed. */
    public static final double SPEED_BONUS = 5;

    /**
     * Places a rainbow coin.
     *
     * @param pos the cell the coin sits on
     */
    public RainbowCoin(Point pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String spriteName() {
        return "rainbowcoin";
    }

    @Override
    public void applyEffect(CoinEffects effects) {
        super.applyEffect(effects);
        effects.boostSpeed(SPEED_BONUS);
    }
}
