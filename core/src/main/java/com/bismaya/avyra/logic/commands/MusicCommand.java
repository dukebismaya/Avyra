package com.bismaya.avyra.logic.commands;

import com.bismaya.avyra.audio.AudioManager;
import com.bismaya.avyra.graphics.VisualManager;

public class MusicCommand implements Command {
    private final String action; // "play" or "stop"
    private final String musicName;

    public MusicCommand(String action, String musicName) {
        this.action = action;
        this.musicName = musicName;
    }

    @Override
    public void execute(VisualManager visuals) {
        // Default implementation - does nothing without audio manager
    }
    
    @Override
    public void execute(VisualManager visuals, AudioManager audio) {
        if (action.equalsIgnoreCase("play")) {
            audio.playMusic(musicName);
        } else if (action.equalsIgnoreCase("stop")) {
            audio.stopMusic();
        }
    }
    
    public String getAction() {
        return action;
    }
    
    public String getMusicName() {
        return musicName;
    }
}
