package com.bismaya.avyra.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.bismaya.avyra.audio.AudioManager;
import com.bismaya.avyra.graphics.VisualManager;
import com.bismaya.avyra.logic.commands.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

public class ScriptParser {
    // Store parsed commands
    private final List<Command> cachedCommands = new ArrayList<>();
    private int executionIndex = 0;
    
    // Label tracking for jumps
    private final Map<String, Integer> labelPositions = new HashMap<>();
    
    // Choice state
    private boolean waitingForChoice = false;
    private ChoiceCommand currentChoice = null;
    
    // Audio manager reference
    private AudioManager audioManager;
    
    // History for rollback/rollforward (like Ren'Py)
    private final Stack<HistoryEntry> historyStack = new Stack<>();
    private final Stack<HistoryEntry> forwardStack = new Stack<>();
    private final int maxHistorySize = 100;
    
    // Track seen dialogue for rollforward
    private final Set<Integer> seenDialogues = new HashSet<>();
    
    // History entry to store state at each dialogue
    private static class HistoryEntry {
        final int commandIndex;
        final String backgroundName;
        final Map<String, String[]> characterStates;
        final String currentMusicName;
        
        HistoryEntry(int index, String bg, Map<String, String[]> chars, String music) {
            this.commandIndex = index;
            this.backgroundName = bg;
            this.characterStates = new HashMap<>(chars);
            this.currentMusicName = music;
        }
    }
    
    // Current visual state tracking
    private String currentBackground = null;
    private Map<String, String[]> currentCharacters = new HashMap<>();
    private String currentMusic = null;

    public void setAudioManager(AudioManager audioManager) {
        this.audioManager = audioManager;
    }

    public void parse(String fileName) {
        cachedCommands.clear();
        labelPositions.clear();
        historyStack.clear();
        forwardStack.clear();
        seenDialogues.clear();
        executionIndex = 0;
        currentBackground = null;
        currentCharacters.clear();
        currentMusic = null;
        waitingForChoice = false;
        currentChoice = null;
        
        FileHandle file = Gdx.files.internal("scripts/" + fileName);

        if (!file.exists()) {
            Gdx.app.error("AVS", "File not found: " + fileName);
            return;
        }

        String rawScript = file.readString();
        String[] lines = rawScript.split("\\r?\\n");
        
        int i = 0;
        while (i < lines.length) {
            String line = lines[i].trim();

            // Skip comments and empty lines
            if (line.isEmpty() || line.startsWith("//")) {
                i++;
                continue;
            }

            // Parse labels (format: "label name" on its own line)
            if (line.startsWith("label ")) {
                String labelName = line.substring(6).trim();
                labelPositions.put(labelName, cachedCommands.size());
                Gdx.app.log("AVS", "Label '" + labelName + "' at position " + cachedCommands.size());
                i++;
                continue;
            }

            // Parse scene commands
            if (line.startsWith("scene ")) {
                String[] parts = line.split("\\s+");
                if (parts.length > 1) {
                    cachedCommands.add(new SceneCommand(parts[1]));
                }
                i++;
                continue;
            }

            // Parse show commands
            if (line.startsWith("show ")) {
                parseShowCommand(line);
                i++;
                continue;
            }

            // Parse music commands
            if (line.startsWith("music ")) {
                parseMusicCommand(line);
                i++;
                continue;
            }

            // Parse jump commands
            if (line.startsWith("jump ")) {
                String[] parts = line.split("\\s+");
                if (parts.length > 1) {
                    cachedCommands.add(new JumpCommand(parts[1]));
                }
                i++;
                continue;
            }

            // Parse choice blocks
            if (line.startsWith("choice ")) {
                i = parseChoiceBlock(lines, i);
                continue;
            }

            // Parse dialogue (contains colon)
            if (line.contains(":")) {
                parseDialogue(line);
            }
            
            i++;
        }

        Gdx.app.log("AVS", "Parsed " + cachedCommands.size() + " commands successfully.");
        Gdx.app.log("AVS", "Found " + labelPositions.size() + " labels: " + labelPositions.keySet());
    }

    private void parseShowCommand(String line) {
        String[] parts = line.split("\\s+");
        
        if (parts.length >= 2) {
            String character = parts[1];
            String expression = "neutral";
            String position = "center";
            
            if (parts.length >= 3 && !parts[2].equals("at")) {
                expression = parts[2];
            }
            
            for (int j = 0; j < parts.length; j++) {
                if (parts[j].equals("at") && j + 1 < parts.length) {
                    position = parts[j + 1];
                    break;
                }
            }
            
            cachedCommands.add(new ShowCommand(character, expression, position));
        }
    }

    private void parseMusicCommand(String line) {
        String[] parts = line.split("\\s+");
        
        if (parts.length >= 2) {
            String action = parts[1];
            String musicName = parts.length >= 3 ? parts[2] : "";
            cachedCommands.add(new MusicCommand(action, musicName));
        }
    }

    private int parseChoiceBlock(String[] lines, int startIndex) {
        String line = lines[startIndex];
        
        int firstQuote = line.indexOf("\"");
        int secondQuote = line.indexOf("\"", firstQuote + 1);
        String prompt = "";
        
        if (firstQuote >= 0 && secondQuote > firstQuote) {
            prompt = line.substring(firstQuote + 1, secondQuote);
        }
        
        Map<String, String> choices = new LinkedHashMap<>();
        int i = startIndex + 1;
        
        while (i < lines.length) {
            String optionLine = lines[i].trim();
            
            if (optionLine.equals("}")) {
                i++;
                break;
            }
            
            if (optionLine.contains("\"") && optionLine.contains("->")) {
                int quote1 = optionLine.indexOf("\"");
                int quote2 = optionLine.indexOf("\"", quote1 + 1);
                int arrowPos = optionLine.indexOf("->");
                
                if (quote1 >= 0 && quote2 > quote1 && arrowPos > 0) {
                    String optionText = optionLine.substring(quote1 + 1, quote2);
                    String jumpTarget = optionLine.substring(arrowPos + 2).trim();
                    
                    if (jumpTarget.startsWith("jump ")) {
                        jumpTarget = jumpTarget.substring(5).trim();
                    }
                    
                    choices.put(optionText, jumpTarget);
                }
            }
            
            i++;
        }
        
        if (!choices.isEmpty()) {
            cachedCommands.add(new ChoiceCommand(prompt, choices));
        }
        
        return i;
    }

    private void parseDialogue(String line) {
        int splitIndex = line.indexOf(":");
        String speaker = line.substring(0, splitIndex).trim();
        String text = line.substring(splitIndex + 1).replace("\"", "").trim();
        cachedCommands.add(new DialogueCommand(speaker, text));
    }
    
    // Save current state to history before executing dialogue
    private void saveToHistory() {
        HistoryEntry entry = new HistoryEntry(
            executionIndex,
            currentBackground,
            currentCharacters,
            currentMusic
        );
        
        historyStack.push(entry);
        
        // Limit history size
        while (historyStack.size() > maxHistorySize) {
            historyStack.remove(0);
        }
        
        // Clear forward stack when new action is taken
        forwardStack.clear();
    }
    
    // Track visual state changes
    private void trackStateChange(Command cmd) {
        if (cmd instanceof SceneCommand) {
            currentBackground = ((SceneCommand) cmd).getSceneName();
            currentCharacters.clear();
        } else if (cmd instanceof ShowCommand) {
            ShowCommand show = (ShowCommand) cmd;
            currentCharacters.put(show.getCharacterName(), 
                new String[]{show.getExpression(), show.getPosition()});
        } else if (cmd instanceof MusicCommand) {
            MusicCommand music = (MusicCommand) cmd;
            if (music.getAction().equals("play")) {
                currentMusic = music.getMusicName();
            } else if (music.getAction().equals("stop")) {
                currentMusic = null;
            }
        }
    }

    public void advance(VisualManager visuals) {
        if (waitingForChoice) {
            return;
        }
        
        if (executionIndex < cachedCommands.size()) {
            Command cmd = cachedCommands.get(executionIndex);

            if (cmd instanceof JumpCommand) {
                String targetLabel = ((JumpCommand) cmd).getLabelName();
                jumpToLabel(targetLabel);
                return;
            }
            
            if (cmd instanceof ChoiceCommand) {
                currentChoice = (ChoiceCommand) cmd;
                waitingForChoice = true;
                visuals.clearDialogue();
                Gdx.app.log("AVS", "Waiting for player choice...");
                return;
            }
            
            // Save history before dialogue commands
            if (cmd instanceof DialogueCommand) {
                saveToHistory();
                seenDialogues.add(executionIndex);
            }
            
            // Track state changes
            trackStateChange(cmd);

            // Execute the command
            if (audioManager != null) {
                cmd.execute(visuals, audioManager);
            } else {
                cmd.execute(visuals);
            }
            
            executionIndex++;
        } else {
            Gdx.app.log("AVS", "End of Script.");
        }
    }
    
    /**
     * Rollback to previous dialogue (like Ren'Py's scroll wheel up)
     */
    public boolean rollback(VisualManager visuals) {
        if (historyStack.isEmpty()) {
            Gdx.app.log("AVS", "No history to rollback to.");
            return false;
        }
        
        // Save current state for potential rollforward
        if (executionIndex > 0) {
            HistoryEntry currentEntry = new HistoryEntry(
                executionIndex,
                currentBackground,
                currentCharacters,
                currentMusic
            );
            forwardStack.push(currentEntry);
        }
        
        // Pop and restore previous state
        HistoryEntry previous = historyStack.pop();
        restoreState(previous, visuals);
        
        Gdx.app.log("AVS", "Rolled back to command index: " + executionIndex);
        return true;
    }
    
    /**
     * Roll forward to next seen dialogue (like Ren'Py's scroll wheel down)
     */
    public boolean rollforward(VisualManager visuals) {
        if (forwardStack.isEmpty()) {
            Gdx.app.log("AVS", "No forward history available.");
            return false;
        }
        
        // Save current state for potential rollback
        saveToHistory();
        
        // Pop and restore forward state
        HistoryEntry next = forwardStack.pop();
        
        // Only allow rollforward to seen dialogues
        if (!seenDialogues.contains(next.commandIndex)) {
            Gdx.app.log("AVS", "Cannot rollforward - dialogue not yet seen.");
            historyStack.pop();
            return false;
        }
        
        restoreState(next, visuals);
        
        Gdx.app.log("AVS", "Rolled forward to command index: " + executionIndex);
        return true;
    }
    
    /**
     * Restore visual state from a history entry
     */
    private void restoreState(HistoryEntry entry, VisualManager visuals) {
        executionIndex = entry.commandIndex;
        currentBackground = entry.backgroundName;
        currentCharacters = new HashMap<>(entry.characterStates);
        currentMusic = entry.currentMusicName;
        
        // Restore background
        if (currentBackground != null) {
            visuals.setBackground(currentBackground);
        }
        
        // Restore characters
        visuals.clearAllCharacters();
        for (Map.Entry<String, String[]> charEntry : currentCharacters.entrySet()) {
            String name = charEntry.getKey();
            String[] state = charEntry.getValue();
            visuals.showCharacter(name, state[0], state[1]);
        }
        
        // Restore music
        if (audioManager != null) {
            if (currentMusic != null) {
                audioManager.playMusic(currentMusic);
            } else {
                audioManager.stopMusic();
            }
        }
        
        // Execute the dialogue command at this position
        if (executionIndex < cachedCommands.size()) {
            Command cmd = cachedCommands.get(executionIndex);
            if (cmd instanceof DialogueCommand) {
                cmd.execute(visuals);
            }
        }
        
        // Reset choice state
        waitingForChoice = false;
        currentChoice = null;
    }
    
    public boolean canRollback() {
        return !historyStack.isEmpty();
    }
    
    public boolean canRollforward() {
        return !forwardStack.isEmpty();
    }
    
    public int getHistorySize() {
        return historyStack.size();
    }

    public void jumpToLabel(String labelName) {
        if (labelPositions.containsKey(labelName)) {
            executionIndex = labelPositions.get(labelName);
            Gdx.app.log("AVS", "Jumped to label: " + labelName);
        } else {
            Gdx.app.error("AVS", "Label not found: " + labelName);
        }
    }

    public boolean isWaitingForChoice() {
        return waitingForChoice;
    }

    public ChoiceCommand getCurrentChoice() {
        return currentChoice;
    }

    public void selectChoice(int choiceIndex) {
        if (currentChoice != null) {
            List<String> options = new ArrayList<>(currentChoice.getChoices().keySet());
            
            if (choiceIndex >= 0 && choiceIndex < options.size()) {
                String selectedOption = options.get(choiceIndex);
                String targetLabel = currentChoice.getChoices().get(selectedOption);
                
                Gdx.app.log("AVS", "Selected: " + selectedOption + " -> " + targetLabel);
                
                waitingForChoice = false;
                currentChoice = null;
                executionIndex++;
                
                jumpToLabel(targetLabel);
            }
        }
    }
}
