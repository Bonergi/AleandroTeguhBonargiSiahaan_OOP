package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.states.Attack;
import com.bonergi.frontend.states.SpellCardState;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.function.Supplier;

public class CirnoPhase4State extends SpellCardState {
    @Override
    protected String getBossName() { return "Cirno"; }

    @Override
    protected String getBossAnimKey() { return "cirno_idle"; }

    @Override
    protected String getSpellName() { return "Hail Sign 'Hailstorm'"; }

    @Override
    protected int getStartingLife() { return 1200; }

    @Override
    protected float getTimeoutSeconds() { return 26f; }

    @Override
    protected List<Supplier<Attack>> createAttackBlocks(GameObject player) {
        return List.of(() -> CirnoAttacks.hailstorm(player));
    }

    @Override
    protected void onSpellEnd(LevelWaveManager manager, Boss boss) {
        if (boss != null) {
            manager.spawnItem(boss.getX() - 16f, boss.getY(), ItemType.POWER);
            manager.spawnItem(boss.getX() + 16f, boss.getY(), ItemType.POINT);
        }
    }

    @Override
    protected WaveState createNextState() { return new CirnoPhase5State(); }
}
