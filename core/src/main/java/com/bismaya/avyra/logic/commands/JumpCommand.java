package com.bismaya.avyra.logic.commands;

import com.bismaya.avyra.graphics.VisualManager;

public class JumpCommand implements Command {
    private String labelName;

    public JumpCommand(String labelName) {
        this.labelName = labelName;
    }

    public String getLabelName() {
        return labelName;
    }

    @Override
    public void execute(VisualManager visuals) {
        // Jump will be handled by the ScriptParser
        System.out.println("Jump to label: " + labelName);
    }
}
