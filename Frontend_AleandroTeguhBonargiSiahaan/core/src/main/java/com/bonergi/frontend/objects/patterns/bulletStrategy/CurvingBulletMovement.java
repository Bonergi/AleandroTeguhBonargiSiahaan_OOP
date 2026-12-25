package com.bonergi.frontend.objects.patterns.bulletStrategy;

import com.bonergi.frontend.objects.bullets.Bullet;

/**
 * Stateless BulletMovementPattern that smoothly curves a bullet's trajectory angle
 * for curveDuration seconds (used for Cirno's Ice Sign "Icicle Fall").
 */
public class CurvingBulletMovement implements BulletMovementPattern {
    private final float angularVelocityDeg;
    private final float curveDuration;

    public CurvingBulletMovement(float angularVelocityDeg, float curveDuration) {
        this.angularVelocityDeg = angularVelocityDeg;
        this.curveDuration = curveDuration;
    }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;

        if (bullet.getStateTime() <= curveDuration) {
            bullet.setAngle(bullet.getAngle() + angularVelocityDeg * delta);
        }

        float rad = (float) Math.toRadians(bullet.getAngle());
        bullet.setX(bullet.getX() + (float) Math.cos(rad) * bullet.getSpeed() * delta);
        bullet.setY(bullet.getY() + (float) Math.sin(rad) * bullet.getSpeed() * delta);
    }

    public float getAngularVelocityDeg() { return angularVelocityDeg; }
    public float getCurveDuration() { return curveDuration; }
}
