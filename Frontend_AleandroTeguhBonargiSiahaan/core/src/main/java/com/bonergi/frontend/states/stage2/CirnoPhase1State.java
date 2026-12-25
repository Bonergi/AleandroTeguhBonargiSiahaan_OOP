package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.bonergi.frontend.states.Attack;
import com.bonergi.frontend.states.BossGlide;
import com.bonergi.frontend.states.NonSpellState;
import com.bonergi.frontend.states.WaveState;

import java.util.List;
import java.util.function.Supplier;

public class CirnoPhase1State extends NonSpellState {
    @Override
    protected String getBossName() { return "Cirno"; }

    @Override
    protected String getBossAnimKey() { return "cirno_idle"; }

    @Override
    protected String getPhaseName() { return "Cirno Non-Spell 1"; }

    @Override
    protected int getPhaseLife() { return 5200; }

    @Override
    protected int getLifeThreshold() { return 1200; }

    @Override
    protected List<Supplier<Attack>> createAttacks(GameObject player) {
        return CirnoAttacks.nonSpell1(player);
    }

    @Override
    protected float getTimeoutSeconds() { return 30f; }

    @Override
    protected float getIntroSeconds() { return 1.2f; }

    @Override
    protected boolean isCollidableDuringIntro() { return false; }

    @Override
    protected EntityMovementPattern createIntroMovement(Boss boss) {
        return BossGlide.home(boss, getIntroSeconds());
    }

    @Override
    protected WaveState createNextState() { return new CirnoPhase2State(); }
}
