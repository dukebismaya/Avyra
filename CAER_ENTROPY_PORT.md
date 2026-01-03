# Caer Entropy - Avyra Engine Port

## About This Port

This is a port of the **Caer Entropy** demo from Ren'Py to the Avyra Visual Novel Engine.

**Original Game:**
- Developed by: Knox & Bismaya
- Licensed under: MIT License
- Copyright: (c) 2025 Knox Emberlyn

**Port Information:**
- Ported to: Avyra Engine (Java/LibGDX)
- Port Date: January 2026
- Script Format: AVS (Avyra Script Format)

## What's Included

### Assets Ported:
- ✅ All 8 CG backgrounds (cg1.png through cg8.png)
- ✅ Background music tracks:
  - intro_music.mp3
  - a-robust-crew.mp3
  - logo_reveal.mp3
  - main_menu_theme.mp3
- ✅ Dune Rise font (renamed to default.ttf)

### Script Features:
- ✅ Complete main narrative flow
- ✅ All character interactions (Eileen as narrator/guide)
- ✅ Choice-based branching with 2-3 options per decision point
- ✅ Labels and jump commands for narrative flow
- ✅ Scene transitions
- ✅ Music integration
- ✅ 8 unique story paths through the demo

### Not Yet Ported:
- ⏸️ Mini-games (sigil matching, snake, tic-tac-toe, pong, space rebellion, chess saga)
- ⏸️ Quest tracking system UI
- ⏸️ Character stat displays
- ⏸️ GameState data model
- ⏸️ Custom transitions (split gate, widening credit)
- ⏸️ Splash screen with Ren'Py logo animation

## How to Run

1. Open the project in IntelliJ IDEA
2. Navigate to Gradle tab → lwjgl3 → Tasks → application → run
3. Or via terminal: `./gradlew lwjgl3:run`

The engine will automatically load `caer_entropy.avs` script.

## Story Flow

The demo follows this structure:

```
START
  ↓
Initial Overview (CG1, CG2)
  ↓
Choice 1: Rally Seris / Test Galen / Show Minigames
  ↓
Character Showcase
  ↓
Choice 2: Consult Veya / Help Bren
  ↓
Data Demonstration
  ↓
Choice 3: Recruit Lys / New Vow
  ↓
Minigame Menu (7 options)
  ↓
Finale
```

## File Locations

- **Script:** `assets/scripts/caer_entropy.avs`
- **Graphics:** `lwjgl3/build/resources/main/graphics/` (cg1-8.png)
- **Audio:** `lwjgl3/build/resources/main/audio/` (*.mp3)
- **Font:** `lwjgl3/build/resources/main/fonts/default.ttf`

## Technical Notes

### AVS Format Differences from Ren'Py:
- Uses `label name` instead of `label name:`
- Uses `{ }` for choice blocks instead of indentation
- Uses `->` for choice destinations instead of `:`
- Character dialogue format: `CharacterName: "text"`
- Scene changes: `scene background_name`
- Music: `music play track_name` or `music stop`
- Jumps: `jump label_name`

### Engine Capabilities:
- Real-time text rendering with FreeType fonts
- Hardware-accelerated sprite rendering
- Audio management with caching
- Choice system with mouse hover detection
- Label-based narrative branching
- Scene transition support

## Credits

**Original Game:**
- Knox Emberlyn
- Bismaya

**Port to Avyra Engine:**
- Avyra Engine Development Team

**Special Thanks:**
- Original assets and story from the Caer Entropy Ren'Py demo
- MIT License allowing this educational port

## License

This port maintains the original MIT License from the source material. All assets and original story elements remain copyright of Knox Emberlyn & Bismaya.

The Avyra Engine implementation is part of the Avyra Visual Novel Engine project.
