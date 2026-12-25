package com.bonergi.frontend.systems;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.bonergi.frontend.commands.Command;
import com.bonergi.frontend.commands.InputHandler;
import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.observers.GameObserver;
import com.bonergi.frontend.states.StageClearState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class StageFacade {
    private static final float PLAYFIELD_WIDTH = 416f;
    private static final float PLAYFIELD_HEIGHT = 464f;

    private final List<GameObject> entities = new ArrayList<>();
    private final BulletManager bulletManager = new BulletManager();
    private final CollisionReferee collisionReferee = new CollisionReferee();
    private final InputHandler inputHandler = new InputHandler();
    private final Player player;
    private LevelWaveManager waveManager;
    private int currentStage = 1;

    public StageFacade(GameObserver hud) {
        this.player = EntityFactory.createPlayer(200, 50, "Reimu Hakurei", 100, 0, 3);
        if (hud != null) {
            this.player.registerObserver(hud);
        }
        this.entities.add(player);
        this.bulletManager.setEntities(entities);
        this.inputHandler.setEntities(entities);
        this.waveManager = new LevelWaveManager(entities, bulletManager, player, 1);
    }

    public void startStage(int stageNumber, boolean keepProgress) {
        this.currentStage = (stageNumber == 2) ? 2 : 1;
        entities.clear();
        bulletManager.clearEnemyBullets();
        bulletManager.clearPlayerBullets();
        entities.add(player);
        if (!keepProgress) {
            player.resetGame();
        } else {
            player.setActive(true);
            player.setX(200f);
            player.setY(50f);
        }
        AudioManager.getInstance().playBgm(this.currentStage == 2 ? "bgm_stage2" : "bgm_stage1", true);
        waveManager = new LevelWaveManager(entities, bulletManager, player, this.currentStage);
    }

    public void update(float delta) {
        if (!isStageClear() && !isGameOver()) {
            List<Command> commands = inputHandler.handleInput(delta);
            for (Command command : commands) {
                command.execute(player, bulletManager);
            }
        }

        waveManager.update(delta);
        updateAndClean(entities, delta, PLAYFIELD_WIDTH, PLAYFIELD_HEIGHT);
        bulletManager.update(delta, PLAYFIELD_WIDTH, PLAYFIELD_HEIGHT);
        collisionReferee.resolveCollisions(player, entities, bulletManager);
    }

    public boolean isStageClear() {
        return waveManager != null && waveManager.getCurrentState() instanceof StageClearState;
    }

    public void restart() {
        startStage(currentStage, false);
    }

    public void render(SpriteBatch batch) {
        for (GameObject entity : entities) {
            if (!entity.isDestroyed()) {
                entity.render(batch);
            }
        }
        bulletManager.render(batch);
    }

    public void renderOverlay(ShapeRenderer shapeRenderer) {
        player.renderFocusIndicator(shapeRenderer);
    }

    public boolean isGameOver() { return player.isGameOver(); }
    public long getScore() { return player.getScore(); }
    public int getCurrentStage() { return currentStage; }
    public Boss getBoss() { return waveManager != null ? waveManager.getBoss() : null; }
    public String getActiveSpellName() { return waveManager != null ? waveManager.getActiveSpellName() : null; }

    public <T extends GameObject> void updateAndClean(List<T> list, float delta, float screenWidth, float screenHeight) {
        Iterator<T> iterator = list.iterator();
        while (iterator.hasNext()) {
            T entity = iterator.next();
            entity.update(delta);

            if (entity.isOffScreen(screenWidth, screenHeight) || entity.isDestroyed()) {
                iterator.remove();
            }
        }
    }
}
