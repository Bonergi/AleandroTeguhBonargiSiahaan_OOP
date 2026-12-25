package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.enemies.Fairy;
import com.bonergi.frontend.objects.items.ItemType;
import com.bonergi.frontend.objects.patterns.bulletStrategy.LinearBulletMovement;
import com.bonergi.frontend.objects.patterns.entityStrategy.SCurveMovement;
import com.bonergi.frontend.objects.patterns.entityStrategy.StopAndGoMovement;
import com.bonergi.frontend.objects.patterns.shootingStrategy.RingShot;
import com.bonergi.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.bonergi.frontend.states.SpawnEvent;
import com.bonergi.frontend.states.WaveState;
import com.bonergi.frontend.systems.LevelWaveManager;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Stage2FairyWave2State implements WaveState {
    private float waveTimer = 0f;
    private final Queue<SpawnEvent> timelineQueue = new LinkedList<>();

    @Override
    public void onEnter(LevelWaveManager manager) {
        waveTimer = 0f;
        timelineQueue.clear();
        buildTimeline(manager.getPlayer());
        System.out.println("[Stage2FairyWave2State] Stage 2 post-midboss wave started!");
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        waveTimer += delta;
        while (!timelineQueue.isEmpty() && timelineQueue.peek().getTriggerTime() < waveTimer) {
            timelineQueue.poll().execute(manager);
        }

        updateActiveFairies(manager, delta);

        if ((timelineQueue.isEmpty() && manager.areAllFairiesDefeated()) || waveTimer > 12.0f) {
            manager.setState(new CirnoPhase1State());
        }
    }

    private void buildTimeline(Player player) {
        // Twin red frost fairies firing hail rings
        timelineQueue.add(new SpawnEvent(1.0f, 110f, 464f, "Hail Ring Fairy L", 55,
                new StopAndGoMovement(125f, (float) Math.toRadians(270), 0.9f, 1.8f, false, 150f),
                new RingShot(155f, 12, 10, new LinearBulletMovement()).aimedAt(player).withSpriteKey("bullet_hail_cyan"),
                ItemType.POWER, "RED"));
        timelineQueue.add(new SpawnEvent(1.4f, 286f, 464f, "Hail Ring Fairy R", 55,
                new StopAndGoMovement(125f, (float) Math.toRadians(270), 0.9f, 1.8f, true, 150f),
                new RingShot(155f, 12, 10, new LinearBulletMovement()).aimedAt(player).withSpriteKey("bullet_hail_cyan"),
                ItemType.POWER, "RED"));

        // Criss-crossing ice fairies
        for (int i = 0; i < 8; i++) {
            float t = 3.8f + i * 0.28f;
            boolean right = (i % 2 == 0);
            timelineQueue.add(new SpawnEvent(t, right ? 340f : 56f, 464f, "Ice Rush Fairy", 20,
                    new SCurveMovement(155f, (float) Math.toRadians(270), right),
                    new SpreadShot(180f, 2, 22f, 10, player, "bullet_icicle_cyan"),
                    (i == 7) ? ItemType.POINT : null, 0.7f, 1.1f, 1));
        }

        // Pre-Cirno center sniper
        timelineQueue.add(new SpawnEvent(7.2f, 198f, 464f, "Blizzard Herald Fairy", 65,
                new StopAndGoMovement(120f, (float) Math.toRadians(270), 1.0f, 1.6f, true, 160f),
                new SpreadShot(190f, 5, 64f, 10, player, "bullet_snowflake_blue"),
                ItemType.POWER, "RED"));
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
