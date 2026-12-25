package com.bonergi.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.bonergi.frontend.network.ScoreEntry;
import com.bonergi.frontend.observers.GameObserver;

import java.util.ArrayList;
import java.util.List;

public class GameHUD implements GameObserver {
    private static final float PLAYFIELD_CENTER_X = 32f + 384f / 2f;

    private long score;
    private int hp;
    private int spellCards;
    private int power;
    private int grazeCount;
    private int lives = 3;

    private int currentStage = 1;
    private String bossName = null;
    private float bossHpRatio = -1f;
    private String activeSpellName = null;
    private boolean stageClear = false;
    private String scoreboardStatus = null;
    private final List<String> leaderboardLines = new ArrayList<>();
    private GlyphLayout glyphLayout;

    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    public GameHUD() {
        // Lazily initialized during rendering so CLI tests run without a graphics context.
    }

    @Override
    public void onScoreChanged(long newScore) { this.score = newScore; }

    @Override
    public void onHpChanged(int currentHp) { this.hp = currentHp; }

    @Override
    public void onSpellCardsChanged(int currentSpellCards) { this.spellCards = currentSpellCards; }

    @Override
    public void onPowerChanged(int currentPower) { this.power = currentPower; }

    @Override
    public void onGrazeChanged(int currentGraze) { this.grazeCount = currentGraze; }

    @Override
    public void onLivesChanged(int currentLives) { this.lives = currentLives; }

    public void setStageInfo(int currentStage, String bossName, float bossHpRatio, String activeSpellName) {
        this.currentStage = currentStage;
        this.bossName = bossName;
        this.bossHpRatio = bossHpRatio;
        this.activeSpellName = activeSpellName;
    }

    public void renderBackground() {
        if (Gdx.graphics != null && Gdx.gl != null) {
            if (shapeRenderer == null) {
                shapeRenderer = new ShapeRenderer();
            }
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.LIGHT_GRAY);
            shapeRenderer.rect(32, 16, 384, 448);

            float sidebarWidth = (Gdx.graphics != null && Gdx.graphics.getWidth() == 640) ? 192 : 336;
            shapeRenderer.setColor(Color.DARK_GRAY);
            shapeRenderer.rect(432, 16, sidebarWidth, 448);
            shapeRenderer.end();

            // Boss HP bar at top of playfield
            if (bossHpRatio >= 0f && bossName != null) {
                float barX = 44f;
                float barY = 448f;
                float barW = 360f;
                float barH = 8f;
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(Color.DARK_GRAY);
                shapeRenderer.rect(barX, barY, barW, barH);
                shapeRenderer.setColor(activeSpellName != null ? Color.CYAN : Color.RED);
                shapeRenderer.rect(barX, barY, barW * Math.max(0f, Math.min(1f, bossHpRatio)), barH);
                shapeRenderer.end();
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (batch != null) {
            if (font == null && Gdx.files != null) {
                font = new BitmapFont();
                font.setColor(Color.WHITE);
            }

            if (font != null) {
                if (glyphLayout == null) {
                    glyphLayout = new GlyphLayout();
                }

                String stageLabel = (currentStage == 2) ? "STAGE 2: CIRNO" : "STAGE 1: RUMIA";
                font.draw(batch, stageLabel, 444, 452);
                font.draw(batch, "HighScore: " + String.format("%09d", Math.max(score, 999990L)), 444, 424);
                font.draw(batch, "Score:     " + String.format("%09d", score), 444, 396);
                font.draw(batch, "Player:    " + (lives > 0 ? "★ ".repeat(lives) : "GAME OVER"), 444, 368);
                font.draw(batch, "Bombs:     " + "★ ".repeat(Math.max(0, spellCards)), 444, 340);
                font.draw(batch, "Power:     " + power + " / 128", 444, 312);
                font.draw(batch, "Graze:     " + grazeCount, 444, 284);

                font.draw(batch, "--- CONTROLS ---", 444, 240);
                font.draw(batch, "WASD/Arrow: Move", 444, 214);
                font.draw(batch, "Shift: Focus Mode", 444, 188);
                font.draw(batch, "Z / J: Shoot", 444, 162);
                font.draw(batch, "X / K: SpellCard", 444, 136);
                font.draw(batch, "1 / 2: Stage 1 / 2", 444, 110);
                font.draw(batch, "M: Mute Audio", 444, 84);
                font.draw(batch, "R: Restart Run", 444, 58);

                if (bossHpRatio >= 0f && bossName != null) {
                    font.setColor(Color.WHITE);
                    font.draw(batch, bossName, 44f, 444f);
                    if (activeSpellName != null) {
                        font.setColor(Color.CYAN);
                        drawCenteredOnPlayfield(batch, activeSpellName, 434f);
                        font.setColor(Color.WHITE);
                    }
                }

                if (stageClear || lives <= 0) {
                    renderRunEndLeaderboard(batch);
                }
            }
        }
    }

    private void renderRunEndLeaderboard(SpriteBatch batch) {
        font.setColor(stageClear ? Color.GOLD : Color.SALMON);
        String title;
        if (stageClear) {
            title = (currentStage == 2) ? "=== STAGE 2 CLEAR! ===" : "=== STAGE 1 CLEAR! ===";
        } else {
            title = "=== GAME OVER ===";
        }
        drawCenteredOnPlayfield(batch, title, 360f);
        font.setColor(Color.WHITE);

        drawCenteredOnPlayfield(batch, "--- LEADERBOARD ---", 320f);
        if (scoreboardStatus != null) {
            drawCenteredOnPlayfield(batch, scoreboardStatus, 295f);
        }
        for (int i = 0; i < leaderboardLines.size(); i++) {
            drawCenteredOnPlayfield(batch, leaderboardLines.get(i), 265f - i * 24f);
        }
        String hint = (stageClear && currentStage == 1)
                ? "Press 2 for Stage 2  |  R to Restart"
                : "Press R to Restart  |  1/2 Stage Select";
        drawCenteredOnPlayfield(batch, hint, 120f);
    }

    private void drawCenteredOnPlayfield(SpriteBatch batch, String text, float y) {
        if (text == null) return;
        glyphLayout.setText(font, text);
        font.draw(batch, glyphLayout, PLAYFIELD_CENTER_X - glyphLayout.width / 2f, y);
    }

    public void setStageClear(boolean stageClear) { this.stageClear = stageClear; }
    public void setScoreboardStatus(String status) { this.scoreboardStatus = status; }

    public void showLeaderboard(List<ScoreEntry> entries) {
        leaderboardLines.clear();
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry entry = entries.get(i);
            leaderboardLines.add((i + 1) + ". " + entry.getPlayerName() + "  " + String.format("%09d", entry.getPoint()));
        }
    }

    public void clearScoreboard() {
        stageClear = false;
        scoreboardStatus = null;
        leaderboardLines.clear();
    }

    public void dispose() {
        if (font != null) font.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }

    public ShapeRenderer getShapeRenderer() { return shapeRenderer; }

    public long getScore() { return score; }
    public int getHp() { return hp; }
    public int getLives() { return lives; }
    public int getSpellCards() { return spellCards; }
    public int getPower() { return power; }
    public int getGrazeCount() { return grazeCount; }
}
