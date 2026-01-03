package com.bismaya.avyra.logic.commands;

import com.bismaya.avyra.graphics.VisualManager;

public class ShowCommand implements Command {
    private final String characterName;
    private final String expression;
    private final String position;

    public ShowCommand(String characterName, String expression, String position) {
        this.characterName = characterName;
        this.expression = expression;
        this.position = position;
    }

    @Override
    public void execute(VisualManager visuals) {
        visuals.showCharacter(characterName, expression, position);
    }
    
    public String getCharacterName() {
        return characterName;
    }
    
    public String getExpression() {
        return expression;
    }
    
    public String getPosition() {
        return position;
    }
}
