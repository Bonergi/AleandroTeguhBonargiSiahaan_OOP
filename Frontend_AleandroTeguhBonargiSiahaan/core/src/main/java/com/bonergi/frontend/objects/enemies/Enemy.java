package com.bonergi.frontend.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.systems.AudioManager;

public class Enemy extends GameObject {
    protected String name;
    protected int hp;
    protected int maxHp;
    protected long scoreValue;

    public Enemy(String name, int hp) {
        this(200, 380, 24, 24, Color.PINK, name, hp, 100L);
    }

    public Enemy(float x, float y, float width, float height, Color color, String name, int hp, long scoreValue) {
        super(x, y, width, height, 0, color);
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    public boolean takeDamage(int damage) {
        boolean wasAlive = isAlive();
        setHp(getHp() - damage);
        System.out.println(getName() + " took " + damage + " damage! HP: " + getHp() + "/" + getMaxHp());
        if (wasAlive && getHp() == 0) {
            System.out.println(getName() + " was defeated!");
            AudioManager.getInstance().playSfx("sfx_enemy_death", 0.6f);
            destroy();
            return true;
        }
        return false;
    }

    public void attack(Player player, int damage) {
        System.out.println(getName() + " unleashes bullet barrage on " + player.getName() + "!");
        player.takeDamage(damage);
    }

    public boolean isAlive() {
        return getHp() > 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }

    public int getMaxHp() {
        return maxHp;
    }

    public long getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(long scoreValue) {
        this.scoreValue = scoreValue;
    }
}
