package com.bonergi.frontend.states.stage2;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.bonergi.frontend.objects.patterns.bulletStrategy.CurvingBulletMovement;
import com.bonergi.frontend.objects.patterns.bulletStrategy.FreezeAndScatterMovement;
import com.bonergi.frontend.objects.patterns.bulletStrategy.LinearBulletMovement;
import com.bonergi.frontend.objects.patterns.bulletStrategy.StopAndTurnMovement;
import com.bonergi.frontend.objects.patterns.shootingStrategy.RingShot;
import com.bonergi.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.bonergi.frontend.states.Attack;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public final class CirnoAttacks {
    private static final int DAMAGE = 10;
    private static final Random RANDOM = new Random();
    private static final BulletMovementPattern LINEAR = new LinearBulletMovement();

    private static final String ICICLE = "bullet_icicle_cyan";
    private static final String SNOWFLAKE = "bullet_snowflake_blue";
    private static final String HAIL = "bullet_hail_cyan";
    private static final String BLUE = "bullet_danmaku_blue";
    private static final String GREEN = "bullet_danmaku_green";
    private static final String RED = "bullet_danmaku_red";
    private static final String ORANGE = "bullet_danmaku_orange";
    private static final String PURPLE = "bullet_danmaku_purple";

    private CirnoAttacks() {}

    // Daiyousei Midboss attacks
    public static List<Supplier<Attack>> daiyouseiAttacks(GameObject player) {
        return List.of(
                () -> new Attack("Daiyousei Emerald Rings")
                        .at(0.2f, new RingShot(145f, 14, DAMAGE, LINEAR).aimedAt(player).withSpriteKey(GREEN))
                        .at(0.6f, new RingShot(175f, 16, DAMAGE, LINEAR).aimedAt(player).withAngleOffset(11f).withSpriteKey(BLUE))
                        .at(1.0f, new RingShot(145f, 14, DAMAGE, LINEAR).aimedAt(player).withSpriteKey(SNOWFLAKE))
                        .thenRest(1.3f),
                () -> new Attack("Daiyousei Aimed Fan")
                        .at(0.2f, aimedFan(player, 185f, 5, 16f, GREEN).withLayers(2, 140f))
                        .at(0.7f, aimedFan(player, 200f, 5, 12f, ICICLE))
                        .at(1.2f, new RingShot(155f, 18, DAMAGE, LINEAR).aimedAt(player).withSpriteKey(BLUE))
                        .thenRest(1.4f)
        );
    }

    // Cirno Non-Spell 1
    public static List<Supplier<Attack>> nonSpell1(GameObject player) {
        return List.of(
                () -> frostBurst(player),
                () -> icicleFanVolley(player),
                () -> snowflakeSpiral(player)
        );
    }

    // Cirno Non-Spell 2
    public static List<Supplier<Attack>> nonSpell2(GameObject player) {
        return List.of(
                () -> sweepingIceFans(player, RANDOM.nextBoolean()),
                () -> freezingTurnRings(player),
                () -> icicleFanVolley(player)
        );
    }

    private static Attack frostBurst(GameObject player) {
        return new Attack("Frost Burst")
                .at(0.15f, new RingShot(160f, 18, DAMAGE, LINEAR).aimedAt(player).withLayers(2, 115f).withSpriteKey(BLUE))
                .at(0.65f, new RingShot(190f, 16, DAMAGE, LINEAR).aimedAt(player).withAngleOffset(11f).withSpriteKey(ICICLE))
                .at(1.15f, aimedFan(player, 210f, 7, 14f, SNOWFLAKE))
                .thenRest(1.3f);
    }

    private static Attack icicleFanVolley(GameObject player) {
        Attack attack = new Attack("Icicle Fan Volley");
        for (int k = 0; k < 4; k++) {
            attack.at(0.15f + k * 0.25f,
                    aimedFan(player, 220f, 5, 10f + k * 3f, (k % 2 == 0) ? ICICLE : BLUE)
                            .withLayers(3, 145f));
        }
        return attack.thenRest(1.2f);
    }

    private static Attack snowflakeSpiral(GameObject player) {
        Attack attack = new Attack("Snowflake Spiral");
        for (int i = 0; i < 6; i++) {
            attack.at(0.1f + i * 0.16f,
                    new RingShot(155f + i * 8f, 12, DAMAGE, LINEAR)
                            .aimedAt(player)
                            .withAngleOffset(i * 15f)
                            .withSpriteKey((i % 2 == 0) ? SNOWFLAKE : HAIL));
        }
        return attack.thenRest(1.1f);
    }

    private static Attack sweepingIceFans(GameObject player, boolean mirrored) {
        Attack attack = new Attack("Sweeping Ice Fans");
        float sign = mirrored ? -1f : 1f;
        for (int i = 0; i < 8; i++) {
            attack.at(0.1f + i * 0.14f,
                    aimedFan(player, 160f + i * 14f, 3, 18f, (i % 2 == 0) ? ICICLE : SNOWFLAKE)
                            .withAngleOffset(sign * (-28f + i * 8f)));
        }
        return attack.thenRest(1.2f);
    }

    private static Attack freezingTurnRings(GameObject player) {
        StopAndTurnMovement turnLeft = StopAndTurnMovement.turnBy(0.65f, 150f, -55f);
        StopAndTurnMovement turnRight = StopAndTurnMovement.turnBy(0.65f, 150f, 55f);
        return new Attack("Freezing Turn Rings")
                .at(0.15f, new RingShot(175f, 16, DAMAGE, turnLeft).aimedAt(player).withSpriteKey(BLUE))
                .at(0.55f, new RingShot(175f, 16, DAMAGE, turnRight).aimedAt(player).withSpriteKey(HAIL))
                .at(1.10f, aimedFan(player, 215f, 5, 16f, ICICLE))
                .thenRest(1.4f);
    }

    // Spell Card 1: Ice Sign "Icicle Fall"
    public static Attack icicleFall(GameObject player) {
        Attack attack = new Attack("Ice Sign 'Icicle Fall'");
        CurvingBulletMovement curveRight = new CurvingBulletMovement(42f, 1.4f);
        CurvingBulletMovement curveLeft = new CurvingBulletMovement(-42f, 1.4f);

        for (int volley = 0; volley < 4; volley++) {
            float base = volley * 0.95f;
            attack.at(base, new SpreadShot(175f, 5, 48f, DAMAGE, 0f, curveRight, null, ICICLE).withAngleOffset(-50f));
            attack.at(base, new SpreadShot(175f, 5, 48f, DAMAGE, 0f, curveLeft, null, ICICLE).withAngleOffset(50f));
            attack.at(base + 0.35f, new SpreadShot(160f, 4, 42f, DAMAGE, 0f, curveRight, null, HAIL).withAngleOffset(-42f));
            attack.at(base + 0.35f, new SpreadShot(160f, 4, 42f, DAMAGE, 0f, curveLeft, null, HAIL).withAngleOffset(42f));
            attack.at(base + 0.65f, aimedFan(player, 180f, 3, 20f, BLUE));
        }
        return attack.thenRest(1.1f);
    }

    // Spell Card 2: Hail Sign "Hailstorm"
    public static Attack hailstorm(GameObject player) {
        Attack attack = new Attack("Hail Sign 'Hailstorm'");
        for (int k = 0; k < 6; k++) {
            float t = k * 0.45f;
            float offset = (k % 2 == 0) ? -22f : 22f;
            attack.at(t, new SpreadShot(225f, 6, 70f, DAMAGE, 0f, LINEAR, null, HAIL).withAngleOffset(offset));
            attack.at(t + 0.2f, aimedFan(player, 190f, 4, 18f, ICICLE).withLayers(2, 130f));
        }
        attack.at(2.9f, new RingShot(165f, 20, DAMAGE, LINEAR).aimedAt(player).withSpriteKey(SNOWFLAKE));
        return attack.thenRest(1.2f);
    }

    // Spell Card 3: Freeze Sign "Perfect Freeze"
    public static Attack perfectFreeze(GameObject player) {
        Attack attack = new Attack("Freeze Sign 'Perfect Freeze'");
        FreezeAndScatterMovement freezeScatter = new FreezeAndScatterMovement(0.85f, 1.05f, 125f);
        String[] rainbow = {RED, BLUE, GREEN, ORANGE, PURPLE, SNOWFLAKE};

        // Dense colorful radial wave that freezes into white orbs and scatters!
        for (int i = 0; i < 6; i++) {
            attack.at(0.10f + i * 0.12f,
                    new RingShot(150f + i * 15f, 16, DAMAGE, freezeScatter)
                            .withAngleOffset(i * 11.25f)
                            .withSpriteKey(rainbow[i % rainbow.length]));
        }

        // Aimed cyan icicles fired while the orbs are frozen
        attack.at(1.25f, aimedFan(player, 205f, 5, 16f, ICICLE));
        attack.at(1.65f, aimedFan(player, 190f, 3, 24f, BLUE).withLayers(2, 140f));
        return attack.thenRest(2.4f);
    }

    private static SpreadShot aimedFan(GameObject player, float speed, int ways, float gapDegrees, String spriteKey) {
        return new SpreadShot(speed, ways, gapDegrees * (ways - 1), DAMAGE, 0f, LINEAR, player, spriteKey);
    }
}
