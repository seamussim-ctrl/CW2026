package com.comp2042.model.coin;

import java.awt.Point;

/** The ordinary coin: 5 points, no effect. */
public class RedCoin extends Coin {

    public RedCoin(Point pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String spriteName() {
        return "redcoin";
    }
}
