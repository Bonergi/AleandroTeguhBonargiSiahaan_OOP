package com.bonergi.frontend;

import com.badlogic.gdx.graphics.Color;

// GameObject -> Enemy -> Fairy/Boss forms multilevel inheritance (GameObject -> Enemy -> Fairy)
// combined with hierarchical inheritance (both Fairy and Boss extend Enemy).
public class Fairy extends Enemy {
    public Fairy(String name, int hp) {
        this(150, 380, name, hp);
    }

    public Fairy(float x, float y, String name, int hp) {
        super(x, y, 24, 24, Color.PINK, name, hp, 500L);
    }
}
