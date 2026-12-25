package com.bonergi.frontend.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.bonergi.frontend.objects.Collidable;
import com.bonergi.frontend.objects.Player;

public class Fairy extends Enemy {
    private float collisionCooldown = 0f;

    public Fairy(String name, int hp) {
        this(150, 380, name, hp);
    }

    public Fairy(float x, float y, String name, int hp) {
        super(x, y, 24, 24, Color.PINK, name, hp, 500L);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        collisionCooldown = Math.max(0f, collisionCooldown - delta);
    }

    @Override
    public void onCollision(Collidable other) {
        if (other instanceof Player && collisionCooldown <= 0f) {
            System.out.println("Player touches fairy");
            collisionCooldown = 1.0f;
        }
    }
}
