package com.bismaya.avyra.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Manages game settings and persists them to disk
 */
public class SettingsManager {
    private static final String PREFS_NAME = "avyra_settings";
    
    private final Preferences prefs;
    
    // Audio settings
    private float masterVolume;
    private float musicVolume;
    private float soundVolume;
    
    // Graphics settings
    private int screenWidth;
    private int screenHeight;
    private boolean fullscreen;
    private boolean vsync;
    
    // Available resolutions
    public static final int[][] RESOLUTIONS = {
        {1280, 720},   // HD
        {1366, 768},   // HD+
        {1600, 900},   // HD+
        {1920, 1080},  // Full HD
        {2560, 1440},  // QHD
        {3840, 2160}   // 4K
    };
    
    public SettingsManager() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        loadSettings();
    }
    
    private void loadSettings() {
        // Audio defaults
        masterVolume = prefs.getFloat("masterVolume", 1.0f);
        musicVolume = prefs.getFloat("musicVolume", 0.7f);
        soundVolume = prefs.getFloat("soundVolume", 1.0f);
        
        // Graphics defaults (1920x1080)
        screenWidth = prefs.getInteger("screenWidth", 1920);
        screenHeight = prefs.getInteger("screenHeight", 1080);
        fullscreen = prefs.getBoolean("fullscreen", false);
        vsync = prefs.getBoolean("vsync", true);
    }
    
    public void saveSettings() {
        prefs.putFloat("masterVolume", masterVolume);
        prefs.putFloat("musicVolume", musicVolume);
        prefs.putFloat("soundVolume", soundVolume);
        prefs.putInteger("screenWidth", screenWidth);
        prefs.putInteger("screenHeight", screenHeight);
        prefs.putBoolean("fullscreen", fullscreen);
        prefs.putBoolean("vsync", vsync);
        prefs.flush();
        
        Gdx.app.log("Settings", "Settings saved successfully");
    }
    
    // Audio getters and setters
    public float getMasterVolume() { return masterVolume; }
    public void setMasterVolume(float volume) { 
        this.masterVolume = Math.max(0, Math.min(1, volume)); 
    }
    
    public float getMusicVolume() { return musicVolume; }
    public void setMusicVolume(float volume) { 
        this.musicVolume = Math.max(0, Math.min(1, volume)); 
    }
    
    public float getSoundVolume() { return soundVolume; }
    public void setSoundVolume(float volume) { 
        this.soundVolume = Math.max(0, Math.min(1, volume)); 
    }
    
    // Effective volumes (master * individual)
    public float getEffectiveMusicVolume() { return masterVolume * musicVolume; }
    public float getEffectiveSoundVolume() { return masterVolume * soundVolume; }
    
    // Graphics getters and setters
    public int getScreenWidth() { return screenWidth; }
    public int getScreenHeight() { return screenHeight; }
    
    public void setResolution(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }
    
    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean fullscreen) { this.fullscreen = fullscreen; }
    
    public boolean isVsync() { return vsync; }
    public void setVsync(boolean vsync) { this.vsync = vsync; }
    
    public int getResolutionIndex() {
        for (int i = 0; i < RESOLUTIONS.length; i++) {
            if (RESOLUTIONS[i][0] == screenWidth && RESOLUTIONS[i][1] == screenHeight) {
                return i;
            }
        }
        return 3; // Default to 1920x1080
    }
    
    public void setResolutionByIndex(int index) {
        if (index >= 0 && index < RESOLUTIONS.length) {
            screenWidth = RESOLUTIONS[index][0];
            screenHeight = RESOLUTIONS[index][1];
        }
    }
    
    public String getResolutionString() {
        return screenWidth + " x " + screenHeight;
    }
    
    public static String getResolutionString(int index) {
        if (index >= 0 && index < RESOLUTIONS.length) {
            return RESOLUTIONS[index][0] + " x " + RESOLUTIONS[index][1];
        }
        return "1920 x 1080";
    }
}
