package com.bonergi.frontend.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.bonergi.frontend.objects.Collidable;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.patterns.ShootingPattern;
import com.bonergi.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.bonergi.frontend.systems.BulletManager;

public class Boss extends Enemy {
    private float collisionCooldown = 0f;
    private ShootingPattern shootingPattern = new SpreadShot(200f, 3, 30f);

    public Boss(String name, int hp) {
        this(380, 400, name, hp);
    }

    public Boss(float x, float y, String name, int hp) {
        super(x, y, 64, 64, Color.BLUE, name, hp, 5000L);
    }

    public void shootBullet(BulletManager bulletManager) {
        if (bulletManager != null && shootingPattern != null && !isDestroyed()) {
            shootingPattern.execute(x + width / 2f - 8f, y, bulletManager, false);
        }
    }

    public ShootingPattern getShootingPattern() {
        return shootingPattern;
    }

    public void setShootingPattern(ShootingPattern shootingPattern) {
        this.shootingPattern = shootingPattern;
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
}
