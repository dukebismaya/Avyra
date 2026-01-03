package com.bismaya.avyra.logic.commands;
import com.bismaya.avyra.graphics.VisualManager;
import com.bismaya.avyra.audio.AudioManager;

public interface Command {
    void execute(VisualManager visuals);
    
    // Optional method for commands that need audio
    default void execute(VisualManager visuals, AudioManager audio) {
        execute(visuals);
    }
}
