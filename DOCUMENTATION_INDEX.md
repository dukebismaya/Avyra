# 📚 Avyra Engine - Complete Documentation Index

## 🎮 GETTING STARTED

### Quick Start Files:
- **[START_HERE.txt](START_HERE.txt)** ← **START HERE!**
  - Project overview
  - Quick reference guide
  - Key statistics
  - How to play

- **[HOW_TO_PLAY.md](HOW_TO_PLAY.md)**
  - Step-by-step gameplay guide
  - What to expect
  - Controls and navigation
  - Troubleshooting

## 📖 PORTING DOCUMENTATION

### For Understanding This Port:
- **[CAER_ENTROPY_PORT.md](CAER_ENTROPY_PORT.md)**
  - About the original Ren'Py game
  - What was ported
  - File locations
  - Story flow
  - Credits

- **[PORT_SUMMARY.md](PORT_SUMMARY.md)**
  - Detailed implementation summary
  - Technical architecture
  - File statistics
  - Quality assurance checklist
  - How to extend the engine

- **[PORT_CHECKLIST.md](PORT_CHECKLIST.md)**
  - Implementation progress
  - Phase breakdown
  - Complete file listing
  - Quality metrics

### For Porting Your Own Games:
- **[RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md)** ⭐ COMPREHENSIVE
  - Complete Ren'Py → AVS conversion guide
  - Format comparison with examples
  - Asset organization
  - Step-by-step workflow
  - Common issues & solutions
  - Extension guide

## 📁 PROJECT STRUCTURE

```
d:\Java Dev Project\Avyra\
├── README.md                      (Engine overview)
├── START_HERE.txt                 (Quick reference)
├── HOW_TO_PLAY.md                 (Player guide)
├── CAER_ENTROPY_PORT.md           (About this port)
├── PORT_SUMMARY.md                (Technical details)
├── PORT_CHECKLIST.md              (Implementation checklist)
├── RENPY_PORTING_GUIDE.md         (How to port games)
│
├── assets/
│   ├── scripts/
│   │   ├── caer_entropy.avs       (Main game - 164 lines)
│   │   ├── chapter1.avs           (Demo script)
│   │   └── test_port.avs          (Test script)
│   ├── graphics/                  (Background images)
│   ├── audio/                     (Music files - optional location)
│   └── fonts/                     (Font files - optional location)
│
├── lwjgl3/build/resources/main/
│   ├── scripts/
│   │   ├── caer_entropy.avs       (Game script)
│   │   └── chapter1.avs
│   ├── graphics/                  (10 PNG files)
│   │   ├── cg1.png - cg8.png      (Main scenes)
│   │   ├── bg_classroom.png
│   │   └── bg_space.png
│   ├── audio/                     (4 MP3 files)
│   │   ├── intro_music.mp3
│   │   ├── a-robust-crew.mp3
│   │   ├── logo_reveal.mp3
│   │   └── main_menu_theme.mp3
│   └── fonts/
│       └── default.ttf            (Dune Rise font)
│
├── core/src/main/java/com/bismaya/avyra/
│   ├── AvyraMain.java             (Main application - UPDATED)
│   ├── audio/
│   │   └── AudioManager.java      (Audio system - NEW)
│   ├── graphics/
│   │   └── VisualManager.java     (Graphics system - UPDATED)
│   └── logic/
│       ├── ScriptParser.java      (Script parser - UPDATED)
│       └── commands/
│           ├── Command.java       (Base interface - UPDATED)
│           ├── DialogueCommand.java
│           ├── SceneCommand.java
│           ├── ShowCommand.java   (NEW)
│           ├── MusicCommand.java  (NEW)
│           ├── JumpCommand.java   (NEW)
│           └── ChoiceCommand.java (NEW)
│
└── test_demo/                     (Original Ren'Py game - reference)
    └── game/
        ├── script.rpy             (Original script - 250 lines)
        ├── images/                (CG artwork - original)
        ├── audio/                 (Music - original)
        └── fonts/                 (Fonts - original)
```

## 🎯 READING GUIDE BY PURPOSE

### I Want To...

**Play the Game** 🎮
1. Read: [START_HERE.txt](START_HERE.txt)
2. Read: [HOW_TO_PLAY.md](HOW_TO_PLAY.md)
3. Run: `./gradlew lwjgl3:run`

**Understand This Port** 📖
1. Read: [CAER_ENTROPY_PORT.md](CAER_ENTROPY_PORT.md)
2. Read: [PORT_SUMMARY.md](PORT_SUMMARY.md)
3. Read: [PORT_CHECKLIST.md](PORT_CHECKLIST.md)

**Port My Own Ren'Py Game** 🔄
1. Read: [RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md) ← Most important!
2. Reference: [caer_entropy.avs](assets/scripts/caer_entropy.avs)
3. Follow the step-by-step workflow

**Modify the Engine** 🔧
1. Read: [PORT_SUMMARY.md](PORT_SUMMARY.md) - Technical section
2. Study: Engine source code in `core/src/main/java/`
3. Extend: Command classes to add features

**Learn the Format** 📝
1. Read: [RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md) - Format section
2. Study: [caer_entropy.avs](assets/scripts/caer_entropy.avs) - Example script
3. Create: Your own `.avs` file

## 📊 DOCUMENT STATISTICS

| Document | Lines | Purpose |
|----------|-------|---------|
| START_HERE.txt | 150 | Quick reference & overview |
| HOW_TO_PLAY.md | 300 | Player guide & tutorial |
| CAER_ENTROPY_PORT.md | 250 | Port overview & credits |
| PORT_SUMMARY.md | 400 | Technical details & architecture |
| PORT_CHECKLIST.md | 250 | Implementation checklist |
| RENPY_PORTING_GUIDE.md | 350 | Complete conversion guide ⭐ |
| **Total** | **1,700+** | Complete documentation package |

## 🎓 LEARNING PATH

### For Beginners:
1. START_HERE.txt (5 min read)
2. HOW_TO_PLAY.md (10 min read)
3. Play the game (15 min)
4. CAER_ENTROPY_PORT.md (5 min read)

### For Developers:
1. PORT_SUMMARY.md (15 min read)
2. PORT_CHECKLIST.md (10 min read)
3. Study source code (30 min)
4. RENPY_PORTING_GUIDE.md (20 min read)

### For Game Creators:
1. HOW_TO_PLAY.md (10 min read)
2. Play caer_entropy.avs (15 min)
3. RENPY_PORTING_GUIDE.md (25 min read) ⭐
4. Study caer_entropy.avs script (10 min)
5. Port your first game

## 💻 CODE LOCATIONS

### Main Application:
- **AvyraMain.java** - Entry point, game loop
- **ScriptParser.java** - Parses AVS scripts
- **VisualManager.java** - Renders graphics & text
- **AudioManager.java** - Plays music & sounds

### Commands:
- **Command.java** - Base interface
- **DialogueCommand.java** - Shows dialogue
- **SceneCommand.java** - Changes backgrounds
- **ShowCommand.java** - Shows characters
- **MusicCommand.java** - Controls music
- **JumpCommand.java** - Navigates labels
- **ChoiceCommand.java** - Interactive choices

### Script Files:
- **caer_entropy.avs** - Main game (164 lines)
- **chapter1.avs** - Original demo script
- **test_port.avs** - Quick test script

## 🔗 KEY TOPICS

### AVS Format
- [RENPY_PORTING_GUIDE.md#basic-script-structure](RENPY_PORTING_GUIDE.md)
- [PORT_SUMMARY.md#conversion-details](PORT_SUMMARY.md)
- Study: [caer_entropy.avs](assets/scripts/caer_entropy.avs)

### Assets Management
- [RENPY_PORTING_GUIDE.md#assets-organization](RENPY_PORTING_GUIDE.md)
- [PORT_SUMMARY.md#file-structure](PORT_SUMMARY.md)

### Engine Architecture
- [PORT_SUMMARY.md#technical-implementation](PORT_SUMMARY.md)
- Study: Source code in `core/src/main/java/`

### Customization
- [RENPY_PORTING_GUIDE.md#extending-the-port](RENPY_PORTING_GUIDE.md)
- [PORT_SUMMARY.md#technical-notes](PORT_SUMMARY.md)

## 📞 Quick Answers

**How do I play?**
→ See [START_HERE.txt](START_HERE.txt) and [HOW_TO_PLAY.md](HOW_TO_PLAY.md)

**How do I port a Ren'Py game?**
→ Read [RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md)

**How does the port work?**
→ Read [PORT_SUMMARY.md](PORT_SUMMARY.md)

**What was ported?**
→ Read [CAER_ENTROPY_PORT.md](CAER_ENTROPY_PORT.md)

**What's the project structure?**
→ See this file or [PORT_CHECKLIST.md](PORT_CHECKLIST.md)

**How do I extend the engine?**
→ See [PORT_SUMMARY.md](PORT_SUMMARY.md) - Extension section

**What are the game controls?**
→ See [HOW_TO_PLAY.md](HOW_TO_PLAY.md) - Controls section

**How do I customize the story?**
→ See [RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md) - Customization section

## ⭐ MOST IMPORTANT DOCUMENTS

For **Playing:** [HOW_TO_PLAY.md](HOW_TO_PLAY.md)

For **Understanding:** [PORT_SUMMARY.md](PORT_SUMMARY.md)

For **Porting:** [RENPY_PORTING_GUIDE.md](RENPY_PORTING_GUIDE.md) ⭐⭐⭐

For **Quick Info:** [START_HERE.txt](START_HERE.txt)

## 🎯 NEXT ACTIONS

- [ ] Read START_HERE.txt
- [ ] Run the game: `./gradlew lwjgl3:run`
- [ ] Play through all story paths
- [ ] Read HOW_TO_PLAY.md
- [ ] Review caer_entropy.avs script
- [ ] Read RENPY_PORTING_GUIDE.md (if porting)
- [ ] Modify the game (add dialogue, change scenes)
- [ ] Port your own Ren'Py game

---

**Status:** ✅ All documentation complete  
**Updated:** January 3, 2026  
**License:** MIT
