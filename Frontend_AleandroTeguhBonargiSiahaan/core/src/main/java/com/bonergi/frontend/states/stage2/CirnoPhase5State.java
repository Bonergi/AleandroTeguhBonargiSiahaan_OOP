package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.states.Attack;
import com.bonergi.frontend.states.SpellCardState;
import com.bonergi.frontend.states.StageClearState;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.function.Supplier;

public class CirnoPhase5State extends SpellCardState {
    @Override
    protected String getBossName() { return "Cirno"; }

    @Override
    protected String getBossAnimKey() { return "cirno_idle"; }

    @Override
    protected String getSpellName() { return "Freeze Sign 'Perfect Freeze'"; }

    @Override
    protected int getStartingLife() { return 1400; }

    @Override
    protected boolean isFinalPhase() { return true; }

    @Override
    protected float getTimeoutSeconds() { return 30f; }

    @Override
    protected List<Supplier<Attack>> createAttackBlocks(GameObject player) {
        return List.of(() -> CirnoAttacks.perfectFreeze(player));
    }

    @Override
    protected void onSpellEnd(LevelWaveManager manager, Boss boss) {
        if (boss != null) {
            System.out.println("[CirnoPhase5State] STAGE 2 CLEARED! Cirno defeated!");
            manager.spawnItem(boss.getX() - 28f, boss.getY(), ItemType.LIFE);
            manager.spawnItem(boss.getX() - 8f, boss.getY() + 10f, ItemType.BOMB);
            manager.spawnItem(boss.getX() + 12f, boss.getY(), ItemType.POWER);
            manager.spawnItem(boss.getX() + 28f, boss.getY() + 6f, ItemType.POINT);
        }
    }

    @Override
    protected WaveState createNextState() { return new StageClearState(); }
}
