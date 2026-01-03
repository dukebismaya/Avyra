// CAER ENTROPY - Ported from Ren'Py to Avyra Engine
// Original: Copyright (c) 2025 Knox Emberlyn. Licensed under the MIT License.
// Port to Avyra: Visual Novel Demo showcasing engine capabilities

// Character Definitions
// e = Eileen (narrator/guide)

label start
    scene black
    music play intro_music
    
    // Opening credit
    Narrator: "Developed By Knox & Bismaya"
    
    scene cg1
    
    Eileen: "Welcome to Caer Entropy. Before the dignitaries arrive, we capture this overview of the fortress shimmering with fresh wards."
    
    scene cg2
    
    Eileen: "Here in the war room we brief investors—notice how the runic scryer mirrors any stat or quest they request."
    
    Eileen: "Our GameState chronicles the keep's champions and vows. Let's stress it like a proper royal demonstration."
    
    choice "What shall we do first?" {
        "Rally Lady Seris atop the watchtower" -> jump rally_seris
        "Let Sir Galen test the barrow wards" -> jump test_galen
        "Start the mini-game showcase" -> jump demo_minigames
    }

label rally_seris
    scene cg3
    
    Eileen: "Seris grips the banner and rallies the scouts. Loyalty swells along the wall."
    
    Eileen: "The rune-shields hum to life; the crowd sees the quest flip to completed without further script edits."
    
    jump character_showcase

label test_galen
    scene cg4
    
    Eileen: "Galen draws on forbidden sigils—effective, if a touch unsettling."
    
    Eileen: "The gate groans but holds, and you can watch its status move to in-progress on the tracker."
    
    jump character_showcase

label character_showcase
    Eileen: "Now let's highlight some of the new faces stored inside the data model."
    
    choice "Who shall we consult?" {
        "Consult Mistcaller Veya about the Whispering Mire routes" -> jump consult_veya
        "Help Archivist Bren decode the Argent Manuscript" -> jump help_bren
    }

label consult_veya
    scene cg5
    
    Eileen: "Veya sketches safe passages through the mire with drifting will-o'-wisps."
    
    Eileen: "Watch the quest pop onto the HUD as soon as we flip tracking on."
    
    jump data_demonstration

label help_bren
    scene cg6
    
    Eileen: "Bren coaxes hidden sigils from the Argent Manuscript; the vault wards shiver."
    
    Eileen: "Since that vow was untracked before, the quest tracker immediately adds it now."
    
    jump data_demonstration

label data_demonstration
    Eileen: "Every choice mutates the data model, and the debug utilities echo those shifts instantly. Add more heroes or vows and the system scales without rewiring labels."
    
    Eileen: "If you want to prove that new data can be provisioned live, try one of these sandbox actions."
    
    choice "What action should we take?" {
        "Recruit Archer Lys on the fly" -> jump recruit_lys
        "Author a brand-new vow for the envoy" -> jump new_vow
    }

label recruit_lys
    scene cg7
    
    Eileen: "Archer Lys arrives with a fresh telemetry card generated entirely from this choice."
    
    Eileen: "The quest HUD instantly lists 'Secure the Skybridge' because we tracked it when adding."
    
    jump minigame_menu

label new_vow
    scene cg8
    
    Eileen: "We spawned a vow without auto-tracking it. Open Shift+Q to toggle it when the team is ready."
    
    Eileen: "Otmar joins the roster to guard the envoy, giving the overlay another stat card without touching core scripts."
    
    jump minigame_menu

label minigame_menu
    Eileen: "Before we adjourn, want to sanity check the rune-matrix that powers our candy-crush diversion, the serpent run in the training yard, the sigil grid trials, or the arcane pong table?"
    
    choice "Which diversion interests you?" {
        "Launch the sigil-matching mini-game" -> jump match_game
        "Run the snake mini-game" -> jump snake_game
        "Play the tic-tac-toe sigil grid" -> jump tictactoe_game
        "Challenge the arcane pong table" -> jump pong_game
        "Skirmish in Space" -> jump space_game
        "Chess Saga - A game of wits and strategy" -> jump chess_game
        "Skip the diversions for now" -> jump finale
    }

label demo_minigames
    Eileen: "Let's showcase our mini-game collection!"
    jump minigame_menu

label match_game
    scene black
    Narrator: "Sigil-matching mini-game would launch here."
    Eileen: "Nicely done. The telemetry flags the board as stable once you clear enough sigils."
    jump finale

label snake_game
    scene black
    Narrator: "Snake mini-game would launch here."
    Eileen: "Serpent drills complete. The cadets love watching that pathfinding in action."
    jump finale

label tictactoe_game
    scene black
    Narrator: "Tic-tac-toe sigil grid would launch here."
    Eileen: "Simple, but it convinces the nobles that our AI can duel on even the smallest grid."
    jump finale

label pong_game
    scene black
    Narrator: "Arcane pong table would launch here."
    Eileen: "Impressive volleys. The rune-ball tracking shows off our physics layer beautifully."
    jump finale

label space_game
    scene black
    Narrator: "Space Rebellion skirmish would launch here."
    Eileen: "That was a stellar display. We'll log your dogfighting telemetry."
    jump finale

label chess_game
    scene black
    Narrator: "Chess Saga would launch here."
    Eileen: "A fine match. The AI opponent showcases our pathfinding and decision-making modules."
    jump finale

label finale
    scene cg1
    
    Eileen: "That concludes our demonstration of Caer Entropy's dynamic data model and mini-game integrations. Thank you for your time."
    
    Narrator: "THE END"
    Narrator: "Thank you for playing this Avyra Engine port!"
    Narrator: "Original game by Knox & Bismaya - Ported to Avyra Engine"
