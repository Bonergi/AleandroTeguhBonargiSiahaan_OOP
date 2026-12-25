package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.bonergi.frontend.states.Attack;
import com.bonergi.frontend.states.BossGlide;
import com.bonergi.frontend.states.NonSpellState;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.function.Supplier;

public class DaiyouseiMidbossState extends NonSpellState {
    @Override
    protected String getBossName() { return "Daiyousei"; }

    @Override
    protected String getBossAnimKey() { return "daiyousei_idle"; }

    @Override
    protected String getPhaseName() { return "Stage 2 Midboss - Daiyousei"; }

    @Override
    protected int getPhaseLife() { return 3600; }

    @Override
    protected int getLifeThreshold() { return 0; }

    @Override
    protected List<Supplier<Attack>> createAttacks(GameObject player) {
        return CirnoAttacks.daiyouseiAttacks(player);
    }

    @Override
    protected float getTimeoutSeconds() { return 22f; }

    @Override
    protected float getIntroSeconds() { return 1.2f; }

    @Override
    protected boolean isCollidableDuringIntro() { return false; }

    @Override
    protected EntityMovementPattern createIntroMovement(Boss boss) {
        return BossGlide.home(boss, getIntroSeconds());
    }

    @Override
    protected void onPhaseEnd(LevelWaveManager manager, Boss boss) {
        if (boss != null) {
            manager.spawnItem(boss.getX() - 16f, boss.getY(), ItemType.BOMB);
            manager.spawnItem(boss.getX() + 16f, boss.getY(), ItemType.POWER);
            boss.destroy();
        }
    }

    @Override
    protected WaveState createNextState() {
        return new Stage2FairyWave2State();
    }
}
