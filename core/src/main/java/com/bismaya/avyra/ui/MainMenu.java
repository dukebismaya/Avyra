package com.bismaya.avyra.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.bismaya.avyra.GameState;
import com.bismaya.avyra.audio.AudioManager;
import com.bismaya.avyra.settings.SettingsManager;

/**
 * Main menu screen with Start, Settings, About, and Quit options
 */
public class MainMenu {
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout glyphLayout;
    
    // Fonts
    private BitmapFont titleFont;
    private BitmapFont menuFont;
    private BitmapFont smallFont;
    
    // Background
    private Texture backgroundTexture;
    
    // Menu items
    private static final String[] MAIN_MENU_ITEMS = {"Start Game", "Settings", "About", "Quit"};
    private static final String[] SETTINGS_TABS = {"Audio", "Graphics", "Back"};
    
    private int hoveredItem = -1;
    private int selectedSettingsTab = 0; // 0 = Audio, 1 = Graphics
    
    // Slider tracking
    private int draggingSlider = -1; // -1 = none, 0 = master, 1 = music, 2 = sound
    
    // Settings
    private final SettingsManager settings;
    private final AudioManager audioManager;
    
    // About text
    private static final String ABOUT_TEXT = 
        "AVYRA ENGINE v1.0\n\n" +
        "A visual novel engine built with LibGDX\n\n" +
        "Developed by Knox & Bismaya\n\n" +
        "Features:\n" +
        "- High-quality text rendering with FreeType\n" +
        "- Audio system with music and sound effects\n" +
        "- Sprite and background management\n" +
        "- Choice-based branching narratives\n" +
        "- AVS script format for easy story creation\n\n" +
        "Currently Running: Caer Entropy\n" +
        "(Ported from Ren'Py)\n\n" +
        "Press ESC or click anywhere to return";

    public MainMenu(SettingsManager settings, AudioManager audioManager) {
        this.settings = settings;
        this.audioManager = audioManager;
        
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        glyphLayout = new GlyphLayout();
        
        initializeFonts();
        loadBackground();
    }
    
    private void initializeFonts() {
        FileHandle fontFile = Gdx.files.internal("fonts/default.ttf");
        
        if (fontFile.exists()) {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(fontFile);
            FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
            
            // Title font (large)
            parameter.size = 72;
            parameter.color = Color.WHITE;
            parameter.borderWidth = 3;
            parameter.borderColor = new Color(0.2f, 0.1f, 0.3f, 1f);
            parameter.shadowOffsetX = 3;
            parameter.shadowOffsetY = 3;
            parameter.shadowColor = new Color(0, 0, 0, 0.5f);
            titleFont = generator.generateFont(parameter);
            
            // Menu item font
            parameter.size = 36;
            parameter.borderWidth = 2;
            parameter.shadowOffsetX = 2;
            parameter.shadowOffsetY = 2;
            menuFont = generator.generateFont(parameter);
            
            // Small font for settings values
            parameter.size = 28;
            parameter.borderWidth = 1;
            parameter.shadowOffsetX = 1;
            parameter.shadowOffsetY = 1;
            smallFont = generator.generateFont(parameter);
            
            generator.dispose();
        } else {
            // Fallback fonts
            titleFont = new BitmapFont();
            titleFont.getData().setScale(4f);
            menuFont = new BitmapFont();
            menuFont.getData().setScale(2f);
            smallFont = new BitmapFont();
            smallFont.getData().setScale(1.5f);
        }
    }
    
    private void loadBackground() {
        // Try to load a menu background
        String[] paths = {"graphics/menu_bg.png", "graphics/cg1.png", "graphics/black.png"};
        for (String path : paths) {
            FileHandle file = Gdx.files.internal(path);
            if (file.exists()) {
                backgroundTexture = new Texture(file);
                break;
            }
        }
    }
    
    public GameState render(GameState currentState) {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1);
        
        // Draw background
        batch.begin();
        if (backgroundTexture != null) {
            // Draw with darkening overlay effect
            batch.setColor(0.3f, 0.3f, 0.4f, 1f);
            batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            batch.setColor(Color.WHITE);
        }
        batch.end();
        
        switch (currentState) {
            case MAIN_MENU:
                return renderMainMenu();
            case SETTINGS:
                return renderSettings();
            case ABOUT:
                return renderAbout();
            default:
                return currentState;
        }
    }
    
    private GameState renderMainMenu() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Update hovered item
        updateHoveredItem(MAIN_MENU_ITEMS.length, screenHeight);
        
        // Draw title
        batch.begin();
        glyphLayout.setText(titleFont, "AVYRA");
        float titleX = (screenWidth - glyphLayout.width) / 2;
        float titleY = screenHeight * 0.8f;
        titleFont.draw(batch, "AVYRA", titleX, titleY);
        
        // Draw subtitle
        glyphLayout.setText(smallFont, "Visual Novel Engine");
        smallFont.draw(batch, "Visual Novel Engine", 
            (screenWidth - glyphLayout.width) / 2, titleY - 60);
        batch.end();
        
        // Draw menu items
        drawMenuItems(MAIN_MENU_ITEMS, screenHeight * 0.5f);
        
        // Handle click
        if (Gdx.input.justTouched() && hoveredItem >= 0) {
            switch (hoveredItem) {
                case 0: return GameState.GAMEPLAY;  // Start Game
                case 1: return GameState.SETTINGS;  // Settings
                case 2: return GameState.ABOUT;     // About
                case 3: Gdx.app.exit(); break;      // Quit
            }
        }
        
        return GameState.MAIN_MENU;
    }
    
    private GameState renderSettings() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Draw title
        batch.begin();
        glyphLayout.setText(titleFont, "SETTINGS");
        titleFont.draw(batch, "SETTINGS", (screenWidth - glyphLayout.width) / 2, screenHeight * 0.9f);
        batch.end();
        
        // Draw tabs
        float tabY = screenHeight * 0.75f;
        float tabWidth = 200;
        float tabHeight = 50;
        float tabBottom = tabY - tabHeight / 2;
        float tabSpacing = 50;
        float totalTabWidth = SETTINGS_TABS.length * tabWidth + (SETTINGS_TABS.length - 1) * tabSpacing;
        float tabStartX = (screenWidth - totalTabWidth) / 2;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        // Draw tab buttons
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        int hoveredTab = -1;
        for (int i = 0; i < SETTINGS_TABS.length; i++) {
            float x = tabStartX + i * (tabWidth + tabSpacing);
            boolean hovered = mouseX >= x && mouseX <= x + tabWidth && 
                             mouseY >= tabBottom && mouseY <= tabBottom + tabHeight;
            if (hovered) hoveredTab = i;
            
            if (i == selectedSettingsTab || hovered) {
                shapeRenderer.setColor(0.3f, 0.5f, 0.8f, 0.9f);
            } else {
                shapeRenderer.setColor(0.15f, 0.15f, 0.25f, 0.85f);
            }
            shapeRenderer.rect(x, tabBottom, tabWidth, tabHeight);
        }
        shapeRenderer.end();
        
        // Tab labels
        batch.begin();
        for (int i = 0; i < SETTINGS_TABS.length; i++) {
            float x = tabStartX + i * (tabWidth + tabSpacing);
            glyphLayout.setText(menuFont, SETTINGS_TABS[i]);
            float tabTextY = tabBottom + (tabHeight + glyphLayout.height) / 2;
            menuFont.draw(batch, SETTINGS_TABS[i], x + (tabWidth - glyphLayout.width) / 2, tabTextY);
        }
        batch.end();
        
        // Handle tab click
        if (Gdx.input.justTouched() && hoveredTab >= 0) {
            if (hoveredTab == 2) { // Back
                settings.saveSettings();
                return GameState.MAIN_MENU;
            }
            selectedSettingsTab = hoveredTab;
        }
        
        // Draw settings content based on selected tab
        if (selectedSettingsTab == 0) {
            renderAudioSettings(screenWidth, screenHeight);
        } else if (selectedSettingsTab == 1) {
            renderGraphicsSettings(screenWidth, screenHeight);
        }
        
        // ESC to go back
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            settings.saveSettings();
            return GameState.MAIN_MENU;
        }
        
        return GameState.SETTINGS;
    }
    
    private void renderAudioSettings(float screenWidth, float screenHeight) {
        float startY = screenHeight * 0.55f;
        float sliderWidth = 350;
        float sliderHeight = 16;
        float labelX = screenWidth * 0.25f;
        float sliderX = screenWidth * 0.45f;
        float spacing = 90;
        
        String[] labels = {"Master Volume", "Music Volume", "Sound Volume"};
        float[] values = {
            settings.getMasterVolume(),
            settings.getMusicVolume(),
            settings.getSoundVolume()
        };
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        for (int i = 0; i < labels.length; i++) {
            float y = startY - i * spacing;
            
            // Label
            batch.begin();
            menuFont.draw(batch, labels[i], labelX, y + 12);
            batch.end();
            
            // Slider background
            Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0.15f, 0.15f, 0.25f, 0.9f);
            shapeRenderer.rect(sliderX, y - sliderHeight / 2 - 5, sliderWidth, sliderHeight + 10);
            
            // Slider track
            shapeRenderer.setColor(0.3f, 0.3f, 0.4f, 1f);
            shapeRenderer.rect(sliderX + 5, y - sliderHeight / 2, sliderWidth - 10, sliderHeight);
            
            // Slider fill
            shapeRenderer.setColor(0.4f, 0.6f, 1f, 1f);
            shapeRenderer.rect(sliderX + 5, y - sliderHeight / 2, (sliderWidth - 10) * values[i], sliderHeight);
            
            // Slider handle
            float handleX = sliderX + 5 + (sliderWidth - 10) * values[i] - 8;
            shapeRenderer.setColor(1f, 1f, 1f, 1f);
            shapeRenderer.rect(handleX, y - sliderHeight - 4, 16, sliderHeight * 2 + 8);
            shapeRenderer.end();
            
            // Slider border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(0.5f, 0.5f, 0.6f, 1f);
            shapeRenderer.rect(sliderX, y - sliderHeight / 2 - 5, sliderWidth, sliderHeight + 10);
            shapeRenderer.end();
            
            // Value percentage
            batch.begin();
            String percent = (int)(values[i] * 100) + "%";
            glyphLayout.setText(smallFont, percent);
            smallFont.draw(batch, percent, sliderX + sliderWidth + 25, y + 10);
            batch.end();
            
            // Slider interaction
            boolean overSlider = mouseX >= sliderX && mouseX <= sliderX + sliderWidth &&
                                mouseY >= y - sliderHeight - 10 && mouseY <= y + sliderHeight + 10;
            
            if (Gdx.input.isTouched() && (draggingSlider == i || (overSlider && draggingSlider == -1))) {
                draggingSlider = i;
                float newValue = (mouseX - sliderX - 5) / (sliderWidth - 10);
                newValue = Math.max(0, Math.min(1, newValue));
                
                switch (i) {
                    case 0: 
                        settings.setMasterVolume(newValue);
                        audioManager.setMusicVolume(settings.getEffectiveMusicVolume());
                        break;
                    case 1: 
                        settings.setMusicVolume(newValue);
                        audioManager.setMusicVolume(settings.getEffectiveMusicVolume());
                        break;
                    case 2: 
                        settings.setSoundVolume(newValue);
                        audioManager.setSoundVolume(settings.getEffectiveSoundVolume());
                        break;
                }
            }
        }
        
        if (!Gdx.input.isTouched()) {
            draggingSlider = -1;
        }
    }
    
    private void renderGraphicsSettings(float screenWidth, float screenHeight) {
        float startY = screenHeight * 0.55f;
        float labelX = screenWidth * 0.25f;
        float valueX = screenWidth * 0.55f;
        float spacing = 90;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        // Resolution selector
        float y = startY;
        float rowHeight = 40;
        float rowBottom = y - rowHeight / 2;
        
        // Resolution label
        batch.begin();
        glyphLayout.setText(menuFont, "Resolution");
        float resLabelY = rowBottom + (rowHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, "Resolution", labelX, resLabelY);
        batch.end();
        
        // Left/Right arrows for resolution
        float arrowSize = 30;
        float resTextWidth = 180;
        
        // Left arrow
        float leftArrowX = valueX;
        boolean leftHovered = mouseX >= leftArrowX && mouseX <= leftArrowX + arrowSize &&
                             mouseY >= rowBottom && mouseY <= rowBottom + rowHeight;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(leftHovered ? new Color(0.4f, 0.6f, 1f, 1f) : new Color(0.3f, 0.3f, 0.4f, 1f));
        shapeRenderer.triangle(
            leftArrowX + arrowSize, y + 15,
            leftArrowX + arrowSize, y - 15,
            leftArrowX, y
        );
        shapeRenderer.end();
        
        // Resolution text background
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.15f, 0.15f, 0.25f, 0.9f);
        shapeRenderer.rect(leftArrowX + arrowSize + 10, rowBottom, resTextWidth, rowHeight);
        shapeRenderer.end();
        
        // Resolution text
        batch.begin();
        String resText = settings.getResolutionString();
        glyphLayout.setText(smallFont, resText);
        float resTextY = rowBottom + (rowHeight + glyphLayout.height) / 2;
        smallFont.draw(batch, resText, leftArrowX + arrowSize + 10 + (resTextWidth - glyphLayout.width) / 2, resTextY);
        batch.end();
        
        // Right arrow
        float rightArrowX = leftArrowX + arrowSize + resTextWidth + 20;
        boolean rightHovered = mouseX >= rightArrowX && mouseX <= rightArrowX + arrowSize &&
                              mouseY >= rowBottom && mouseY <= rowBottom + rowHeight;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(rightHovered ? new Color(0.4f, 0.6f, 1f, 1f) : new Color(0.3f, 0.3f, 0.4f, 1f));
        shapeRenderer.triangle(
            rightArrowX, y + 15,
            rightArrowX, y - 15,
            rightArrowX + arrowSize, y
        );
        shapeRenderer.end();
        
        // Resolution click handling
        if (Gdx.input.justTouched()) {
            int currentIndex = settings.getResolutionIndex();
            if (leftHovered && currentIndex > 0) {
                settings.setResolutionByIndex(currentIndex - 1);
            } else if (rightHovered && currentIndex < SettingsManager.RESOLUTIONS.length - 1) {
                settings.setResolutionByIndex(currentIndex + 1);
            }
        }
        
        // Fullscreen toggle
        y -= spacing;
        float toggleX = valueX;
        float toggleWidth = 100;
        float toggleHeight = 40;
        float buttonBottom = y - toggleHeight / 2;
        
        batch.begin();
        glyphLayout.setText(menuFont, "Fullscreen");
        float labelTextY = buttonBottom + (toggleHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, "Fullscreen", labelX, labelTextY);
        batch.end();
        
        boolean fullscreenHovered = mouseX >= toggleX && mouseX <= toggleX + toggleWidth &&
                                   mouseY >= buttonBottom && mouseY <= buttonBottom + toggleHeight;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(settings.isFullscreen() ? new Color(0.2f, 0.6f, 0.2f, 1f) : new Color(0.6f, 0.2f, 0.2f, 1f));
        shapeRenderer.rect(toggleX, buttonBottom, toggleWidth, toggleHeight);
        shapeRenderer.end();
        
        // Toggle border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(fullscreenHovered ? Color.WHITE : new Color(0.5f, 0.5f, 0.5f, 1f));
        shapeRenderer.rect(toggleX, buttonBottom, toggleWidth, toggleHeight);
        shapeRenderer.end();
        
        batch.begin();
        String toggleText = settings.isFullscreen() ? "ON" : "OFF";
        glyphLayout.setText(menuFont, toggleText);
        float toggleTextY = buttonBottom + (toggleHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, toggleText, toggleX + (toggleWidth - glyphLayout.width) / 2, toggleTextY);
        batch.end();
        
        if (Gdx.input.justTouched() && fullscreenHovered) {
            settings.setFullscreen(!settings.isFullscreen());
        }
        
        // VSync toggle
        y -= spacing;
        buttonBottom = y - toggleHeight / 2;
        
        batch.begin();
        glyphLayout.setText(menuFont, "VSync");
        labelTextY = buttonBottom + (toggleHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, "VSync", labelX, labelTextY);
        batch.end();
        
        boolean vsyncHovered = mouseX >= toggleX && mouseX <= toggleX + toggleWidth &&
                              mouseY >= buttonBottom && mouseY <= buttonBottom + toggleHeight;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(settings.isVsync() ? new Color(0.2f, 0.6f, 0.2f, 1f) : new Color(0.6f, 0.2f, 0.2f, 1f));
        shapeRenderer.rect(toggleX, buttonBottom, toggleWidth, toggleHeight);
        shapeRenderer.end();
        
        // Toggle border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(vsyncHovered ? Color.WHITE : new Color(0.5f, 0.5f, 0.5f, 1f));
        shapeRenderer.rect(toggleX, buttonBottom, toggleWidth, toggleHeight);
        shapeRenderer.end();
        
        batch.begin();
        toggleText = settings.isVsync() ? "ON" : "OFF";
        glyphLayout.setText(menuFont, toggleText);
        toggleTextY = buttonBottom + (toggleHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, toggleText, toggleX + (toggleWidth - glyphLayout.width) / 2, toggleTextY);
        batch.end();
        
        if (Gdx.input.justTouched() && vsyncHovered) {
            settings.setVsync(!settings.isVsync());
        }
        
        // Apply button
        y -= spacing * 1.5f;
        float buttonWidth = 200;
        float buttonHeight = 50;
        float buttonX = (screenWidth - buttonWidth) / 2;
        float applyButtonBottom = y - buttonHeight / 2;
        
        boolean applyHovered = mouseX >= buttonX && mouseX <= buttonX + buttonWidth &&
                              mouseY >= applyButtonBottom && mouseY <= applyButtonBottom + buttonHeight;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(applyHovered ? new Color(0.4f, 0.7f, 0.4f, 1f) : new Color(0.2f, 0.5f, 0.2f, 1f));
        shapeRenderer.rect(buttonX, applyButtonBottom, buttonWidth, buttonHeight);
        shapeRenderer.end();
        
        batch.begin();
        glyphLayout.setText(menuFont, "Apply");
        float applyTextY = applyButtonBottom + (buttonHeight + glyphLayout.height) / 2;
        menuFont.draw(batch, "Apply", buttonX + (buttonWidth - glyphLayout.width) / 2, applyTextY);
        batch.end();
        
        if (Gdx.input.justTouched() && applyHovered) {
            applyGraphicsSettings();
        }
    }
    
    // Note: buttonBottom is used in renderGraphicsSettings to calculate button Y positions consistently
    
    private void applyGraphicsSettings() {
        settings.saveSettings();
        
        if (settings.isFullscreen()) {
            Graphics.DisplayMode displayMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(displayMode);
        } else {
            Gdx.graphics.setWindowedMode(settings.getScreenWidth(), settings.getScreenHeight());
        }
        
        Gdx.graphics.setVSync(settings.isVsync());
        
        // Update projection matrices after resize
        updateProjection();
        
        Gdx.app.log("Settings", "Graphics settings applied: " + settings.getResolutionString() + 
                   " Fullscreen: " + settings.isFullscreen() + " VSync: " + settings.isVsync());
    }
    
    /**
     * Update projection matrices after resolution change
     */
    public void updateProjection() {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        
        Gdx.app.log("MainMenu", "Projection updated to: " + width + "x" + height);
    }
    
    private GameState renderAbout() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Draw semi-transparent background
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.85f);
        float boxWidth = screenWidth * 0.7f;
        float boxHeight = screenHeight * 0.7f;
        shapeRenderer.rect((screenWidth - boxWidth) / 2, (screenHeight - boxHeight) / 2, boxWidth, boxHeight);
        shapeRenderer.end();
        
        // Draw border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.5f, 0.5f, 0.7f, 1f);
        shapeRenderer.rect((screenWidth - boxWidth) / 2, (screenHeight - boxHeight) / 2, boxWidth, boxHeight);
        shapeRenderer.end();
        
        // Draw about text
        batch.begin();
        float textX = (screenWidth - boxWidth) / 2 + 40;
        float textY = (screenHeight + boxHeight) / 2 - 40;
        
        glyphLayout.setText(smallFont, ABOUT_TEXT, Color.WHITE, boxWidth - 80, Align.left, true);
        smallFont.draw(batch, glyphLayout, textX, textY);
        batch.end();
        
        // ESC or click to return
        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            return GameState.MAIN_MENU;
        }
        
        return GameState.ABOUT;
    }
    
    private void updateHoveredItem(int itemCount, float screenHeight) {
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        float screenWidth = Gdx.graphics.getWidth();
        
        float startY = screenHeight * 0.5f;
        float itemHeight = 50;
        float itemSpacing = 20;
        float itemWidth = 300;
        float itemX = (screenWidth - itemWidth) / 2;
        
        hoveredItem = -1;
        for (int i = 0; i < itemCount; i++) {
            float y = startY - i * (itemHeight + itemSpacing);
            if (mouseX >= itemX && mouseX <= itemX + itemWidth &&
                mouseY >= y - itemHeight/2 && mouseY <= y + itemHeight/2) {
                hoveredItem = i;
                break;
            }
        }
    }
    
    private void drawMenuItems(String[] items, float startY) {
        float screenWidth = Gdx.graphics.getWidth();
        float itemHeight = 50;
        float itemSpacing = 20;
        float itemWidth = 300;
        float itemX = (screenWidth - itemWidth) / 2;
        
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        
        for (int i = 0; i < items.length; i++) {
            float y = startY - i * (itemHeight + itemSpacing);
            
            // Draw button background
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            if (i == hoveredItem) {
                shapeRenderer.setColor(0.3f, 0.5f, 0.8f, 0.9f);
            } else {
                shapeRenderer.setColor(0.15f, 0.15f, 0.25f, 0.85f);
            }
            shapeRenderer.rect(itemX, y - itemHeight/2, itemWidth, itemHeight);
            shapeRenderer.end();
            
            // Draw border
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(0.5f, 0.5f, 0.7f, 1f);
            shapeRenderer.rect(itemX, y - itemHeight/2, itemWidth, itemHeight);
            shapeRenderer.end();
            
            // Draw text
            batch.begin();
            glyphLayout.setText(menuFont, items[i]);
            float textX = itemX + (itemWidth - glyphLayout.width) / 2;
            float textY = y + glyphLayout.height / 2;
            menuFont.draw(batch, items[i], textX, textY);
            batch.end();
        }
    }
    
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        titleFont.dispose();
        menuFont.dispose();
        smallFont.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
