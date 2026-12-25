package com.bonergi.frontend.objects.patterns.entityStrategy;

import com.bonergi.frontend.objects.GameObject;

public interface EntityMovementPattern {
    void move(GameObject entity, float delta);
}
