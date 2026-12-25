package com.bonergi.frontend;

import com.badlogic.gdx.graphics.Color;

public class Item extends GameObject {
    private String itemType;
    private long scoreValue;

    public Item(float x, float y, String itemType) {
        this(x, y, 16, 16, 100f, itemType, 1000L);
    }

    public Item(float x, float y, float width, float height, float speed, String itemType) {
        this(x, y, width, height, speed, itemType, 1000L);
    }

    public Item(float x, float y, float width, float height, float speed, String itemType, long scoreValue) {
        super(x, y, width, height, speed, Color.WHITE);
        this.itemType = itemType;
        this.scoreValue = scoreValue;
    }

    // Overridden because dropped items automatically fall downward every frame in a shoot-'em-up,
    // unlike GameObject, Player, or Enemy at this stage.
    @Override
    public void update(float delta) {
        this.y -= speed * delta;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public long getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(long scoreValue) {
        this.scoreValue = scoreValue;
    }
}
