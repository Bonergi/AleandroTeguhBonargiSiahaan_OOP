package com.bonergi.frontend.systems;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.enemies.Fairy;
import com.bonergi.frontend.objects.items.Item;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.states.FairyWaveState;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.states.stage2.Stage2FairyWave1State;

import java.util.ArrayList;
import java.util.List;

public class LevelWaveManager {
    private List<GameObject> entities;
    private BulletManager bulletManager;
    private Player player;
    private Boss boss;
    private Fairy fairy;
    private List<Fairy> fairies = new ArrayList<>();
    private WaveState currentState;
    private int currentStage = 1;
    private String activeSpellName = null;

    public LevelWaveManager(List<GameObject> entities, BulletManager bulletManager, Player player) {
        this(entities, bulletManager, player, 1);
    }

    public LevelWaveManager(List<GameObject> entities, BulletManager bulletManager, Player player, int startStage) {
        this.entities = entities;
        this.bulletManager = bulletManager;
        this.player = player;
        this.currentStage = startStage;
        setState(startStage == 2 ? new Stage2FairyWave1State() : new FairyWaveState());
    }

    public LevelWaveManager(List<GameObject> entities, BulletManager bulletManager, Boss boss, Fairy fairy) {
        this.entities = entities;
        this.bulletManager = bulletManager;
        this.boss = boss;
        this.fairy = fairy;
        if (fairy != null) {
            fairies.add(fairy);
        }
        setState(new FairyWaveState());
    }

    public void setState(WaveState newState) {
        this.currentState = newState;
        if (this.currentState != null) {
            this.currentState.onEnter(this);
        }
    }

    public void update(float delta) {
        if (currentState != null) {
            currentState.update(this, delta);
        }
    }

    public Fairy spawnFairy(float x, float y, String name, int hp) {
        Fairy f = EntityFactory.createFairy(x, y, name, hp, "fairy_idle_blue");
        if (entities != null && !entities.contains(f)) {
            entities.add(f);
        }
        if (!fairies.contains(f)) {
            fairies.add(f);
        }
        this.fairy = f;
        return f;
    }

    public Boss spawnBoss(float x, float y, String name, int hp) {
        return spawnBoss(x, y, name, hp, "boss_idle");
    }

    public Boss spawnBoss(float x, float y, String name, int hp, String animKey) {
        Boss b = EntityFactory.createBoss(x, y, name, hp, animKey);
        if (entities != null && !entities.contains(b)) {
            entities.add(b);
        }
        this.boss = b;
        return b;
    }

    public Item spawnItem(float x, float y, ItemType type) {
        Item item = EntityFactory.createItem(x, y, type);
        if (entities != null && !entities.contains(item)) {
            entities.add(item);
        }
        return item;
    }

    public boolean areAllFairiesDefeated() {
        if (fairies == null || fairies.isEmpty()) return true;
        for (Fairy f : fairies) {
            if (f != null && !f.isDestroyed()) {
                return false;
            }
        }
        return true;
    }

    public List<GameObject> getEntities() { return entities; }
    public BulletManager getBulletManager() { return bulletManager; }
    public Player getPlayer() { return player; }
    public Boss getBoss() { return boss; }
    public Fairy getFairy() { return fairy; }
    public List<Fairy> getFairies() { return fairies; }
    public WaveState getCurrentState() { return currentState; }
    public int getCurrentStage() { return currentStage; }
    public String getActiveSpellName() { return activeSpellName; }
    public void setActiveSpellName(String activeSpellName) { this.activeSpellName = activeSpellName; }
}
