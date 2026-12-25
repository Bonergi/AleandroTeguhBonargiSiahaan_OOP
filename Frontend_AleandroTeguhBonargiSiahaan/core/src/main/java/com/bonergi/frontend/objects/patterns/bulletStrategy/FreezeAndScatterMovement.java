package com.bonergi.frontend.objects.patterns.bulletStrategy;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.bonergi.frontend.objects.bullets.Bullet;
import com.bonergi.frontend.systems.AssetManager;

/**
 * Stateless (Flyweight-safe) BulletMovementPattern for Cirno's Freeze Sign "Perfect Freeze":
 * 1. Bullets fly outward linearly until freezeTime.
 * 2. They freeze in mid-air and turn into bright white ice orbs until freezeTime + holdDuration.
 * 3. On thaw, each bullet scatters in a deterministic pseudo-random direction at scatterSpeed.
 */
public class FreezeAndScatterMovement implements BulletMovementPattern {
    private final float freezeTime;
    private final float holdDuration;
    private final float scatterSpeed;

    public FreezeAndScatterMovement(float freezeTime, float holdDuration, float scatterSpeed) {
        this.freezeTime = freezeTime;
        this.holdDuration = holdDuration;
        this.scatterSpeed = scatterSpeed;
    }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;

        float t = bullet.getStateTime();
        if (t < freezeTime) {
            // Phase 1: outward launch
        } else if (t < freezeTime + holdDuration) {
            if (t - delta < freezeTime) {
                bullet.setSpeed(0f);
                TextureRegion frozenSprite = AssetManager.getInstance().getTextureRegion("bullet_icicle_white");
                if (frozenSprite != null) {
                    bullet.setSprite(frozenSprite);
                }
            }
            return;
        } else if (t - delta < freezeTime + holdDuration) {
            // Phase 3: deterministic pseudo-random scatter derived from bullet state
            float seed = bullet.getX() * 12.9898f + bullet.getY() * 78.233f
                    + bullet.getVx() * 3.17f + bullet.getVy() * 7.53f;
            float hash = (float) Math.sin(seed) * 43758.5453f;
            float frac = hash - (float) Math.floor(hash);
            bullet.setAngle(frac * 360f);
            bullet.setSpeed(scatterSpeed);
        }

        float rad = (float) Math.toRadians(bullet.getAngle());
        bullet.setX(bullet.getX() + (float) Math.cos(rad) * bullet.getSpeed() * delta);
        bullet.setY(bullet.getY() + (float) Math.sin(rad) * bullet.getSpeed() * delta);
    }

    public float getFreezeTime() { return freezeTime; }
    public float getHoldDuration() { return holdDuration; }
    public float getScatterSpeed() { return scatterSpeed; }
}
