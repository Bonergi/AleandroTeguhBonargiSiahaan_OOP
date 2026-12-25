package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.enemies.Fairy;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.bonergi.frontend.objects.patterns.entityStrategy.SCurveMovement;
import com.bonergi.frontend.objects.patterns.entityStrategy.StopAndGoMovement;
import com.bonergi.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.bonergi.frontend.states.SpawnEvent;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Stage2FairyWave1State implements WaveState {
    private float waveTimer = 0f;
    private final Queue<SpawnEvent> timelineQueue = new LinkedList<>();

    @Override
    public void onEnter(LevelWaveManager manager) {
        waveTimer = 0f;
        timelineQueue.clear();
        buildTimeline(manager.getPlayer());
        System.out.println("[Stage2FairyWave1State] Stage 2: Misty Lake started!");
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        waveTimer += delta;
        while (!timelineQueue.isEmpty() && timelineQueue.peek().getTriggerTime() < waveTimer) {
            timelineQueue.poll().execute(manager);
        }

        updateActiveFairies(manager, delta);

        if ((timelineQueue.isEmpty() && manager.areAllFairiesDefeated()) || waveTimer > 18.0f) {
            manager.setState(new DaiyouseiMidbossState());
        }
    }

    private void buildTimeline(Player player) {
        // Wave 1: Diagonal Ice Fairy streams firing aimed icicles
        for (int i = 0; i < 6; i++) {
            float t = 1.0f + i * 0.30f;
            timelineQueue.add(new SpawnEvent(t, 44f + i * 16f, 464f, "Frost Fairy L", 18,
                    new DiveAndBankMovement(135f, (float) Math.toRadians(270), 1.4f, -1.1f, 1.5f),
                    new SpreadShot(175f, 1, 0f, 10, player, "bullet_icicle_cyan"),
                    (i == 5) ? ItemType.POWER : null, 0.8f, 1.2f, 1));
            timelineQueue.add(new SpawnEvent(t + 0.15f, 344f - i * 16f, 464f, "Frost Fairy R", 18,
                    new DiveAndBankMovement(135f, (float) Math.toRadians(270), 1.4f, 1.1f, 1.5f),
                    new SpreadShot(175f, 1, 0f, 10, player, "bullet_icicle_cyan"),
                    (i == 5) ? ItemType.POINT : null, 0.8f, 1.2f, 1));
        }

        // Wave 2: Hovering Frost Snipers
        float[][] snipers = {
                {4.2f, 88f, 0f}, {4.8f, 304f, 1f}, {5.6f, 196f, 0f}, {6.4f, 128f, 1f}, {7.0f, 268f, 0f}
        };
        for (float[] s : snipers) {
            boolean exitRight = (s[2] == 1f);
            timelineQueue.add(new SpawnEvent(s[0], s[1], 464f, "Frost Sniper Fairy", 42,
                    new StopAndGoMovement(130f, (float) Math.toRadians(270), 0.9f, 1.25f, exitRight, 160f),
                    new SpreadShot(175f, 3, 44f, 10, player, "bullet_snowflake_blue"),
                    ItemType.POWER, "RED"));
        }

        // Wave 3: Mirrored S-Curve Ice Fairies
        for (int i = 0; i < 8; i++) {
            float t = 9.0f + i * 0.25f;
            boolean mirrored = (i % 2 == 1);
            float x = mirrored ? 330f - i * 10f : 66f + i * 10f;
            timelineQueue.add(new SpawnEvent(t, x, 464f, "Snowflake Fairy", 16,
                    new SCurveMovement(145f, (float) Math.toRadians(270), mirrored),
                    new SpreadShot(165f, 2, 18f, 10, player, "bullet_hail_cyan"),
                    null, 0.9f, 1.4f, 1));
        }

        // Wave 4: Pre-Midboss rush
        for (int i = 0; i < 6; i++) {
            float t = 12.6f + i * 0.22f;
            timelineQueue.add(new SpawnEvent(t, 80f + i * 44f, 464f, "Mist Fairy", 14,
                    new DiveAndBankMovement(150f, (float) Math.toRadians(270), 1.3f, (i % 2 == 0) ? -1.0f : 1.0f, 1.2f),
                    null, (i % 3 == 0) ? ItemType.POINT : null));
        }
    }

    private void updateActiveFairies(LevelWaveManager manager, float delta) {
        List<Fairy> fairies = manager.getFairies();
        if (fairies == null) return;
        var iter = fairies.iterator();
        while (iter.hasNext()) {
            Fairy fairy = iter.next();
            if (fairy == null || fairy.isDestroyed() || fairy.isOffScreen(416, 464)) {
                if (fairy != null && !fairy.isDestroyed()) fairy.destroy();
                iter.remove();
                continue;
            }
            boolean inside = fairy.getX() >= 20 && fairy.getX() <= 416 && fairy.getY() >= 0 && fairy.getY() <= 464;
            if (fairy.getMovementPattern() instanceof StopAndGoMovement stopAndGo) {
                if (stopAndGo.shouldFireSpread() && inside && fairy.getShootingPattern() != null) {
                    fairy.shootBullet(manager.getBulletManager());
                }
            } else if (fairy.getShootingPattern() != null && fairy.canShoot(delta) && inside) {
                fairy.shootBullet(manager.getBulletManager());
            }
        }
    }
}
