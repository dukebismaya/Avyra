package com.bismaya.avyra.logic.commands;
import com.bismaya.avyra.graphics.VisualManager;

public class DialogueCommand implements Command {
    String speaker, text;

    public DialogueCommand(String speaker, String text) {
        this.speaker = speaker;
        this.text = text;
    }

    @Override
    public void execute(VisualManager visuals) {
        visuals.setDialogue(speaker, text);
    }
}
