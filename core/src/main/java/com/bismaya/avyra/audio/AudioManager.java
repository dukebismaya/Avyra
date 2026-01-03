package com.bismaya.avyra.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import java.util.HashMap;
import java.util.Map;

public class AudioManager {
    private final Map<String, Music> musicCache;
    private final Map<String, Sound> soundCache;
    private Music currentMusic;
    private float musicVolume = 0.7f;
    private float soundVolume = 1.0f;

    public AudioManager() {
        musicCache = new HashMap<>();
        soundCache = new HashMap<>();
    }

    /**
     * Play background music with looping
     */
    public void playMusic(String musicName) {
        FileHandle file = resolveAudioFile(musicName);
        
        if (file == null) {
            Gdx.app.error("AudioManager", "Could not find music: " + musicName);
            return;
        }

        // Stop current music if playing
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.stop();
        }

        // Load from cache or create new
        if (!musicCache.containsKey(musicName)) {
            musicCache.put(musicName, Gdx.audio.newMusic(file));
        }

        currentMusic = musicCache.get(musicName);
        currentMusic.setLooping(true);
        currentMusic.setVolume(musicVolume);
        currentMusic.play();
        
        Gdx.app.log("AudioManager", "Playing music: " + musicName);
    }

    /**
     * Stop the currently playing music
     */
    public void stopMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.stop();
            Gdx.app.log("AudioManager", "Music stopped");
        }
    }

    /**
     * Play a sound effect (one-shot)
     */
    public void playSound(String soundName) {
        FileHandle file = resolveAudioFile(soundName);
        
        if (file == null) {
            Gdx.app.error("AudioManager", "Could not find sound: " + soundName);
            return;
        }

        // Load from cache or create new
        if (!soundCache.containsKey(soundName)) {
            soundCache.put(soundName, Gdx.audio.newSound(file));
        }

        Sound sound = soundCache.get(soundName);
        sound.play(soundVolume);
        
        Gdx.app.log("AudioManager", "Playing sound: " + soundName);
    }

    /**
     * Set music volume (0.0 to 1.0)
     */
    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(0, Math.min(1, volume));
        if (currentMusic != null) {
            currentMusic.setVolume(musicVolume);
        }
    }

    /**
     * Set sound effects volume (0.0 to 1.0)
     */
    public void setSoundVolume(float volume) {
        this.soundVolume = Math.max(0, Math.min(1, volume));
    }

    /**
     * Smart resolver for audio files - checks multiple folders and formats
     */
    private FileHandle resolveAudioFile(String name) {
        String[] searchPaths = {
            "",
            "audio/",
            "music/",
            "sounds/",
            "sfx/"
        };

        String[] extensions = {".ogg", ".mp3", ".wav"};

        for (String path : searchPaths) {
            for (String ext : extensions) {
                FileHandle file = Gdx.files.internal(path + name + ext);
                if (file.exists()) return file;
            }
        }

        return null;
    }

    public void dispose() {
        // Dispose all music
        for (Music music : musicCache.values()) {
            music.dispose();
        }
        musicCache.clear();

        // Dispose all sounds
        for (Sound sound : soundCache.values()) {
            sound.dispose();
        }
        soundCache.clear();
    }
}
