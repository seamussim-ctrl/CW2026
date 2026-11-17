package com.comp2042.model.coin;

import java.awt.Point;

/** 5 points, and a batch of obstacles appears on the board. */
public class SilverCoin extends Coin {

    public SilverCoin(Point pos) {
        super(pos);
    }

    @Override
    public int getPoints() {
        return 5;
    }

    @Override
    public String spriteName() {
        return "silvercoin";
    }

    @Override
    public void applyEffect(CoinEffects effects) {
        super.applyEffect(effects);
        effects.addObstacles();
    }
}
