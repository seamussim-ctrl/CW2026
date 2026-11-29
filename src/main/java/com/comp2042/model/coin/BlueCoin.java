package com.comp2042.model.coin;

import java.awt.Point;

/** 5 points, and the snake can pass through the walls until the next coin. */
public class BlueCoin extends Coin {

    /**
     * Places a blue coin.
     *
     * @param pos the cell the coin sits on
     */
    public BlueCoin(Point pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String spriteName() {
        return "bluecoin";
    }

    @Override
    public void applyEffect(CoinEffects effects) {
        super.applyEffect(effects);
        effects.letSnakeWrap();
    }
}
