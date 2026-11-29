package com.comp2042.model.coin;

import java.awt.Point;

/** Worth 15 points instead of 5. */
public class GoldCoin extends Coin {

    /**
     * Places a gold coin.
     *
     * @param pos the cell the coin sits on
     */
    public GoldCoin(Point pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 15;
    }

    @Override
    public String spriteName() {
        return "goldcoin";
    }
}
