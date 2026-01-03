package com.bismaya.avyra;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.bismaya.avyra.audio.AudioManager;
import com.bismaya.avyra.graphics.VisualManager;
import com.bismaya.avyra.logic.ScriptParser;
import com.bismaya.avyra.logic.commands.ChoiceCommand;
import com.bismaya.avyra.settings.SettingsManager;
import com.bismaya.avyra.ui.MainMenu;

import java.util.ArrayList;
import java.util.List;

public class AvyraMain extends ApplicationAdapter {
    // Core systems
    private ScriptParser parser;
    private VisualManager visuals;
    private AudioManager audio;
    private SettingsManager settings;
    private MainMenu mainMenu;
    
    // Game state
    private GameState currentState = GameState.MAIN_MENU;
    private boolean gameInitialized = false;
    
    // Choice rendering
    private ShapeRenderer shapeRenderer;
    private SpriteBatch uiBatch;
    private BitmapFont choiceFont;
    private GlyphLayout glyphLayout;
    private int hoveredChoice = -1;

    @Override
    public void create() {
        Gdx.app.log("Avyra", "Engine initializing...");
        
        // Initialize settings first
        settings = new SettingsManager();
        
        // Initialize audio
        audio = new AudioManager();
        audio.setMusicVolume(settings.getEffectiveMusicVolume());
        audio.setSoundVolume(settings.getEffectiveSoundVolume());
        
        // Initialize main menu
        mainMenu = new MainMenu(settings, audio);
        
        // Initialize UI components for choice rendering
        shapeRenderer = new ShapeRenderer();
        uiBatch = new SpriteBatch();
        choiceFont = new BitmapFont();
        choiceFont.getData().setScale(1.5f);
        glyphLayout = new GlyphLayout();
        
        // Apply saved graphics settings
        applyGraphicsSettings();
        
        Gdx.app.log("Avyra", "Engine initialized! Starting at Main Menu.");
    }
    
    private void applyGraphicsSettings() {
        if (settings.isFullscreen()) {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        } else {
            Gdx.graphics.setWindowedMode(settings.getScreenWidth(), settings.getScreenHeight());
        }
        Gdx.graphics.setVSync(settings.isVsync());
    }
    
    private void initializeGame() {
        if (gameInitialized) return;
        
        // Initialize visual manager
        visuals = new VisualManager();
        
        // Initialize and parse script
        parser = new ScriptParser();
        parser.setAudioManager(audio);
        
        // Load the Caer Entropy port
        parser.parse("caer_entropy.avs");
        
        gameInitialized = true;
        Gdx.app.log("Avyra", "Game initialized - Loaded: Caer Entropy");
    }

    @Override
    public void render() {
        switch (currentState) {
            case MAIN_MENU:
            case SETTINGS:
            case ABOUT:
                currentState = mainMenu.render(currentState);
                break;
                
            case GAMEPLAY:
                renderGameplay();
                break;
                
            case PAUSED:
                renderPauseMenu();
                break;
        }
    }
    
    private void renderGameplay() {
        // Initialize game on first gameplay render
        if (!gameInitialized) {
            initializeGame();
        }
        
        // Draw the visuals
        visuals.render();
        
        // Draw rollback indicator if history is available
        renderRollbackIndicator();
        
        // Handle ESC to pause/return to menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            currentState = GameState.PAUSED;
            return;
        }
        
        // Handle rollback/rollforward (like Ren'Py)
        // Mouse scroll wheel: up = rollback, down = rollforward
        float scrollY = Gdx.input.getDeltaY();
        
        // Page Up / Mouse Scroll Up = Rollback
        if (Gdx.input.isKeyJustPressed(Input.Keys.PAGE_UP) || 
            Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            if (!parser.isWaitingForChoice()) {
                parser.rollback(visuals);
            }
            return;
        }
        
        // Page Down / Mouse Scroll Down = Rollforward (only to seen dialogues)
        if (Gdx.input.isKeyJustPressed(Input.Keys.PAGE_DOWN) || 
            Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            if (!parser.isWaitingForChoice()) {
                parser.rollforward(visuals);
            }
            return;
        }
        
        // Handle choice or normal input
        if (parser.isWaitingForChoice()) {
            renderChoiceMenu();
            handleChoiceInput();
        } else {
            if (Gdx.input.justTouched()) {
                parser.advance(visuals);
            }
        }
    }
    
    private void renderRollbackIndicator() {
        // Show small indicators for rollback/rollforward availability
        float screenHeight = Gdx.graphics.getHeight();
        float screenWidth = Gdx.graphics.getWidth();
        
        uiBatch.begin();
        choiceFont.getData().setScale(1f);
        
        // Show history count and controls hint at top
        if (parser.canRollback() || parser.canRollforward()) {
            String hint = "";
            if (parser.canRollback()) {
                hint += "[UP/PgUp] Back ";
            }
            if (parser.canRollforward()) {
                hint += "[DOWN/PgDn] Forward ";
            }
            hint += "| History: " + parser.getHistorySize();
            
            choiceFont.setColor(1f, 1f, 1f, 0.5f);
            choiceFont.draw(uiBatch, hint, 20, screenHeight - 20);
            choiceFont.setColor(1f, 1f, 1f, 1f);
        }
        
        choiceFont.getData().setScale(1.5f);
        uiBatch.end();
    }
    
    private void renderPauseMenu() {
        // First render the game in background
        if (gameInitialized) {
            visuals.render();
        }
        
        // Draw pause overlay
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, screenWidth, screenHeight);
        shapeRenderer.end();
        
        // Pause menu options
        String[] options = {"Resume", "Settings", "Main Menu", "Quit"};
        float itemHeight = 50;
        float itemSpacing = 20;
        float itemWidth = 300;
        float itemX = (screenWidth - itemWidth) / 2;
        float startY = screenHeight / 2 + (options.length * (itemHeight + itemSpacing)) / 2;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        int hoveredOption = -1;
        
        for (int i = 0; i < options.length; i++) {
            float y = startY - i * (itemHeight + itemSpacing);
            
            boolean hovered = mouseX >= itemX && mouseX <= itemX + itemWidth &&
                             mouseY >= y - itemHeight/2 && mouseY <= y + itemHeight/2;
            if (hovered) hoveredOption = i;
            
            // Draw button
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(hovered ? new Color(0.3f, 0.5f, 0.8f, 0.9f) : new Color(0.15f, 0.15f, 0.25f, 0.85f));
            shapeRenderer.rect(itemX, y - itemHeight/2, itemWidth, itemHeight);
            shapeRenderer.end();
            
            // Draw border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(0.5f, 0.5f, 0.7f, 1f);
            shapeRenderer.rect(itemX, y - itemHeight/2, itemWidth, itemHeight);
            shapeRenderer.end();
            
            // Draw text
            uiBatch.begin();
            glyphLayout.setText(choiceFont, options[i]);
            float textX = itemX + (itemWidth - glyphLayout.width) / 2;
            float textY = y + glyphLayout.height / 2;
            choiceFont.draw(uiBatch, options[i], textX, textY);
            uiBatch.end();
        }
        
        // Draw "PAUSED" title
        uiBatch.begin();
        choiceFont.getData().setScale(2.5f);
        glyphLayout.setText(choiceFont, "PAUSED");
        choiceFont.draw(uiBatch, "PAUSED", (screenWidth - glyphLayout.width) / 2, startY + 100);
        choiceFont.getData().setScale(1.5f);
        uiBatch.end();
        
        // Handle clicks
        if (Gdx.input.justTouched() && hoveredOption >= 0) {
            switch (hoveredOption) {
                case 0: currentState = GameState.GAMEPLAY; break;  // Resume
                case 1: currentState = GameState.SETTINGS; break;  // Settings
                case 2:  // Main Menu
                    currentState = GameState.MAIN_MENU;
                    resetGame();
                    break;
                case 3: Gdx.app.exit(); break;  // Quit
            }
        }
        
        // ESC to resume
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            currentState = GameState.GAMEPLAY;
        }
    }
    
    private void resetGame() {
        if (visuals != null) {
            visuals.dispose();
            visuals = null;
        }
        parser = null;
        gameInitialized = false;
    }
    
    private void renderChoiceMenu() {
        ChoiceCommand choice = parser.getCurrentChoice();
        if (choice == null) return;
        
        List<String> options = new ArrayList<>(choice.getChoices().keySet());
        
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float boxWidth = Math.min(600, screenWidth * 0.6f);
        float boxHeight = 60;
        float spacing = 20;
        float startY = screenHeight / 2 + (options.size() * (boxHeight + spacing)) / 2;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        // Draw choice boxes
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        
        for (int i = 0; i < options.size(); i++) {
            float x = (screenWidth - boxWidth) / 2;
            float y = startY - i * (boxHeight + spacing);
            
            boolean hovered = mouseX >= x && mouseX <= x + boxWidth &&
                            mouseY >= y && mouseY <= y + boxHeight;
            
            if (hovered) {
                hoveredChoice = i;
            }
            
            // Draw box background
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            if (hovered) {
                shapeRenderer.setColor(0.3f, 0.5f, 0.8f, 0.9f);
            } else {
                shapeRenderer.setColor(0.1f, 0.1f, 0.3f, 0.85f);
            }
            shapeRenderer.rect(x, y, boxWidth, boxHeight);
            shapeRenderer.end();
            
            // Draw border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(x, y, boxWidth, boxHeight);
            shapeRenderer.end();
            
            // Draw choice text
            uiBatch.begin();
            glyphLayout.setText(choiceFont, options.get(i));
            float textX = x + (boxWidth - glyphLayout.width) / 2;
            float textY = y + boxHeight / 2 + glyphLayout.height / 2;
            choiceFont.draw(uiBatch, options.get(i), textX, textY);
            uiBatch.end();
        }
    }
    
    private void handleChoiceInput() {
        if (Gdx.input.justTouched() && hoveredChoice >= 0) {
            parser.selectChoice(hoveredChoice);
            hoveredChoice = -1;
        }
    }

    @Override
    public void resize(int width, int height) {
        Gdx.app.log("Avyra", "Window resized to: " + width + "x" + height);
        
        // Update all projection matrices
        if (uiBatch != null) {
            uiBatch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        }
        if (shapeRenderer != null) {
            shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        }
        if (mainMenu != null) {
            mainMenu.updateProjection();
        }
        if (visuals != null) {
            visuals.resize(width, height);
        }
    }

    @Override
    public void dispose() {
        if (mainMenu != null) mainMenu.dispose();
        if (visuals != null) visuals.dispose();
        if (audio != null) audio.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (uiBatch != null) uiBatch.dispose();
        if (choiceFont != null) choiceFont.dispose();
        settings.saveSettings();
    }
}
