package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.states.Attack;
import com.bonergi.frontend.states.NonSpellState;
import com.bonergi.frontend.states.WaveState;

import java.util.List;
import java.util.function.Supplier;

public class CirnoPhase3State extends NonSpellState {
    @Override
    protected String getBossName() { return "Cirno"; }

    @Override
    protected String getBossAnimKey() { return "cirno_idle"; }

    @Override
    protected String getPhaseName() { return "Cirno Non-Spell 2"; }

    @Override
    protected int getPhaseLife() { return 5800; }

    @Override
    protected int getLifeThreshold() { return 1200; }

    @Override
    protected List<Supplier<Attack>> createAttacks(GameObject player) {
        return CirnoAttacks.nonSpell2(player);
    }

    @Override
    protected float getTimeoutSeconds() { return 28f; }

    @Override
    protected float getIntroSeconds() { return 2.0f; }

    @Override
    protected WaveState createNextState() { return new CirnoPhase4State(); }
}
