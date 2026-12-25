package com.bonergi.frontend.states;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.bonergi.frontend.objects.patterns.entityStrategy.FixedMovement;
import com.bonergi.frontend.systems.BulletManager;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public abstract class NonSpellState implements WaveState {
    private static final float TEST_TIMEOUT_SECONDS = 4f;
    private static final float GLIDE_DISTANCE = 90f;
    private static final float GLIDE_SECONDS = 1f;

    private final Random random = new Random();
    private List<Supplier<Attack>> attacks;
    private Attack currentAttack;
    private int currentIndex;
    private float phaseTimer = 0f;

    protected abstract String getPhaseName();
    protected abstract int getPhaseLife();
    protected abstract int getLifeThreshold();
    protected abstract List<Supplier<Attack>> createAttacks(GameObject player);
    protected abstract float getTimeoutSeconds();
    protected abstract WaveState createNextState();

    protected String getBossName() { return "Rumia"; }
    protected String getBossAnimKey() { return "boss_idle"; }
    protected float getSpawnX() { return 320f; }
    protected float getSpawnY() { return 464f; }
    protected float getIntroSeconds() { return 0f; }
    protected boolean isCollidableDuringIntro() { return true; }
    protected EntityMovementPattern createIntroMovement(Boss boss) { return new FixedMovement(); }
    protected void onPhaseEnd(LevelWaveManager manager, Boss boss) {}

    @Override
    public void onEnter(LevelWaveManager manager) {
        manager.setActiveSpellName(null);
        Boss boss = manager.getBoss();
        if (boss == null || boss.isDestroyed()) {
            boss = manager.spawnBoss(getSpawnX(), getSpawnY(), getBossName(), getPhaseLife(), getBossAnimKey());
        }
        boss.setLife(getPhaseLife());
        boss.setSurvivesAtZeroHp(true);

        if (getIntroSeconds() > 0f) {
            boss.setDamageable(false);
            boss.setCollidable(isCollidableDuringIntro());
            boss.setMovementPattern(createIntroMovement(boss));
        } else {
            boss.setDamageable(true);
            boss.setCollidable(true);
            boss.setMovementPattern(BossGlide.random(boss, GLIDE_DISTANCE, GLIDE_SECONDS, random));
        }

        attacks = createAttacks(manager.getPlayer());
        currentAttack = null;
        System.out.println("[" + getClass().getSimpleName() + "] Entering: " + getPhaseName());
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        phaseTimer += delta;
        Boss boss = manager.getBoss();
        BulletManager bulletManager = manager.getBulletManager();

        if (boss != null && !boss.isDestroyed() && phaseTimer >= getIntroSeconds()) {
            if (currentAttack == null) {
                boss.setCollidable(true);
                boss.setDamageable(true);
                startAttack(boss, 0);
            }
            currentAttack.update(boss, bulletManager, delta);
            if (currentAttack.isFinished()) {
                startAttack(boss, pickAnotherAttack());
            }
        }

        float timeout = (manager.getPlayer() == null) ? TEST_TIMEOUT_SECONDS : getTimeoutSeconds();
        boolean hpCutoffReached = (boss != null && boss.getHp() < getLifeThreshold());
        if (hpCutoffReached || phaseTimer >= timeout) {
            if (boss != null) {
                boss.setHp(getLifeThreshold());
            }
            if (bulletManager != null) {
                bulletManager.clearEnemyBullets();
            }
            onPhaseEnd(manager, boss);
            WaveState next = createNextState();
            manager.setState(next);
        }
    }

    private void startAttack(Boss boss, int index) {
        currentIndex = index;
        currentAttack = attacks.get(index).get();
        boss.setMovementPattern(BossGlide.random(boss, GLIDE_DISTANCE, GLIDE_SECONDS, random));
    }

    private int pickAnotherAttack() {
        if (attacks.size() <= 1) return 0;
        int next = random.nextInt(attacks.size() - 1);
        return (next >= currentIndex) ? next + 1 : next;
    }
}
