package com.bonergi.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.List;

public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;

    private Player player;
    private Fairy fairy;
    private Boss boss;
    private Item powerItem;
    private Item pointItem;
    private List<GameObject> gameObjects;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        gameObjects = new ArrayList<>();

        // Instantiate Player (Red square) at (280, 40)
        player = new Player(280, 40, "Reimu Hakurei", 100, 15, 3);

        // Instantiate Fairy (Pink square) at (150, 380)
        fairy = new Fairy(150, 380, "Stage 1 Fairy", 20);

        // Instantiate Boss (Blue square) at (380, 400)
        boss = new Boss(380, 400, "Cirno (Stage 2 Boss)", 150);

        // Instantiate Items (White squares) with downward speeds
        powerItem = new Item(200, 450, 16, 16, 80f, "Power Item", 500L);
        pointItem = new Item(320, 480, 12, 12, 120f, "Point Item", 1000L);

        // Add all entities into the gameObjects list polymorphically
        gameObjects.add(player);
        gameObjects.add(fairy);
        gameObjects.add(boss);
        gameObjects.add(powerItem);
        gameObjects.add(pointItem);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // 1. Polymorphic Update Loop: Items move downward automatically via Item.update(delta)
        for (GameObject obj : gameObjects) {
            obj.update(delta);
        }

        // 2. Clear Screen
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);

        // 3. Polymorphic Render Loop: Draw hitboxes with ShapeRenderer
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (GameObject obj : gameObjects) {
            obj.render(shapeRenderer);
        }
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}
