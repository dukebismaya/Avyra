package com.bismaya.avyra.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.HashMap;
import java.util.Map;

public class VisualManager {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture currentBackground;
    private Map<String, Texture> characterSprites;
    private Map<String, String> spritePositions;
    
    // Text rendering
    private BitmapFont dialogueFont;
    private BitmapFont speakerFont;
    private GlyphLayout glyphLayout;
    
    // Current dialogue state
    private String currentSpeaker;
    private String currentText;
    private boolean showingDialogue;
    
    // UI Layout constants
    private static final float DIALOGUE_BOX_HEIGHT = 250f;
    private static final float DIALOGUE_PADDING = 40f;
    private static final float TEXT_PADDING = 40f;

    public VisualManager() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        characterSprites = new HashMap<>();
        spritePositions = new HashMap<>();
        glyphLayout = new GlyphLayout();
        
        initializeFonts();
    }
    
    private void initializeFonts() {
        // Check if we have a custom font file
        FileHandle fontFile = Gdx.files.internal("fonts/default.ttf");
        
        if (fontFile.exists()) {
            // Use FreeType to generate high-quality fonts
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(fontFile);
            FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
            
            // Dialogue text font - scaled for 1080p
            parameter.size = 32;
            parameter.color = Color.WHITE;
            parameter.borderWidth = 1;
            parameter.borderColor = Color.BLACK;
            dialogueFont = generator.generateFont(parameter);
            
            // Speaker name font (larger and bold)
            parameter.size = 38;
            parameter.borderWidth = 2;
            parameter.color = Color.CYAN;
            speakerFont = generator.generateFont(parameter);
            
            generator.dispose();
        } else {
            // Fallback to LibGDX default font
            dialogueFont = new BitmapFont();
            dialogueFont.getData().setScale(2f);
            speakerFont = new BitmapFont();
            speakerFont.getData().setScale(2.5f);
            speakerFont.setColor(Color.CYAN);
        }
    }

    public void setBackground(String textureName) {
        FileHandle file = resolveFile(textureName);

        if (file == null) {
            Gdx.app.error("VisualManager", "Could not find image: " + textureName);
            return;
        }

        if (currentBackground != null) {
            currentBackground.dispose();
        }
        currentBackground = new Texture(file);
        Gdx.app.log("VisualManager", "Background set to: " + textureName);
    }
    
    public void showCharacter(String name, String expression, String position) {
        String key = name + "_" + expression;
        FileHandle file = resolveFile(key);
        
        if (file == null) {
            // Try just the name without expression
            file = resolveFile(name);
        }
        
        if (file == null) {
            Gdx.app.error("VisualManager", "Could not find character sprite: " + key);
            return;
        }
        
        // Load or get cached sprite
        if (!characterSprites.containsKey(name)) {
            characterSprites.put(name, new Texture(file));
        }
        
        spritePositions.put(name, position);
        Gdx.app.log("VisualManager", "Showing character: " + name + " at " + position);
    }
    
    public void hideCharacter(String name) {
        spritePositions.remove(name);
        Gdx.app.log("VisualManager", "Hiding character: " + name);
    }
    
    public void clearAllCharacters() {
        spritePositions.clear();
        Gdx.app.log("VisualManager", "Cleared all characters");
    }
    
    public void setDialogue(String speaker, String text) {
        this.currentSpeaker = speaker;
        this.currentText = text;
        this.showingDialogue = true;
        Gdx.app.log("VisualManager", "[" + speaker + "] " + text);
    }
    
    public void clearDialogue() {
        this.showingDialogue = false;
        this.currentSpeaker = null;
        this.currentText = null;
    }

    private FileHandle resolveFile(String name) {
        String[] searchPaths = {
            "",
            "graphics/",
            "backgrounds/",
            "sprites/",
            "characters/"
        };

        for (String path : searchPaths) {
            FileHandle file = Gdx.files.internal(path + name + ".png");
            if (file.exists()) return file;

            FileHandle jpgFile = Gdx.files.internal(path + name + ".jpg");
            if (jpgFile.exists()) return jpgFile;
        }

        return null;
    }

    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);
        
        batch.begin();
        
        // 1. Draw background
        if (currentBackground != null) {
            batch.draw(currentBackground, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        
        // 2. Draw character sprites
        renderCharacters();
        
        batch.end();
        
        // 3. Draw dialogue box UI
        if (showingDialogue) {
            renderDialogueBox();
        }
    }
    
    private void renderCharacters() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        for (Map.Entry<String, String> entry : spritePositions.entrySet()) {
            String name = entry.getKey();
            String position = entry.getValue();
            Texture sprite = characterSprites.get(name);
            
            if (sprite != null) {
                float spriteWidth = sprite.getWidth();
                float spriteHeight = sprite.getHeight();
                
                // Scale sprite to fit screen nicely (max 70% of screen height)
                float maxHeight = screenHeight * 0.7f;
                float scale = Math.min(maxHeight / spriteHeight, 1.0f);
                float scaledWidth = spriteWidth * scale;
                float scaledHeight = spriteHeight * scale;
                
                float x = 0;
                float y = 0;
                
                // Position calculation
                switch (position.toLowerCase()) {
                    case "left":
                        x = screenWidth * 0.15f - scaledWidth / 2;
                        break;
                    case "center":
                        x = screenWidth / 2 - scaledWidth / 2;
                        break;
                    case "right":
                        x = screenWidth * 0.85f - scaledWidth / 2;
                        break;
                    default:
                        x = screenWidth / 2 - scaledWidth / 2;
                }
                
                batch.draw(sprite, x, y, scaledWidth, scaledHeight);
            }
        }
    }
    
    private void renderDialogueBox() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Draw semi-transparent dialogue box background
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.85f);
        shapeRenderer.rect(DIALOGUE_PADDING, DIALOGUE_PADDING, 
                          screenWidth - DIALOGUE_PADDING * 2, DIALOGUE_BOX_HEIGHT);
        shapeRenderer.end();
        
        // Draw border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.4f, 0.4f, 0.6f, 1f);
        shapeRenderer.rect(DIALOGUE_PADDING, DIALOGUE_PADDING, 
                          screenWidth - DIALOGUE_PADDING * 2, DIALOGUE_BOX_HEIGHT);
        shapeRenderer.end();
        
        // Draw text
        batch.begin();
        
        float textX = DIALOGUE_PADDING + TEXT_PADDING;
        float textY = DIALOGUE_PADDING + DIALOGUE_BOX_HEIGHT - TEXT_PADDING;
        
        // Draw speaker name
        if (currentSpeaker != null && !currentSpeaker.isEmpty()) {
            speakerFont.draw(batch, currentSpeaker, textX, textY);
            textY -= 50;
        }
        
        // Draw dialogue text with word wrapping
        if (currentText != null) {
            float maxWidth = screenWidth - DIALOGUE_PADDING * 2 - TEXT_PADDING * 2;
            glyphLayout.setText(dialogueFont, currentText, Color.WHITE, maxWidth, com.badlogic.gdx.utils.Align.left, true);
            dialogueFont.draw(batch, glyphLayout, textX, textY);
        }
        
        batch.end();
    }
    
    /**
     * Handle window resize - update projection matrices
     */
    public void resize(int width, int height) {
        batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shapeRenderer.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        Gdx.app.log("VisualManager", "Projection updated to: " + width + "x" + height);
    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        if (currentBackground != null) currentBackground.dispose();
        for (Texture sprite : characterSprites.values()) {
            sprite.dispose();
        }
        dialogueFont.dispose();
        speakerFont.dispose();
    }
}
