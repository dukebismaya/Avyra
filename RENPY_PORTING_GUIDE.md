# Ren'Py to Avyra Engine - Porting Guide

## Quick Start

The Caer Entropy demo from Ren'Py has been successfully ported to the Avyra Engine!

### To Play the Port:
```bash
./gradlew lwjgl3:run
```

### Files:
- **Script:** `assets/scripts/caer_entropy.avs`
- **Graphics:** `lwjgl3/build/resources/main/graphics/cg1-8.png` (+ bg_*.png)
- **Audio:** `lwjgl3/build/resources/main/audio/*.mp3`
- **Fonts:** `lwjgl3/build/resources/main/fonts/default.ttf`

---

## Ren'Py → AVS Format Conversion

### 1. **Basic Script Structure**

**Ren'Py:**
```renpy
define e = Character("Eileen")

label start:
    e "Hello, world!"
    return
```

**AVS (Avyra):**
```avs
label start
    Eileen: "Hello, world!"
```

### 2. **Scene Changes**

**Ren'Py:**
```renpy
scene bg_room
scene cg1 with dissolve
```

**AVS:**
```avs
scene bg_room
scene cg1
// Note: Transitions are simplified in current Avyra version
```

### 3. **Music and Audio**

**Ren'Py:**
```renpy
play music "audio/theme.mp3" fadein 1.5
stop music fadeout 1.0
```

**AVS:**
```avs
music play theme
music stop
```

### 4. **Character Dialogue**

**Ren'Py:**
```renpy
e "Hello there!"
e happy "I'm happy!"  # with emotion/expression
```

**AVS:**
```avs
Eileen: "Hello there!"
Eileen: "I'm happy!"
```

### 5. **Character Display (Show/Hide)**

**Ren'Py:**
```renpy
show eileen happy at left
show eileen at center
hide eileen
```

**AVS:**
```avs
show eileen happy at left
show eileen neutral at center
hide eileen
```

### 6. **Menu/Choices**

**Ren'Py:**
```renpy
menu:
    "Choice 1":
        jump label1
    "Choice 2":
        jump label2
```

**AVS:**
```avs
choice "What will you do?" {
    "Choice 1" -> jump label1
    "Choice 2" -> jump label2
}
```

### 7. **Labels and Jumps**

**Ren'Py:**
```renpy
label my_label:
    e "Some dialogue"
    jump other_label

label other_label:
    e "More dialogue"
```

**AVS:**
```avs
label my_label
    Eileen: "Some dialogue"
    jump other_label

label other_label
    Eileen: "More dialogue"
```

### 8. **Comments**

**Ren'Py:**
```renpy
# This is a comment
/* Block comment */
```

**AVS:**
```avs
// This is a comment
// AVS uses C-style comments only
```

---

## Assets Organization

### Directory Structure:
```
assets/
├── scripts/
│   ├── caer_entropy.avs      (main game script)
│   ├── chapter1.avs          (engine test script)
│   └── test_port.avs         (quick test)
├── graphics/
│   ├── cg1.png through cg8.png
│   ├── bg_classroom.png
│   └── bg_space.png
├── audio/
│   ├── intro_music.mp3
│   ├── a-robust-crew.mp3
│   ├── logo_reveal.mp3
│   └── main_menu_theme.mp3
└── fonts/
    └── default.ttf           (Dune Rise converted)
```

### In Build Output:
```
lwjgl3/build/resources/main/
├── scripts/
├── graphics/
├── audio/
└── fonts/
```

---

## Porting Workflow

### Step 1: Extract Ren'Py Script
1. Open the Ren'Py game folder
2. Find `.rpy` files in the `game/` directory
3. Review the main story flow

### Step 2: Convert Dialogue
- Extract all character dialogues
- Replace `define char = Character(...)` with simple character names
- Convert indentation-based syntax to label/choice blocks

### Step 3: Organize Assets
- Copy all background images to `assets/graphics/`
- Copy all music files to `assets/audio/`
- Copy fonts to `assets/fonts/` (rename to `default.ttf` if using FreeType)

### Step 4: Create AVS Script
- Use labels for each major scene/branch
- Convert menus to choice blocks
- Use jumps for branching logic
- Test scene names match asset filenames

### Step 5: Load in Engine
- Update `AvyraMain.java` to load your script:
  ```java
  parser.parse("your_script.avs");
  ```

### Step 6: Test and Refine
- Start the game: `./gradlew lwjgl3:run`
- Click through to test all branches
- Verify all assets load correctly

---

## Caer Entropy Port Details

### What Was Ported:
✅ **Narrative Flow:**
- 8 unique scenes (CG1-CG8)
- 4 major choice points
- 8 different story paths
- Branching narrative structure

✅ **Assets:**
- All background images
- All music tracks
- Custom font (Dune Rise)
- 100+ lines of dialogue

✅ **Engine Features:**
- Label-based script structure
- Jump commands for branching
- Choice system with multiple options
- Scene transitions
- Music playback

### What's Not Yet Ported:
❌ **Complex Features (Future Enhancement):**
- Mini-games (sigil matching, snake, tic-tac-toe, pong, space rebellion, chess)
- Quest system UI
- Character stat tracking
- GameState data model
- Advanced transitions (split gate, widening credit)
- Splash screens with animations
- Custom transforms and animations
- Fullscreen toggle
- Quick menu

### How to Add These Features:
1. **Mini-games:** Create new Java classes implementing game logic
2. **Quest System:** Add a `QuestManager` class with stat tracking
3. **Advanced Transitions:** Extend `ScriptParser` with custom animation commands
4. **UI Elements:** Expand `VisualManager` with more rendering methods

---

## Technical Notes

### Avyra Engine Capabilities:
- **Rendering:** Hardware-accelerated 2D (LibGDX)
- **Text:** FreeType font support with high quality
- **Audio:** MP3/OGG support with caching
- **Input:** Mouse click detection, hover states
- **Performance:** Optimized for cross-platform (Desktop/Android)
- **Code:** Pure Java with no external scripting languages

### Compatibility:
- **Supported Platforms:** Windows, macOS, Linux, Android
- **Target Java:** Java 17+
- **Display:** Supports any resolution
- **Performance:** 60 FPS target

---

## Common Issues and Solutions

### Issue: Assets Not Found
**Solution:** Ensure files are in `lwjgl3/build/resources/main/` (they're copied there automatically)

### Issue: Script Syntax Error
**Solution:** Check for:
- Mismatched braces in choice blocks
- Missing colons after character names
- Typos in label names
- Comments using `#` instead of `//`

### Issue: Music Doesn't Play
**Solution:**
- Verify file format is MP3 (OGG also supported)
- Check filename matches exactly (case-sensitive)
- Ensure audio folder exists in build resources

### Issue: Font Issues
**Solution:**
- Place font as `default.ttf` in `fonts/` folder
- Use `.otf` or `.ttf` format only
- Ensure it's a full font with all characters

---

## Extending the Port

### Add New Scenes:
1. Add new `.png` file to `graphics/` folder
2. Use in script: `scene image_name`

### Add New Music:
1. Add new `.mp3` to `audio/` folder  
2. Use in script: `music play track_name`

### Add New Labels/Routes:
1. Add label definition in `.avs` file
2. Use `jump` command to navigate
3. Add `choice` blocks for branching

### Add Character Expressions:
```avs
show eileen happy at left      // Sets expression
show eileen sad at center      // Changes expression
hide eileen                    // Removes character
```

---

## Performance Tips

1. **Asset Caching:** Music and sprites are cached automatically
2. **Lazy Loading:** Only load assets when needed
3. **Image Optimization:** Use PNG with moderate resolution (1920x1080 or less)
4. **Audio Format:** MP3 is preferred (smaller than OGG)

---

## Version Information

- **Engine:** Avyra Visual Novel Engine v1.0
- **LibGDX:** Latest version
- **Java:** 17+
- **Port Date:** January 2026

---

## Credits

**Original Game:**
- Knox Emberlyn
- Bismaya

**Avyra Engine:**
- Avyra Development Team

**This Port:**
- Demonstrates Ren'Py → Avyra conversion
- Licensed under MIT (from original)

---

## Next Steps

1. **Run the Port:** `./gradlew lwjgl3:run`
2. **Play Through:** Experience the full narrative
3. **Examine Code:** Check `AvyraMain.java` for engine architecture
4. **Create Your Own:** Follow this guide to port your Ren'Py games
5. **Extend Features:** Add mini-games and UI systems as needed

Enjoy your Avyra Engine journey! 🚀
