package com.bonergi.frontend.states;

import com.bonergi.frontend.objects.enemies.Boss;
import com.bonergi.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {
    @Override
    public void onEnter(LevelWaveManager manager) {
        System.out.println("[StageClearState] STAGE CLEAR!");
        Boss boss = manager.getBoss();
        if (boss != null && !boss.isDestroyed()) {
            boss.destroy();
        }
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
    }
}
