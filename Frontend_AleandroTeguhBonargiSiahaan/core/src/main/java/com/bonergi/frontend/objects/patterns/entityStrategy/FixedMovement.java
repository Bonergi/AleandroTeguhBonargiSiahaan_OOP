package com.bonergi.frontend.objects.patterns.entityStrategy;

import com.bonergi.frontend.objects.GameObject;

public class FixedMovement implements EntityMovementPattern {
    @Override
    public void move(GameObject entity, float delta) {
        // Fixed position: no displacement applied to entity
    }
}
