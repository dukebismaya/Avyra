package com.bismaya.avyra.logic.commands;

import com.bismaya.avyra.graphics.VisualManager;
import java.util.List;
import java.util.Map;

public class ChoiceCommand implements Command {
    private String promptText;
    private Map<String, String> choices; // Option text -> Label to jump to

    public ChoiceCommand(String promptText, Map<String, String> choices) {
        this.promptText = promptText;
        this.choices = choices;
    }

    public String getPromptText() {
        return promptText;
    }

    public Map<String, String> getChoices() {
        return choices;
    }

    @Override
    public void execute(VisualManager visuals) {
        // Choice rendering will be handled specially by the parser
        System.out.println("Choice: " + promptText);
        for (String option : choices.keySet()) {
            System.out.println("  - " + option);
        }
    }
}
