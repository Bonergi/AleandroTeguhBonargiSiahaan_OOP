package com.bonergi.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom Singleton + Flyweight audio system (does not use gdx.assets.AssetManager).
 * Caches loaded Sound and Music instances so SFX/BGM are never reloaded from disk per frame.
 */
public class AudioManager {
    private static AudioManager instance;

    private final Map<String, Sound> soundCache = new HashMap<>();
    private final Map<String, Music> musicCache = new HashMap<>();
    private Music currentBgm;
    private String currentBgmKey;
    private boolean muted = false;
    private float masterVolume = 0.7f;

    private AudioManager() {}

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public void init() {
        if (Gdx.audio == null || Gdx.files == null) return;

        loadSound("sfx_shoot",       "audio/sfx_shoot.wav");
        loadSound("sfx_enemy_death", "audio/sfx_enemy_death.wav");
        loadSound("sfx_item_pickup", "audio/sfx_item_pickup.wav");
        loadSound("sfx_bomb",        "audio/sfx_bomb.wav");
        loadSound("sfx_graze",       "audio/sfx_graze.wav");
        loadSound("sfx_player_hit",  "audio/sfx_player_hit.wav");

        loadMusic("bgm_stage1", "audio/bgm_stage1.wav");
        loadMusic("bgm_stage2", "audio/bgm_stage2.wav");
    }

    public Sound loadSound(String key, String path) {
        if (soundCache.containsKey(key)) {
            return soundCache.get(key);
        }
        if (Gdx.audio != null && Gdx.files != null && Gdx.files.internal(path).exists()) {
            Sound sound = Gdx.audio.newSound(Gdx.files.internal(path));
            soundCache.put(key, sound);
            return sound;
        }
        return null;
    }

    public Music loadMusic(String key, String path) {
        if (musicCache.containsKey(key)) {
            return musicCache.get(key);
        }
        if (Gdx.audio != null && Gdx.files != null && Gdx.files.internal(path).exists()) {
            Music music = Gdx.audio.newMusic(Gdx.files.internal(path));
            musicCache.put(key, music);
            return music;
        }
        return null;
    }

    public void playSfx(String key) {
        playSfx(key, 1.0f);
    }

    public void playSfx(String key, float volume) {
        if (muted || Gdx.audio == null) return;
        Sound sound = soundCache.get(key);
        if (sound != null) {
            sound.play(Math.max(0f, Math.min(1f, volume * masterVolume)));
        }
    }

    public void playBgm(String key, boolean looping) {
        if (Gdx.audio == null) return;
        if (key != null && key.equals(currentBgmKey) && currentBgm != null && currentBgm.isPlaying()) {
            return;
        }
        stopBgm();
        Music music = musicCache.get(key);
        if (music != null) {
            currentBgm = music;
            currentBgmKey = key;
            currentBgm.setLooping(looping);
            currentBgm.setVolume(muted ? 0f : 0.45f * masterVolume);
            currentBgm.play();
        }
    }

    public void stopBgm() {
        if (currentBgm != null) {
            currentBgm.stop();
        }
        currentBgm = null;
        currentBgmKey = null;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (currentBgm != null) {
            currentBgm.setVolume(muted ? 0f : 0.45f * masterVolume);
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public float getMasterVolume() {
        return masterVolume;
    }

    public void setMasterVolume(float masterVolume) {
        this.masterVolume = Math.max(0f, Math.min(1f, masterVolume));
        if (currentBgm != null && !muted) {
            currentBgm.setVolume(0.45f * this.masterVolume);
        }
    }

    public void dispose() {
        stopBgm();
        for (Sound sound : soundCache.values()) {
            if (sound != null) sound.dispose();
        }
        for (Music music : musicCache.values()) {
            if (music != null) music.dispose();
        }
        soundCache.clear();
        musicCache.clear();
    }
}
