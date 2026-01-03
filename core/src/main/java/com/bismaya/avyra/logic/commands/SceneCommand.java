package com.bismaya.avyra.logic.commands;
import com.bismaya.avyra.graphics.VisualManager;

public class SceneCommand implements Command {
    private final String textureName;

    public SceneCommand(String textureName) {
        this.textureName = textureName;
    }

    @Override
    public void execute(VisualManager visuals) {
        visuals.setBackground(textureName);
    }
    
    public String getSceneName() {
        return textureName;
    }
}
