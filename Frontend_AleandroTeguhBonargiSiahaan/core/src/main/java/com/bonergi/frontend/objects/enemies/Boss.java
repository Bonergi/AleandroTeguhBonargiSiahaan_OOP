package com.bonergi.frontend.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.bonergi.frontend.objects.Collidable;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.patterns.entityStrategy.FixedMovement;
import com.bonergi.frontend.objects.patterns.shootingStrategy.SpreadShot;

public class Boss extends Enemy {
    private float collisionCooldown = 0f;
    private boolean survivesAtZeroHp = false;

    public Boss(String name, int hp) {
        super(380, 400, 64, 64, Color.BLUE, name, hp, 5000L);
        setShotHitboxSize(48f, 56f);
        setShootingPattern(new SpreadShot(200f, 3, 30f));
        setMovementPattern(new FixedMovement());
    }

    public Boss(float x, float y, String name, int hp) {
        super(x, y, 64, 64, Color.BLUE, name, hp, 5000L);
        setShotHitboxSize(48f, 56f);
        setShootingPattern(new SpreadShot(200f, 3, 30f));
        setMovementPattern(new FixedMovement());
    }

    public void setLife(int life) {
        this.hp = Math.max(0, life);
        this.maxHp = this.hp;
    }

    @Override
    public boolean takeDamage(int damage) {
        if (!damageable) {
            return false;
        }
        if (!survivesAtZeroHp) {
            return super.takeDamage(damage);
        }
        this.hp = Math.max(0, this.hp - damage);
        System.out.println(name + " took " + damage + " damage! HP: " + this.hp + "/" + this.maxHp);
        return false;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        collisionCooldown = Math.max(0f, collisionCooldown - delta);
    }

    @Override
    public void onCollision(Collidable other) {
        if (other instanceof Player && collisionCooldown <= 0f) {
            System.out.println("Player touches boss");
            collisionCooldown = 1.0f;
        }
    }

    public boolean isSurvivesAtZeroHp() { return survivesAtZeroHp; }
    public void setSurvivesAtZeroHp(boolean survivesAtZeroHp) { this.survivesAtZeroHp = survivesAtZeroHp; }
}
