package com.bonergi.frontend.objects.patterns.bulletStrategy;

import com.bonergi.frontend.objects.bullets.Bullet;

public interface BulletMovementPattern {
    void move(Bullet bullet, float delta);
}
