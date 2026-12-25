package com.bonergi.frontend.objects.items;

import com.badlogic.gdx.graphics.Color;
import com.bonergi.frontend.objects.Collidable;
import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.Player;

public class Item extends GameObject {
    private String itemType;
    private ItemType itemTypeEnum;
    private long scoreValue;
    private boolean collected = false;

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

    public Item(float x, float y, ItemType itemTypeEnum) {
        this(x, y, 16, 16, 100f, itemTypeEnum, itemTypeEnum.getScoreValue());
    }

    public Item(float x, float y, float width, float height, float speed, ItemType itemTypeEnum, long scoreValue) {
        super(x, y, width, height, speed, Color.WHITE);
        this.itemTypeEnum = itemTypeEnum;
        this.itemType = itemTypeEnum.name();
        this.scoreValue = scoreValue;
    }

    @Override
    public void update(float delta) {
        this.y -= speed * delta;
    }

    @Override
    public void onCollision(Collidable other) {
        if (other instanceof Player) {
            // Item pickup is handled on the Player side via collectItem()
        }
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public ItemType getItemTypeEnum() {
        return itemTypeEnum;
    }

    public long getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(long scoreValue) {
        this.scoreValue = scoreValue;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }
}
